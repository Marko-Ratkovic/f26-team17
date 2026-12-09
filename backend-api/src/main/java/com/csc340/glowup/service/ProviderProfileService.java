package com.csc340.glowup.service;

import com.csc340.glowup.entity.Customer;
import com.csc340.glowup.entity.Provider;
import com.csc340.glowup.entity.UserAccount;
import com.csc340.glowup.enums.AccountRole;
import com.csc340.glowup.enums.AccountStatus;
import com.csc340.glowup.enums.AppointmentStatus;
import com.csc340.glowup.repository.ProviderRepository;
import com.csc340.glowup.repository.UserAccountRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.csc340.glowup.dto.AppointmentResponse;
import com.csc340.glowup.dto.ChangePasswordRequest;
import com.csc340.glowup.dto.ProviderRegistrationRequest;
import com.csc340.glowup.dto.ProviderResponse;
import com.csc340.glowup.dto.ProviderUpdateRequest;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class ProviderProfileService {
    
    private final ProviderRepository providerRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProviderScheduleService providerScheduleService;
    private final AppointmentService appointmentService;

    private static final String UPLOAD_DIR = "src/main/resources/static/images/providers/";

    public ProviderProfileService(
        ProviderRepository providerRepository,
        UserAccountRepository userAccountRepository,
        PasswordEncoder passwordEncoder,
        ProviderScheduleService providerScheduleService,
        AppointmentService appointmentService){
        this.providerRepository = providerRepository;
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.providerScheduleService = providerScheduleService;
        this.appointmentService = appointmentService;
    }

    public List<Provider> findAll(){
        return providerRepository.findAll();
    }

    public ProviderResponse register(ProviderRegistrationRequest request){
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        ensureEmailAvailable(email);
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadRequestException("Password must be no more than 72 UTF-8 bytes.");
        }
        UserAccount userAccount = new UserAccount();
        userAccount.setEmail(email);
        userAccount.setPassword(passwordEncoder.encode(request.password()));
        userAccount.setAccountRole(AccountRole.PROVIDER);
        userAccount.setPhoneNumber(normalizePhone(request.phoneNumber()));
        userAccount.setAccountStatus(AccountStatus.PENDING_APPROVAL);
        UserAccount savedUser = userAccountRepository.save(userAccount);

        Provider provider = new Provider();
        provider.setUserAccount(savedUser);
        provider.setName(request.name().trim());
        provider.setBusinessName(request.businessName().trim());
        provider.setBio(request.bio());
        provider.setCertifications(request.certifications());
        provider.setYearsOfExperience(request.yearsOfExperience());
        provider.setImagePath(request.imagePath());
        provider.setAddressLine(request.addressLine());        
        provider.setCity(request.city());    
        provider.setState(request.state());    
        provider.setZipcode(request.zipcode()); 
        Provider saved = providerRepository.save(provider);
        providerScheduleService.createWeek(saved, request.availableDays(), request.openTime(), request.closeTime());
        return ProviderResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public ProviderResponse authenticate(String email, String password){
        UserAccount userAccount = userAccountRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new BadRequestException("Invalid email or password."));
        if(!passwordEncoder.matches(password, userAccount.getPassword())){
            throw new BadRequestException("Invalid email or password.");
        }
        Provider provider = findProvider(userAccount.getProvider().getId());
        return ProviderResponse.from(provider);
    }

    @Transactional
    public void changePassword(Long providerId, ChangePasswordRequest request) {
        UserAccount userAccount = findProvider(providerId).getUserAccount();
        if (!passwordEncoder.matches(request.currentPassword(), userAccount.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), userAccount.getPassword())) {
            throw new BadRequestException("New password must be different from the current password");
        }
        userAccount.setPassword(passwordEncoder.encode(request.newPassword()));
    }

    @Transactional
    public void closeAccount(Long providerId, String password) {
        Provider provider = findProvider(providerId);
        UserAccount userAccount = provider.getUserAccount();

        if(!passwordEncoder.matches(password, userAccount.getPassword())){
            throw new BadRequestException("Invalid password.");
        }

        for (AppointmentResponse appointment : appointmentService.listForProvider(providerId)) {
            if (appointment.status().equals(AppointmentStatus.CONFIRMED)) {
                appointmentService.cancelByProvider(providerId, appointment.id(), "The provider closed their account.");
            } else if (appointment.status().equals(AppointmentStatus.REQUESTED)){
                appointmentService.decline(providerId, appointment.id(), "The provider closed their account.");
            }
        }
        userAccount.setAccountStatus(AccountStatus.DEACTIVATED);
    }

    public void activateAccount(Long providerId){
        Provider provider = findProvider(providerId);
        UserAccount userAccount = provider.getUserAccount();
        userAccount.setAccountStatus(AccountStatus.ACTIVE);
    }

    @Transactional(readOnly = true)
    public List<ProviderResponse> listForCustomer(){
        List<Provider> providers = providerRepository.findByUserAccountAccountStatus(AccountStatus.ACTIVE);
        return providers.stream().map(ProviderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProviderResponse getPublicProfile(Long providerId){
        Provider provider = findProvider(providerId);
        if (provider.getUserAccount().getAccountStatus() != AccountStatus.ACTIVE) {
            throw new NotFoundException("Provider " + providerId + " was not found.");
        }
        return ProviderResponse.from(provider);
    }

    @Transactional(readOnly = true)
    public ProviderResponse getProfile(Long providerId){
        return ProviderResponse.from(findProvider(providerId));
    }

    Provider findProvider(Long providerId){
        return providerRepository.findById(providerId)
                .orElseThrow(() -> new NotFoundException("Provider " + providerId + " was not found."));
    }

    public ProviderResponse updateProfile(Long provideId, ProviderUpdateRequest request){
        Provider provider = findProvider(provideId);
        provider.setName(request.name().trim());
        provider.getUserAccount().setPhoneNumber(request.phoneNumber());
        provider.setBusinessName(request.businessName());
        provider.setBio(request.bio());
        provider.setCertifications(request.certifications());
        if (request.yearsOfExperience() != null) {
            provider.setYearsOfExperience(request.yearsOfExperience());
        }
        provider.setAddressLine(request.addressLine());        
        provider.setCity(request.city());    
        provider.setState(request.state());    
        provider.setZipcode(request.zipcode());    
        return ProviderResponse.from(providerRepository.save(provider));
    }

    private static String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }
        String digits = phone.replaceAll("[^0-9+]", "");
        return digits.isEmpty() ? null : digits;
    }

    private void ensureEmailAvailable(String email) {
        if (userAccountRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("An account with that email already exists.");
        }
    }

    public void saveImg(Long providerId, MultipartFile file){
        String originalFileName = file.getOriginalFilename();
        try {
            String fileExtension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1);
            String newFileName = "provider_" + providerId + "." + fileExtension;
            Path path = Paths.get(UPLOAD_DIR + newFileName);
            InputStream inputStream = file.getInputStream();
            Files.createDirectories(Paths.get(UPLOAD_DIR)); 
            Files.copy(inputStream, path, StandardCopyOption.REPLACE_EXISTING);
            Provider provider = providerRepository.findById(providerId).orElseThrow(() -> new NotFoundException("Provider " + providerId + " was not found."));
            provider.setImagePath(newFileName);
            providerRepository.save(provider);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
