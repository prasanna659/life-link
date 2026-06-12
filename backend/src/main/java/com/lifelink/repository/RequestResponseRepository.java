package com.lifelink.repository;

import com.lifelink.entity.RequestResponse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RequestResponseRepository extends JpaRepository<RequestResponse, Long> {
    Optional<RequestResponse> findByRequestIdAndDonorId(Long requestId, Long donorId);
    List<RequestResponse> findByRequestId(Long requestId);
    List<RequestResponse> findByDonorId(Long donorId);
}
