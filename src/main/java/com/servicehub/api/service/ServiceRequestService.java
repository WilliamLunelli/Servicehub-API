package com.servicehub.api.service;

import com.servicehub.api.exception.BusinessRuleException;
import com.servicehub.api.exception.InvalidTransitionException;
import com.servicehub.api.exception.ResourceNotFoundException;
import com.servicehub.api.model.RequestStatus;
import com.servicehub.api.model.Role;
import com.servicehub.api.model.ServiceOffering;
import com.servicehub.api.model.ServiceRequest;
import com.servicehub.api.model.User;
import com.servicehub.api.model.dto.ServiceRequestCreate;
import com.servicehub.api.model.dto.ServiceRequestResponse;
import com.servicehub.api.repository.ServiceOfferingRepository;
import com.servicehub.api.repository.ServiceRequestRepository;
import com.servicehub.api.util.InputSanitizer;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ServiceRequestService {

    private final ServiceRequestRepository repository;
    private final ServiceOfferingRepository offeringRepository;
    private final CurrentUserService currentUser;

    public ServiceRequestService(ServiceRequestRepository repository,
                                 ServiceOfferingRepository offeringRepository,
                                 CurrentUserService currentUser) {
        this.repository = repository;
        this.offeringRepository = offeringRepository;
        this.currentUser = currentUser;
    }

    @Transactional
    public ServiceRequestResponse create(ServiceRequestCreate request) {
        User client = currentUser.get();
        ServiceOffering offering = offeringRepository.findById(request.serviceId())
                .orElseThrow(() -> new ResourceNotFoundException("Servico nao encontrado: " + request.serviceId()));
        if (!offering.isActive()) {
            throw new BusinessRuleException("O servico esta inativo");
        }
        if (offering.getProvider().getId().equals(client.getId())) {
            throw new BusinessRuleException("Nao e possivel contratar o proprio servico");
        }

        ServiceRequest serviceRequest = ServiceRequest.builder()
                .service(offering)
                .client(client)
                .status(RequestStatus.PENDING)
                .scheduledAt(request.scheduledAt())
                .notes(InputSanitizer.clean(request.notes()))
                .totalPrice(offering.getPrice()) // preco congelado no momento da contratacao
                .build();
        return ServiceRequestResponse.from(repository.save(serviceRequest));
    }

    public ServiceRequestResponse findById(Long id) {
        ServiceRequest request = find(id);
        requireParticipant(request, currentUser.get());
        return ServiceRequestResponse.from(request);
    }

    /** Primeiro a permissao sobre a ordem (403), depois a transicao (409), depois quem pode faze-la (403). */
    @Transactional
    public ServiceRequestResponse changeStatus(Long id, RequestStatus next) {
        ServiceRequest request = find(id);
        User user = currentUser.get();
        requireParticipant(request, user);

        if (!request.getStatus().canChangeTo(next)) {
            throw new InvalidTransitionException(
                    "Nao e possivel mudar de " + request.getStatus() + " para " + next + ".");
        }
        boolean managesService = user.getRole() == Role.ADMIN
                || request.getService().getProvider().getId().equals(user.getId());
        if (next != RequestStatus.CANCELLED && !managesService) {
            throw new AccessDeniedException("Somente o prestador do servico pode fazer esta mudanca");
        }

        request.setStatus(next);
        return ServiceRequestResponse.from(repository.saveAndFlush(request));
    }

    private ServiceRequest find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de servico nao encontrada: " + id));
    }

    private void requireParticipant(ServiceRequest request, User user) {
        boolean participant = user.getRole() == Role.ADMIN
                || request.getClient().getId().equals(user.getId())
                || request.getService().getProvider().getId().equals(user.getId());
        if (!participant) {
            throw new AccessDeniedException("Voce nao participa desta ordem");
        }
    }
}
