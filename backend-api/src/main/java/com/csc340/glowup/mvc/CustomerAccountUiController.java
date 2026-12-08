package com.csc340.glowup.mvc;

import com.csc340.glowup.service.BadRequestException;
import com.csc340.glowup.service.CustomerAccountService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

// The page where a customer closes their account.
@Controller
public class CustomerAccountUiController {

    private final CustomerAccountService accountService;

    public CustomerAccountUiController(CustomerAccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/customers/close-account")
    public String closeAccountPage(HttpSession session) {
        UiSession.requireId(session, "customer");
        return "customer/close-account";
    }

    // On success the session is ended, so the customer is logged out and sent to the home page.
    @PostMapping("/customers/close-account")
    public String closeAccount(@RequestParam String currentPassword,
            @RequestParam(required = false) String acknowledged,
            HttpSession session,
            Model model) {
        Long customerId = UiSession.requireId(session, "customer");
        try {
            if (acknowledged == null) {
                throw new BadRequestException("Please confirm that you understand what closing your account does.");
            }
            accountService.closeAccount(customerId, currentPassword);
            session.invalidate();
            return "redirect:/";
        } catch (BadRequestException e) {
            model.addAttribute("error", e.getMessage());
            return "customer/close-account";
        }
    }
}
