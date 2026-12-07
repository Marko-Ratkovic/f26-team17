package com.csc340.glowup.mvc;

import com.csc340.glowup.dto.*;
import com.csc340.glowup.entity.Appointment;
import com.csc340.glowup.enums.*;
import com.csc340.glowup.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

// The customer's appointment page controller: the history list, canceling appointments, and asking for a new time
@Controller
public class CustomerAppointmentUiController {

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a",
            Locale.US);
    private final AppointmentService appointmentService;
    private final ProviderScheduleService providerScheduleService;
    private final ReviewService reviewService;

    public CustomerAppointmentUiController(AppointmentService appointmentService, ProviderScheduleService providerScheduleService, ReviewService reviewService) {
        this.appointmentService = appointmentService;
        this.providerScheduleService = providerScheduleService;
        this.reviewService = reviewService;
    }

    @GetMapping("/customers/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Long customerId = UiSession.requireId(session, "customer");
        List<AppointmentResponse> all = appointmentService.listForCustomer(customerId);
        List<AppointmentResponse> upcoming = all.stream()
            .filter(appointment -> !appointment.completed() && isUpcoming(appointment))
            .sorted(Comparator.comparing(AppointmentResponse::startAt))
            .toList();
        
        model.addAttribute("firstName", firstName(session));
        model.addAttribute("providerCount", all.stream().map(AppointmentResponse::providerId).distinct().count());
        model.addAttribute("completedCount", all.stream().filter(AppointmentResponse::completed).count());
        model.addAttribute("upcomingCount", upcoming.size());
        model.addAttribute("nextAppointments", rows(upcoming.stream().limit(3).toList(), Set.of(), Map.of()));
        return "customer/dashboard"; 
    }

    @GetMapping("/customers/appointments")
    public String appointments(HttpSession session, Model model) {
        Long customerId = UiSession.requireId(session, "customer");
        List<AppointmentResponse> all = appointmentService.listForCustomer(customerId);
        Set<Long> withPendingNewTime = idsWithPendingNewTime(all);
        Map<Long, ReviewResponse> reviews = reviewService.listForCustomer(customerId).stream()
                .collect(Collectors.toMap(ReviewResponse::appointmentId, review -> review, (first, second) -> first));

        List<AppointmentResponse> upcoming = new ArrayList<>();
        List<AppointmentResponse> completed = new ArrayList<>();
        List<AppointmentResponse> closed = new ArrayList<>();
        for (AppointmentResponse appointment : all) {
            if (appointment.completed()) {
                completed.add(appointment);
            } else if (isUpcoming(appointment)) {
                upcoming.add(appointment);
            } else {
                closed.add(appointment);
            }
        }

        // soonest first for what is coming up, newest first for the past
        upcoming.sort(Comparator.comparing(AppointmentResponse::startAt));
        completed.sort(Comparator.comparing(AppointmentResponse::startAt).reversed());
        closed.sort(Comparator.comparing(AppointmentResponse::startAt).reversed());

        model.addAttribute("upcoming", rows(upcoming, withPendingNewTime, reviews));
        model.addAttribute("completed", rows(completed, withPendingNewTime, reviews));
        model.addAttribute("closed", rows(closed, withPendingNewTime, reviews));
        return "customer/my-appointments";
    }

    // The service decides who may cancel what; a refused cancel shows the error page.
    @PostMapping("/customers/appointments/{appointmentId}/cancel")
    public String cancel(@PathVariable Long appointmentId,
            @RequestParam(required = false) String reason,
            HttpSession session,
            RedirectAttributes redirect) {
        Long customerId = UiSession.requireId(session, "customer");
        appointmentService.cancelByCustomer(customerId, appointmentId, reason);
        redirect.addFlashAttribute("success", "Your appointment was cancelled.");
        return "redirect:/customers/appointments";
    }

    @GetMapping("/customers/appointments/{appointmentId}/reschedule")
    public String reschedulePage(@PathVariable Long appointmentId, HttpSession session, Model model) {
        Long customerId = UiSession.requireId(session, "customer");
        addRescheduleForm(model, customerId, appointmentId, "", "");
        return "customer/reschedule-appointment";
    }

    // This only asks for a new time. The original stays confirmed until the provider accepts.
    @PostMapping("/customers/appointments/{appointmentId}/reschedule")
    public String reschedule(@PathVariable Long appointmentId,
            @RequestParam(required = false) String date,
            @RequestParam(required = false) String startTime,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {
        Long customerId = UiSession.requireId(session, "customer");
        try {
            RescheduleRequest request = new RescheduleRequest(BookingFormSupport.parseStart(date, startTime));
            appointmentService.requestReschedule(customerId, appointmentId, request);
            redirect.addFlashAttribute("success",
                    "Your new time was sent to the provider. Your original appointment stays confirmed until they accept it.");
            return "redirect:/customers/appointments";        
        } catch (BadRequestException | ConflictException e) {
            model.addAttribute("error", e.getMessage());
            addRescheduleForm(model, customerId, appointmentId, date, startTime);
            return "customer/reschedule-appointment";
        }
    }

    // helper methods
    
    // the first name stored in the session, used for the greeting
    private String firstName(HttpSession session) {
        Object name = session.getAttribute("userName");
        return name == null ? "" : name.toString().trim().split("\\s+")[0];
    }

    private List<Map<String, Object>> rows(List<AppointmentResponse> appointments, Set<Long> withPendingNewTime, Map<Long, ReviewResponse> reviews) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (AppointmentResponse appointment : appointments) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", appointment.id());
            row.put("title", appointment.serviceName() + " with " + appointment.providerName());
            row.put("when", appointment.startAt().format(dateFormatter));
            row.put("minutes", appointment.durationMin());
            row.put("price", appointment.price());
            row.put("status", statusLabel(appointment));
            row.put("requested", appointment.status() == AppointmentStatus.REQUESTED && !appointment.expired());
            row.put("note", note(appointment));
            row.put("canCancel", isUpcoming(appointment) && !appointment.completed());
            row.put("canReschedule", appointment.status() == AppointmentStatus.CONFIRMED
                    && !appointment.completed() && !withPendingNewTime.contains(appointment.id()));
            boolean hasReview = reviews.containsKey(appointment.id());
            row.put("hasReview", hasReview);
            row.put("canReview", appointment.completed() && !hasReview && withinReviewWindow(appointment));
            row.put("cancelText", appointment.status() == AppointmentStatus.REQUESTED ? "Cancel request"
                    : "Cancel confirmed appointment");
            rows.add(row);
        }
        return rows;
    }

    // a waiting request or a confirmed appointment that has not happened yet
    private boolean isUpcoming(AppointmentResponse appointment) {
        return (appointment.status() == AppointmentStatus.REQUESTED && !appointment.expired())
                || appointment.status() == AppointmentStatus.CONFIRMED;
    }

    // reviews can be written up to 30 days after the appointment ends (the same rule as ReviewService)
    private boolean withinReviewWindow(AppointmentResponse appointment) {
        LocalDateTime ends = appointment.startAt().plusMinutes(appointment.durationMin());
        return LocalDateTime.now(Appointment.TIME_ZONE)
                .isBefore(ends.plusDays(CustomerReviewUiController.REVIEW_WINDOW_DAYS));
    }

    private String statusLabel(AppointmentResponse appointment) {
        if (appointment.expired()) {
            return "Expired";
        }
        if (appointment.completed()) {
            return "Completed";
        }
        return switch (appointment.status()) {
            case REQUESTED -> "Requested";
            case CONFIRMED -> "Confirmed";
            case DECLINED -> "Declined";
            case CANCELLED ->
                appointment.cancelledBy() == AccountRole.PROVIDER ? "Cancelled by provider"
                : appointment.cancelledBy() == AccountRole.CUSTOMER ? "Cancelled by customer"
                : "Cancelled";
            case COMPLETED -> "Completed";
            case RESCHEDULED -> "Rescheduled";
        };
    }

    // the short explanation under a card, or null when there is nothing to add
    private String note(AppointmentResponse appointment) {
        if (appointment.expired()) {
            return "The start time passed before " + appointment.providerName() + " answered.";
        }

        if (appointment.status() == AppointmentStatus.REQUESTED) {
            return appointment.rescheduledFromId() != null
                    ? "Waiting for " + appointment.providerName() + " to accept this new time. "
                            + "Your original appointment stays confirmed until then."
                    : "Waiting for " + appointment.providerName() + " to confirm or decline. "
                            + "If they have not answered by the start time, the request will expire.";
        }

        if (appointment.status() == AppointmentStatus.RESCHEDULED) {
            return "Replaced by the new time you requested.";
        }

        boolean hasReason = appointment.statusReason() != null && !appointment.statusReason().isBlank();
        if ((appointment.status() == AppointmentStatus.DECLINED || appointment.status() == AppointmentStatus.CANCELLED)
                && hasReason) {
            return "Reason: " + appointment.statusReason();
        }
        return null;
    }

    private void addRescheduleForm(Model model, Long customerId, Long appointmentId, String date, String startTime) {
        List<AppointmentResponse> all = appointmentService.listForCustomer(customerId);
        AppointmentResponse appointment = all.stream()
                .filter(candidate -> candidate.id().equals(appointmentId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Appointment not found."));
        
        boolean pending = idsWithPendingNewTime(all).contains(appointmentId);
        boolean canReschedule = appointment.status() == AppointmentStatus.CONFIRMED && !appointment.completed() && !pending;

        model.addAttribute("appointmentId", appointmentId);
        model.addAttribute("title", appointment.serviceName() + " with " + appointment.providerName());
        model.addAttribute("currentTime", appointment.startAt().format(dateFormatter));
        model.addAttribute("minutes", appointment.durationMin());
        model.addAttribute("pending", pending);
        model.addAttribute("canReschedule", canReschedule);
        model.addAttribute("hours", BookingFormSupport.openingHours(providerScheduleService, appointment.providerId()));
        model.addAttribute("formDate", date == null ? "" : date);
        model.addAttribute("formTime", startTime == null ? "" : startTime);
        model.addAttribute("minDate", LocalDate.now(Appointment.TIME_ZONE).toString());
    }

    // ids of appointments that already have a waiting request for a new time.
    private Set<Long> idsWithPendingNewTime(List<AppointmentResponse> appointments) {
        Set<Long> ids = new HashSet<>();
        for (AppointmentResponse appointment : appointments) {
            if (appointment.rescheduledFromId() != null
                    && appointment.status() == AppointmentStatus.REQUESTED && !appointment.expired()) {
                ids.add(appointment.rescheduledFromId());
            }
        }
        return ids;
    }
}
