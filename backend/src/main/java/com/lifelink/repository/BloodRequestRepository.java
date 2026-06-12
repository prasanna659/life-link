package com.lifelink.repository;

import com.lifelink.entity.BloodRequest;
import com.lifelink.model.enums.BloodGroup;
import com.lifelink.model.enums.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    Page<BloodRequest> findByRequestedBy(Long requestedBy, Pageable pageable);
    Page<BloodRequest> findByStatus(RequestStatus status, Pageable pageable);
    List<BloodRequest> findByBloodGroupAndCityAndStatus(BloodGroup bloodGroup, String city, RequestStatus status);
    long countByStatus(RequestStatus status);
}
