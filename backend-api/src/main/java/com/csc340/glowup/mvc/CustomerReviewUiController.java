package com.csc340.glowup.mvc;

import com.csc340.glowup.dto.*;
import com.csc340.glowup.entity.Appointment;
import com.csc340.glowup.service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

// The page where a customer writes a review for a completed appointment, or edits it until the provider replies.
@Controller
public class CustomerReviewUiController {
    
    // the same 30-day rule that ReviewService enforces
    static final int REVIEW_WINDOW_DAYS = 30;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.US);
    private final AppointmentService appointmentService;
    private final ReviewService reviewService;
    private final Validator validator;

    public CustomerReviewUiController(AppointmentService appointmentService, ReviewService reviewService, Validator validator) {
        this.appointmentService = appointmentService;
        this.reviewService = reviewService;
        this.validator = validator;
    }

    // One page for both jobs. A new review if there is none yet, otherwise the existing review.
    @GetMapping ("/customers/appointments/{appointmentId}/review")
    public String reviewPage(@PathVariable Long appointmentId, HttpSession session, Model model) {
        Long customerId = UiSession.requireId(session, "customer");
        ReviewResponse existing = findReview(customerId, appointmentId);
        addReviewForm(model, customerId, appointmentId, existing,
                existing == null ? "" : String.valueOf(existing.rating()),
                existing == null ? "" : existing.comment());
        return "customer/write-review";
    }

    @PostMapping("/customers/appointments/{appointmentId}/review")
    public String saveReview(@PathVariable Long appointmentId,
            @RequestParam(required = false) Integer rating,
            @RequestParam(required = false) String comment,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {
        Long customerId = UiSession.requireId(session, "customer");
        ReviewResponse existing = findReview(customerId, appointmentId);
        try {
            if (rating == null) {
                throw new BadRequestException("Please choose a star rating.");
            }
            if (comment == null || comment.isBlank()) {
                throw new BadRequestException("Please write a short review.");
            }
            ReviewRequest request = new ReviewRequest(rating, comment);
            Set<ConstraintViolation<ReviewRequest>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                throw new BadRequestException(violations.stream()
                        .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                        .sorted()
                        .collect(Collectors.joining("; ")));
            }

            if (existing == null) {
                reviewService.edit(customerId, appointmentId, request);
                redirect.addFlashAttribute("success", "Your review was published.");
            } else {
                reviewService.edit(customerId, existing.id(), request);
                redirect.addFlashAttribute("success", "Your review was updated.");
            }
            return "redirect:/customers/appointments";
        } catch (BadRequestException | ConflictException e) {
            model.addAttribute("error", e.getMessage());
            addReviewForm(model, customerId, appointmentId, existing, 
                    rating == null ? "" : String.valueOf(rating),
                    comment == null ? "" : comment);
            return "customer/write-review";
        }
    }

    
    
    // helper methods

    // the review this customer already wrote for the appointment, or null
    private ReviewResponse findReview(Long customerId, Long AppointmentId) {
        return reviewService.listForCustomer(customerId).stream()
                .filter(candidate -> candidate.id().equals(AppointmentId))
                .findFirst()
                .orElseThrow(null);
    }

    private void addReviewForm(Model model, Long customerId, Long appointmentId,
            ReviewResponse existing, String rating, String comment) {
        AppointmentResponse appointment = appointmentService.listForCustomer(customerId).stream()
                .filter(candidate -> candidate.id().equals(appointmentId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Appointment not found."));
        LocalDateTime ends = appointment.startAt().plusMinutes(appointment.durationMin());
        LocalDateTime deadline = ends.plusDays(REVIEW_WINDOW_DAYS);
        boolean editing = existing != null;
        boolean withinWindow = LocalDateTime.now(Appointment.TIME_ZONE).isBefore(deadline);
        boolean canWrite = editing ? existing.editable() : appointment.completed() && withinWindow;

        model.addAttribute("appointmentId", appointmentId);
        model.addAttribute("title", appointment.serviceName() + " with " + appointment.providerName());
        model.addAttribute("providerName", appointment.providerName());
        model.addAttribute("when", appointment.startAt().format(dateFormatter));
        model.addAttribute("writeUntil", deadline.format(dateFormatter));
        model.addAttribute("editing", editing);
        model.addAttribute("canWrite", canWrite);
        model.addAttribute("lockedReason", canWrite ? "" : lockedReason(appointment, existing, withinWindow));
        model.addAttribute("formRating", rating);
        model.addAttribute("formComment", comment);
        if (existing != null && existing.reply() != null) {
            model.addAttribute("reply", existing.reply());
        }
    }

    private String lockedReason(AppointmentResponse appointment, ReviewResponse existing, boolean withinWindow) {
        if (existing != null) {
            return "The provider has replied or the review was hidden, so it can no longer be edited.";
        }
        if (!appointment.completed()) {
            return "You can write a review after the appointment is completed.";
        }
        if (!withinWindow) {
            return "The " + REVIEW_WINDOW_DAYS + "-day window to review this appointment has passed.";
        }
        return "This appointment cannot be reviewed";
    }
}
