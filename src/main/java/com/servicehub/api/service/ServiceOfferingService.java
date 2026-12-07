package com.servicehub.api.service;

import com.servicehub.api.exception.ResourceNotFoundException;
import com.servicehub.api.model.Role;
import com.servicehub.api.model.ServiceOffering;
import com.servicehub.api.model.dto.ServiceOfferingRequest;
import com.servicehub.api.model.dto.ServiceOfferingResponse;
import com.servicehub.api.repository.ServiceOfferingRepository;
import com.servicehub.api.repository.UserRepository;
import com.servicehub.api.util.InputSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ServiceOfferingService {

    private final ServiceOfferingRepository repository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUser;

    public ServiceOfferingService(ServiceOfferingRepository repository,
                                  UserRepository userRepository,
                                  CurrentUserService currentUser) {
        this.repository = repository;
        this.userRepository = userRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public ServiceOfferingResponse create(ServiceOfferingRequest request) {
        ServiceOffering offering = ServiceOffering.builder()
                .title(InputSanitizer.clean(request.title()))
                .description(InputSanitizer.clean(request.description()))
                .price(request.price())
                .category(request.category())
                .provider(currentUser.get())
                .build();
        return ServiceOfferingResponse.from(repository.save(offering));
    }

    public Page<ServiceOfferingResponse> findActive(Pageable pageable) {
        return repository.findByActiveTrue(pageable).map(ServiceOfferingResponse::from);
    }

    public ServiceOfferingResponse findById(Long id) {
        return ServiceOfferingResponse.from(findVisible(id));
    }

    /** Servico inativo responde 404, exceto para o dono e o ADMIN. */
    public ServiceOffering findVisible(Long id) {
        return repository.findById(id)
                .filter(offering -> offering.isActive() || canSeeInactive(offering))
                .orElseThrow(() -> new ResourceNotFoundException("Servico nao encontrado: " + id));
    }

    private boolean canSeeInactive(ServiceOffering offering) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .map(user -> user.getRole() == Role.ADMIN || user.getId().equals(offering.getProvider().getId()))
                .orElse(false);
    }
}
