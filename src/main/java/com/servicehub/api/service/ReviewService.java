package com.servicehub.api.service;

import com.servicehub.api.exception.BusinessRuleException;
import com.servicehub.api.exception.ResourceNotFoundException;
import com.servicehub.api.model.RequestStatus;
import com.servicehub.api.model.Review;
import com.servicehub.api.model.ServiceRequest;
import com.servicehub.api.model.User;
import com.servicehub.api.model.dto.ReviewRequest;
import com.servicehub.api.model.dto.ReviewResponse;
import com.servicehub.api.repository.ReviewRepository;
import com.servicehub.api.repository.ServiceRequestRepository;
import com.servicehub.api.util.InputSanitizer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository repository;
    private final ServiceRequestRepository requestRepository;
    private final ServiceOfferingService offeringService;
    private final CurrentUserService currentUser;

    public ReviewService(ReviewRepository repository,
                         ServiceRequestRepository requestRepository,
                         ServiceOfferingService offeringService,
                         CurrentUserService currentUser) {
        this.repository = repository;
        this.requestRepository = requestRepository;
        this.offeringService = offeringService;
        this.currentUser = currentUser;
    }

    @Transactional
    public ReviewResponse create(Long requestId, ReviewRequest body) {
        ServiceRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de servico nao encontrada: " + requestId));
        User reviewer = currentUser.get();
        if (!request.getClient().getId().equals(reviewer.getId())) {
            throw new AccessDeniedException("Somente quem abriu a ordem pode avaliar");
        }
        if (request.getStatus() != RequestStatus.COMPLETED) {
            throw new BusinessRuleException("A ordem ainda nao foi concluida");
        }
        if (repository.existsByRequestId(requestId)) {
            throw new BusinessRuleException("Esta ordem ja foi avaliada");
        }

        Review review = Review.builder()
                .request(request)
                .reviewer(reviewer)
                .rating(body.rating())
                .comment(InputSanitizer.clean(body.comment()))
                .build();
        return ReviewResponse.from(repository.save(review));
    }

    public Page<ReviewResponse> findByService(Long serviceId, Pageable pageable) {
        offeringService.findVisible(serviceId);
        return repository.findByRequestServiceId(serviceId, pageable).map(ReviewResponse::from);
    }

    public ReviewResponse findById(Long id) {
        return repository.findById(id)
                .map(ReviewResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Avaliacao nao encontrada: " + id));
    }
}
