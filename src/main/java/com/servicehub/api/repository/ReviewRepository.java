package com.servicehub.api.repository;

import com.servicehub.api.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByRequestId(Long requestId);

    Page<Review> findByRequestServiceId(Long serviceId, Pageable pageable);
}
