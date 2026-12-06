package com.csc340.glowup.mvc;

import com.csc340.glowup.dto.*;
import com.csc340.glowup.entity.Appointment;
import com.csc340.glowup.enums.*;
import com.csc340.glowup.service.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

// The page that shows the published reviews of a provider, and the forms to report a review or reply. 
@Controller
public class CustomerProviderReviewsUiController {
    
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);
    private final ReviewService reviewService;
    private final ReviewReportService reportService;
    private final Validator validator;

    public CustomerProviderReviewsUiController(ReviewService reviewService, ReviewReportService reportService, Validator validator) {
        this.reviewService = reviewService;
        this.reportService = reportService;
        this.validator = validator;

    }

    // stars filter to one rating and sort is NEWEST (the default), HIGHEST, or LOWEST
    @GetMapping("/customers/providers/{providerId}/reviews")
    public String providerReviews(@PathVariable Long providerId,
            @RequestParam(required = false) Integer stars,
            @RequestParam(required = false) String sort,
            HttpSession session,
            Model model) {
        Long customerId = UiSession.requireId(session, "customer");
        ProviderReviewsResponse provider = reviewService.listForProvider(providerId);
        Set<Long> ownReviewIds = reviewService.listForCustomer(customerId).stream()
                .map(ReviewResponse::id)
                .collect(Collectors.toSet());
        
        List<ReviewResponse> shown = new ArrayList<>(provider.reviews());
        if (stars != null) {
            shown.removeIf(review -> !stars.equals(review.rating()));
        }
        sortReviews(shown, sort);

        model.addAttribute("providerId", providerId);
        model.addAttribute("providerName", provider.providerName());
        model.addAttribute("averageText", provider.averageRating() == null
                ? null : String.format(Locale.US, "%.1f", provider.averageRating()));
        model.addAttribute("reviewCount", provider.reviewCount());
        model.addAttribute("breakdown", breakdown(provider.reviews()));
        model.addAttribute("reviews", rows(shown, ownReviewIds));
        model.addAttribute("shownCount", shown.size());
        model.addAttribute("selectedStars", stars == null ? "" : String.valueOf(stars));
        model.addAttribute("selectedSort", sort == null ? "NEWEST" : sort);
        model.addAttribute("reasonOptions", reasonOptions());
        return "customer/provider-reviews";
    }

    // A refused report goes back to the same page with the message, not to the error page.
    @PostMapping("/customers/providers/{providerId}/reviews/{reviewId}/report")
    public String report(@PathVariable Long providerId,
            @PathVariable Long reviewId,
            @RequestParam String target,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String details,
            HttpSession session,
            RedirectAttributes redirect) {
        Long customerId = UiSession.requireId(session, "customer");
        try {
            ReportRequest request = new ReportRequest(reviewId, parseTarget(target), parseReason(reason), details);
            Set<ConstraintViolation<ReportRequest>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                throw new BadRequestException(violations.stream()
                        .map(violation -> violation.getPropertyPath() + ": " + violation.getMessage())
                        .sorted()
                        .collect(Collectors.joining("; ")));
            }
            reportService.reportAsCustomer(customerId, request);
            redirect.addFlashAttribute("success", 
                    "Thank you. Your report was sent to the moderator. The content stays visible while they check it");
        } catch (BadRequestException | ConflictException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/customers/providers/" + providerId + "/reviews";
    }


    // helper methods

    private void sortReviews(List<ReviewResponse> reviews, String sort) {
        if ("HIGHEST".equals(sort)) {
            reviews.sort(Comparator.comparing(ReviewResponse::rating).reversed()
                    .thenComparing(ReviewResponse::createdAt, Comparator.reverseOrder()));
        } else if ("LOWEST".equals(sort)) {
            reviews.sort(Comparator.comparing(ReviewResponse::rating)
                    .thenComparing(ReviewResponse::createdAt, Comparator.reverseOrder()));
        } else {
            reviews.sort(Comparator.comparing(ReviewResponse::createdAt, Comparator.reverseOrder()));
        }
    }

    // one row per star, from 5 down to 1.
    private List<Map<String, Object>> breakdown(List<ReviewResponse> reviews) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int star = 5; star >= 1; star--) {
            final int current = star;
            long count = reviews.stream().filter(review -> review.rating() == current).count();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("label", star == 1 ? "1 star" : star + " stars");
            row.put("count", count);
            row.put("percent", reviews.isEmpty() ? 0 : count * 100 / reviews.size());
            rows.add(row);
        }
        return rows;
    }

    private List<Map<String, Object>> rows(List<ReviewResponse> reviews, Set<Long> ownReviewIds) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ReviewResponse review : reviews) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", review.id());
            row.put("appointmentId", review.appointmentId());
            row.put("name", shortName(review.customerName()));
            row.put("service", review.serviceName());
            row.put("rating", review.rating());
            row.put("when", review.createdAt().atZoneSameInstant(Appointment.TIME_ZONE).format(dateFormatter));
            row.put("comment", review.comment());
            row.put("own", ownReviewIds.contains(review.id()));
            row.put("reply", review.reply());
            rows.add(row);
        }
        return rows;
    }

    // "Linda Johnson" becomes "Linda J." so reviews do not show full names
    private String shortName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "A customer";
        }
        String[] parts = fullName.trim().split("\\s+");
        return parts.length == 1 ? parts[0] : parts[0] + " " + parts[parts.length - 1].charAt(0) + ".";
    }

    private AdminTargetType parseTarget(String target) {
        if ("REVIEW".equals(target)) {
            return AdminTargetType.REVIEW;
        }
        if ("REPLY".equals(target)) {
            return AdminTargetType.REPLY;
        }
        throw new BadRequestException("Choose whether you are reporting the review or the reply.");
    }

    private ReportReason parseReason(String reason) {
        try {
            return ReportReason.valueOf(reason.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new BadRequestException("Please choose a reason for the report.");
        }
    }

    private List<Map<String, String>> reasonOptions() {
        return List.of(
                option("HARASSMENT", "Harassment"),
                option("THREATS", "Threats"),
                option("HATE_OR_EXPLICIT", "Hate or explicit content"),
                option("PERSONAL_INFORMATION", "Personal information"),
                option("SPAM", "Spam"),
                option("OFF_TOPIC", "Off-topic content"));
    } 

    private Map<String, String> option(String value, String label) {
        Map<String, String> option = new LinkedHashMap<>();
        option.put("value", value);
        option.put("label", label);
        return option;
    }

}
