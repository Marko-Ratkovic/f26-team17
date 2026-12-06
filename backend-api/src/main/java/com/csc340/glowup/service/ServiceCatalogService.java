package com.csc340.glowup.service;

import com.csc340.glowup.dto.ProviderServiceRequest;
import com.csc340.glowup.dto.ProviderServiceResponse;
import com.csc340.glowup.entity.Provider;
import com.csc340.glowup.entity.ProviderService;
import com.csc340.glowup.enums.AccountStatus;
import com.csc340.glowup.enums.ServiceCategory;
import com.csc340.glowup.enums.ServiceStatus;
import com.csc340.glowup.repository.ProviderRepository;
import com.csc340.glowup.repository.ProviderServiceRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ServiceCatalogService {
    private static final String UPLOAD_DIR = "src/main/resources/static/images/services/";

    private final ProviderRepository providerRepository;
    private final ProviderServiceRepository providerServiceRepository;
    private final AppointmentService appointmentService;

    public ServiceCatalogService(
        ProviderServiceRepository providerServiceRepository,
        ProviderRepository providerRepository,
        AppointmentService appointmentService){
            this.providerServiceRepository = providerServiceRepository;
            this.providerRepository = providerRepository;
            this.appointmentService = appointmentService;
    }

    public ProviderServiceResponse create(Long providerId, ProviderServiceRequest request){
        Provider provider = findProvider(providerId);
        if(provider.getUserAccount().getAccountStatus()!=AccountStatus.ACTIVE){
            throw new ForbiddenException("Your account's status is "+provider.getUserAccount().getAccountStatus()+" and cannot create service.");
        }
        ProviderService providerService = new ProviderService();
        providerService.setProvider(provider);
        providerService.setParentService(null);
        apply(providerService, request);
        submitForReview(providerService);
        return ProviderServiceResponse.from(providerServiceRepository.save(providerService));
    }

    public ProviderServiceResponse update(
            Long providerId, Long serviceId, ProviderServiceRequest request, MultipartFile imageFile){
        ProviderService providerService = providerServiceRepository.findByIdForUpdate(serviceId)
                .orElseThrow(() -> new NotFoundException("Service "+serviceId+" was not found."));
        if(!providerService.getProvider().getId().equals(providerId)){
            throw new NotFoundException("Service "+serviceId+" was not found for provider "+providerId+".");
        }
        if(findProvider(providerId).getUserAccount().getAccountStatus()!=AccountStatus.ACTIVE){
            throw new ForbiddenException("Your account's status is "+findProvider(providerId).getUserAccount().getAccountStatus()+" and cannot create service.");
        }
        if(providerService.getStatus() == ServiceStatus.PENDING){
            throw new ConflictException("An update for this service is already pending for admin review");
        }
        if (providerService.getStatus() == ServiceStatus.REJECTED
                || providerService.getStatus() == ServiceStatus.ARCHIVED) {
            throw new ConflictException("A " + providerService.getStatus() + " service cannot be edited.");
        }
        if(providerService.getStatus() == ServiceStatus.APPROVED){
            // only one open draft at a time
            if(providerServiceRepository.existsByParentServiceIdAndStatus(providerService.getId(),ServiceStatus.PENDING)
                    || providerServiceRepository.existsByParentServiceIdAndStatus(providerService.getId(),ServiceStatus.CHANGES_REQUESTED)){
                throw new ConflictException("An update for this service is already waiting for admin review");
            }
            ProviderService draft = new ProviderService();
            draft.setProvider(providerService.getProvider());
            draft.setParentService(providerService);
            apply(draft,request);
            submitForReview(draft);
            providerServiceRepository.save(draft);
            if(imageFile != null && !imageFile.isEmpty()){
                saveImg(draft.getId(), imageFile);
            } else {
                draft.setImagePath(providerService.getImagePath());
            }
            return ProviderServiceResponse.from(draft);
        }
        apply(providerService, request);
        if(imageFile != null && !imageFile.isEmpty()){
                saveImg(providerService.getId(), imageFile);
        }
        submitForReview(providerService);
        return ProviderServiceResponse.from(providerServiceRepository.save(providerService));
    }

    public ProviderServiceResponse archive(Long providerId, Long serviceId){
        ProviderService providerService = providerServiceRepository.findByIdForUpdate(serviceId)
                .orElseThrow(() -> new NotFoundException("Service "+serviceId+" was not found."));
        if(!providerService.getProvider().getId().equals(providerId)){
            throw new NotFoundException("Service "+serviceId+" was not found for provider "+providerId+".");
        }
        if(providerService.getStatus() == ServiceStatus.ARCHIVED){
            throw new ConflictException("This service is already archived.");
        }
        archive(providerService);
        return ProviderServiceResponse.from(providerService);
    }

    ProviderService findService(Long serviceId){
        return providerServiceRepository.findById(serviceId)
                .orElseThrow(() -> new NotFoundException("Service " + serviceId + "was not found.")); 
    }

    public ProviderServiceResponse active(Long providerId, Long serviceId){
        ProviderService providerService = providerServiceRepository.findByIdForUpdate(serviceId)
                .orElseThrow(() -> new NotFoundException("Service "+serviceId+" was not found."));
        if(!providerService.getProvider().getId().equals(providerId)){
            throw new NotFoundException("Service "+serviceId+" was not found for provider "+providerId+".");
        }
        if(providerService.getStatus() == ServiceStatus.APPROVED){
            throw new ConflictException("This service is already approved.");
        }
        active(providerService);
        return ProviderServiceResponse.from(providerService);
    }

    void archive(ProviderService providerService){
        providerService.setStatus(ServiceStatus.ARCHIVED);
        providerService.setIsVisible(false);
        for(ProviderService draft : providerServiceRepository.findAllByParentServiceIdAndStatusIn(
                providerService.getId(), EnumSet.of(ServiceStatus.PENDING))){
            providerServiceRepository.delete(draft);
        }
        providerServiceRepository.save(providerService);
        appointmentService.declineRequestsForArchivedService(providerService.getId());
    }

    void active(ProviderService providerService){
        providerService.setStatus(ServiceStatus.APPROVED);
        providerService.setIsVisible(true);
        providerServiceRepository.save(providerService);
        appointmentService.declineRequestsForArchivedService(providerService.getId());
    }

    private Provider findProvider(Long providerId){
        return providerRepository.findById(providerId)
                .orElseThrow(() -> new NotFoundException("Provider "+providerId+" was not found."));
    }

    private void apply(ProviderService providerService, ProviderServiceRequest request){
            providerService.setName(request.name().trim());
            providerService.setDescription(request.description());
            providerService.setPrice(request.price());
            providerService.setCategory(request.category());
            providerService.setDurationMin(request.durationMin());
    }

    private void submitForReview(ProviderService providerService) {
        providerService.setReviewNote(null);
        providerService.setStatus(ServiceStatus.PENDING);
        providerService.setIsVisible(false);
    }

    @Transactional(readOnly = true)
    public List<ProviderServiceResponse> listServices(Long providerId){
        ensureProviderExists(providerId);
        return providerServiceRepository
        .findAllByProviderIdOrderById(providerId)
        .stream().map(ProviderServiceResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ProviderServiceResponse> listApprovedForProvider(Long providerId){
        ensureProviderExists(providerId);
        return providerServiceRepository.findPublic(null, providerId)
                .stream().map(ProviderServiceResponse::from).toList();
    }

    
    public Set<ServiceCategory> getDistinctCategoriesForProvider(Long providerId){
        ensureProviderExists(providerId);
        return providerServiceRepository.findPublic(null, providerId)
                .stream().map(ProviderService::getCategory).collect(Collectors.toCollection(() -> EnumSet.noneOf(ServiceCategory.class)));
    }

    private void ensureProviderExists(Long providerId){
        if(!providerRepository.existsById(providerId))
            throw new NotFoundException("Provider "+providerId+" was not found.");
    }

    public void saveImg(Long serviceId, MultipartFile file){
        String originalFileName = file.getOriginalFilename();
        try{
            String fileExtension = originalFileName.substring(originalFileName.lastIndexOf(".") + 1);
            String newFileName = "service_" + serviceId + "." + fileExtension;
            Path path = Paths.get(UPLOAD_DIR + newFileName);
            InputStream inputStream = file.getInputStream();
            Files.createDirectories(Paths.get(UPLOAD_DIR));
            Files.copy(inputStream,path,StandardCopyOption.REPLACE_EXISTING);
            ProviderService service = providerServiceRepository.findById(serviceId).orElseThrow(() -> new NotFoundException("Service " + serviceId + " was not found."));
            service.setImagePath(newFileName);
            providerServiceRepository.save(service);
        } catch (Exception e){
            e.printStackTrace();
        }
    }
}
