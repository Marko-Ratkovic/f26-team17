package com.csc340.glowup.mvc;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.csc340.glowup.dto.ProviderResponse;
import com.csc340.glowup.dto.ProviderScheduleResponse;
import com.csc340.glowup.dto.ProviderUpdateRequest;
import com.csc340.glowup.dto.ProviderUpdateScheduleRequest;
import com.csc340.glowup.dto.ReplyRequest;
import com.csc340.glowup.dto.ReportRequest;
import com.csc340.glowup.dto.AppointmentDetailResponse;
import com.csc340.glowup.dto.ChangePasswordRequest;
import com.csc340.glowup.dto.SafetyNotesDto;
import com.csc340.glowup.dto.ProviderServiceRequest;
import com.csc340.glowup.dto.ProviderServiceResponse;
import com.csc340.glowup.enums.AccountStatus;
import com.csc340.glowup.service.CustomerService;
import com.csc340.glowup.service.ForbiddenException;
import com.csc340.glowup.service.NotFoundException;
import com.csc340.glowup.service.AppointmentService;
import com.csc340.glowup.service.BadRequestException;
import com.csc340.glowup.service.ConflictException;
import com.csc340.glowup.service.ProviderProfileService;
import com.csc340.glowup.service.ProviderScheduleService;
import com.csc340.glowup.service.ReviewReportService;
import com.csc340.glowup.service.ReviewService;
import com.csc340.glowup.service.ServiceCatalogService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller 
@RequestMapping("/providers")
public class ProviderUiController {
    private final ProviderProfileService providerProfileService;
    private final CustomerService customerService;
    private final ServiceCatalogService catalogService;
    private final ProviderScheduleService providerScheduleService;
    private final AppointmentService appointmentService;
    private final ReviewService reviewService;
    private final ReviewReportService reportService;

    public ProviderUiController(
            ProviderProfileService providerService,
            CustomerService customerService,
            ServiceCatalogService catalogService,
            ProviderScheduleService providerScheduleService,
            AppointmentService appointmentService,
            ReviewService reviewService,
            ReviewReportService reportService){
        this.providerProfileService = providerService;
        this.customerService = customerService;
        this.catalogService = catalogService;
        this.providerScheduleService = providerScheduleService;
        this.appointmentService = appointmentService;
        this.reviewService = reviewService;
        this.reportService = reportService;
    }

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider");
        addDashboardData(providerId,model);
        if(providerProfileService.getProfile(providerId).accountStatus()==AccountStatus.ACTIVE){
            model.addAttribute("reviewStat",reviewService.listForProvider(providerId));
        }
        return "/provider/dashboard";
    }

    // Profile
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        ProviderResponse provider = providerProfileService.getProfile(providerId);
        List<ProviderScheduleResponse> providerSchedules = providerScheduleService.listForProvider(providerId);
        model.addAttribute("provider",provider);
        model.addAttribute("services", catalogService.listServices(providerId));
        model.addAttribute("categories", catalogService.getDistinctCategoriesForProvider(providerId));
        model.addAttribute("providerSchedules",providerSchedules);
        return "/provider/profile";
    }

    // Provider profile picture
    @GetMapping("/{providerId}/image")
    public String getImg(HttpSession session){
        Long providerId = UiSession.requireId(session, "provider");
        ProviderResponse provider = providerProfileService.getProfile(providerId);
        if(provider.imagePath()!=null && !provider.imagePath().isEmpty()){
            return "redirect:/images/providers/"+provider.imagePath();
        }
        return "redirect:/images/provider-placeholder.svg";
    }

    // Edit detail
    @GetMapping("/edit-details")
    public String editDetals(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        model.addAttribute("provider", providerProfileService.getProfile(providerId));
        return "/provider/edit-details";
    }

    @PostMapping("/update-details")
    public String updateDetails(HttpSession session, ProviderUpdateRequest request, MultipartFile imageFile,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session, "provider");
        providerProfileService.updateProfile(providerId, request);
        if(imageFile != null && !imageFile.isEmpty()){
            providerProfileService.saveImg(providerId,imageFile);
        }
        redirect.addFlashAttribute("success", "Your profile have been updated.");
        return "redirect:/providers/profile";
    }


    // Manage working hour
    @GetMapping("/manage-availability")
    public String manageAvailability(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        model.addAttribute("providerSchedules",providerScheduleService.listForProvider(providerId));
        return "/provider/manage-availability";
    }

    @PostMapping("/update-availability")
    public String updateAvailability(HttpSession session,
        @Valid ProviderUpdateScheduleRequest providerUpdateScheduleRequest,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        providerScheduleService.updateWeek(providerId, providerUpdateScheduleRequest);
        redirect.addFlashAttribute("success", "Your availability hours have been updated.");
        return "redirect:/providers/profile#provider-availability";
    }


    // Manage appointments
    @GetMapping("/manage-appointments")
    public String manageAppointments(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session, "provider");
        model.addAttribute("provider", providerProfileService.getProfile(providerId));
        model.addAttribute("appointments",appointmentService.listForProvider(providerId));
        return "/provider/manage-appointments";
    }

    @GetMapping("/appointment/{appointmentId}/details")
    public String appointmentDetails(@PathVariable Long appointmentId,HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        AppointmentDetailResponse appointment = appointmentService.getDetail(providerId, appointmentId);
        SafetyNotesDto notes = appointment.customerSafetyNotes();
        model.addAttribute("appointment", appointment);
        model.addAttribute("safetyNote", notes);
        if(appointment.rescheduledFromId()!=null){
            model.addAttribute("orginalAppt", appointmentService.getDetail(providerId, appointment.rescheduledFromId()));
        }
        return "/provider/appointment-details";
    }

    @PostMapping("/appointment/{appointmentId}/confirm")
    public String confirmAppointment(@PathVariable Long appointmentId,HttpSession session,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        try{
            appointmentService.confirm(providerId, appointmentId);
            redirect.addFlashAttribute("success", "Appointment confirmed successfully.");
        } catch (ConflictException e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/manage-appointments";
    }

    @PostMapping("/appointment/{appointmentId}/cancel")
    public String cancelAppointment(@PathVariable Long appointmentId,String reason, HttpSession session,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        appointmentService.cancelByProvider(providerId,appointmentId,reason);
        redirect.addFlashAttribute("success", "Appointment cancelled successfully.");
        return "redirect:/providers/manage-appointments";
    }

    @PostMapping("/appointment/{appointmentId}/decline")
    public String declineAppointment(@PathVariable Long appointmentId,String reason, HttpSession session,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        appointmentService.decline(providerId,appointmentId,reason);
        redirect.addFlashAttribute("success", "Appointment declined successfully.");
        return "redirect:/providers/manage-appointments";
    }

    @PostMapping("/appointment/{appointmentId}/complete")
    public String markComplete(@PathVariable Long appointmentId,String reason, HttpSession session,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        try{
            appointmentService.markCompleted(providerId,appointmentId);
            redirect.addFlashAttribute("success", "Appointment mark completed successfully.");
        } catch (ConflictException e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/manage-appointments";
    }


    // Manage services
    @GetMapping("/manage-services")
    public String manageServices(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        model.addAttribute("services", catalogService.listServices(providerId));
        model.addAttribute("provider",providerProfileService.getProfile(providerId));
        return "/provider/manage-services";
    }

    @GetMapping("/new-service")
    public String newService(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        model.addAttribute("provider",providerProfileService.getProfile(providerId));
        return "/provider/new-service";
    }

    @PostMapping("/services")
    public String createService(HttpSession session, @Valid ProviderServiceRequest request, MultipartFile imageFile, RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session, "provider");
        try{
            ProviderServiceResponse service = catalogService.create(providerId,request);
            Long serviceId = service.id();
            if(imageFile != null && !imageFile.isEmpty()){
                catalogService.saveImg(serviceId, imageFile);
            }
            redirect.addFlashAttribute("success", "A new service has been added successfully and waiting for admin review.");
        } catch (ForbiddenException e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/manage-services";
    }

    @GetMapping("/edit-service/{serviceId}")
    public String editService(HttpSession session, @PathVariable Long serviceId,Model model){
        Long providerId = UiSession.requireId(session, "provider");
        ProviderServiceResponse service = catalogService.listServices(providerId).stream()
            .filter(item -> item.id().equals(serviceId))
            .findFirst()
            .orElseThrow(() -> new NotFoundException("Service " + serviceId + "was not found."));
        model.addAttribute("service",service);
        return "/provider/edit-service";
    }

    @PostMapping("/services/{serviceId}/edit")
    public String updateService(HttpSession session, @PathVariable Long serviceId, @Valid ProviderServiceRequest request, MultipartFile imageFile, RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        try{
            catalogService.update(providerId, serviceId, request,imageFile);
            redirect.addFlashAttribute("success", "Service's detail has been submitted successfully and waiting for admin's review.");
        }
        catch (ConflictException e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/manage-services";
    }

    @PostMapping("/services/{serviceId}/archive")
    public String archiveService(@PathVariable Long serviceId, HttpSession session,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        try{
            catalogService.archive(providerId, serviceId);
            redirect.addFlashAttribute("success", "Service has been archived successfully.");
        }catch (ConflictException e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/manage-services";
    }

    @PostMapping("/services/{serviceId}/active")
    public String activeService(@PathVariable Long serviceId, HttpSession session,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        try{
            catalogService.active(providerId, serviceId);
            redirect.addFlashAttribute("success", "Service has been listed successfully.");
        }catch (ConflictException e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/manage-services";
    }

    // Review page
    @GetMapping("/reviews")
    public String listReviews(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        model.addAttribute("reviewStat",reviewService.listForProvider(providerId));
        return "provider/reviews";
    }

    @PostMapping("/reviews/{reviewId}/reply")
    public String replyReview(@PathVariable Long reviewId,@Valid ReplyRequest request, HttpSession session,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        try{
            reviewService.reply(providerId, reviewId, request);
            redirect.addFlashAttribute("success", "You have reported review successfully.");
        }catch (Exception e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/reviews";
    }

    @PostMapping("/reviews/{reviewId}/report")
    public String reportReview(@PathVariable Long reviewId,@Valid ReportRequest request, HttpSession session,RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        try{
            reportService.reportAsProvider(providerId, request);
            redirect.addFlashAttribute("success", "You have reported review successfully.");
        }catch (Exception e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/reviews";
    }

    @GetMapping("/security")
    public String security(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        ProviderResponse provider = providerProfileService.getProfile(providerId);
        model.addAttribute("provider",provider);
        return "provider/security";
    }

    @PostMapping("/change-password")
    public String changePassword(HttpSession session, @Valid ChangePasswordRequest request, RedirectAttributes redirect){
        Long providerId = UiSession.requireId(session,"provider" );
        try{
            providerProfileService.changePassword(providerId,request);
            redirect.addFlashAttribute("success", "Password changed successfully.");
        }catch (BadRequestException e){
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/providers/security";
    }

    @GetMapping("/close-account")
    public String closeAccountForm(HttpSession session, Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        ProviderResponse provider = providerProfileService.getProfile(providerId);
        model.addAttribute("provider",provider);
        return "provider/close-account";
    }

    @PostMapping("/close-account")
    public String closeAccount(HttpSession session,@RequestParam String currentPassword,Model model){
        Long providerId = UiSession.requireId(session,"provider" );
        try {
            providerProfileService.closeAccount(providerId, currentPassword);
            session.invalidate();
            return "redirect:/";
        } catch (BadRequestException e) {
            model.addAttribute("error", e.getMessage());
            return "provider/close-account";
        }
    }   

    private void addDashboardData(Long providerId, Model model){
        ProviderResponse provider = providerProfileService.getProfile(providerId);
        model.addAttribute("provider",provider);
        model.addAttribute("appointments", appointmentService.listForProvider(providerId));
        model.addAttribute("services", catalogService.listServices(providerId));
    }
}

