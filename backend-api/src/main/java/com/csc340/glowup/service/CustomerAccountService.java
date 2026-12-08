package com.csc340.glowup.service;

import com.csc340.glowup.dto.AppointmentResponse;
import com.csc340.glowup.entity.Customer;
import com.csc340.glowup.entity.UserAccount;
import com.csc340.glowup.enums.AccountStatus;
import com.csc340.glowup.enums.AppointmentStatus;
import com.csc340.glowup.repository.CustomerRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Closing a customer account. It is kept apart from CustomerService because it also cancels appointments.
@Service
public class CustomerAccountService {

    private final CustomerRepository customerRepository;
    private final AppointmentService appointmentService;
    private final PasswordEncoder passwordEncoder;

    public CustomerAccountService(CustomerRepository customerRepository,
            AppointmentService appointmentService,
            PasswordEncoder passwordEncoder) {
        this.customerRepository = customerRepository;
        this.appointmentService = appointmentService;
        this.passwordEncoder = passwordEncoder;
    }

    // Checks the password, cancels the appointments that are still ahead, then deactivates the account.
    // It all happens in one transaction, so a failure leaves the account and the appointments unchanged.
    @Transactional
    public void closeAccount(Long customerId, String password) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found."));
        UserAccount account = customer.getUserAccount();

        if (!passwordEncoder.matches(password, account.getPassword())) {
            throw new BadRequestException("Password is incorrect.");
        }

        for (AppointmentResponse appointment : appointmentService.listForCustomer(customerId)) {
            if (isStillAhead(appointment)) {
                appointmentService.cancelByCustomer(customerId, appointment.id(), "The customer closed their account.");
            }
        }

        account.setAccountStatus(AccountStatus.DEACTIVATED);
    }

    // a waiting request or a confirmed appointment that has not happened yet
    private boolean isStillAhead(AppointmentResponse appointment) {
        return (appointment.status() == AppointmentStatus.REQUESTED && !appointment.expired())
                || (appointment.status() == AppointmentStatus.CONFIRMED && !appointment.completed());
    }
}
