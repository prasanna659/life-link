package com.lifelink.service;

import com.lifelink.dto.request.BloodRequestDto;
import com.lifelink.entity.BloodRequest;
import com.lifelink.entity.Donor;
import com.lifelink.entity.RequestResponse;
import com.lifelink.entity.User;
import com.lifelink.exception.ApiException;
import com.lifelink.model.enums.*;
import com.lifelink.repository.BloodRequestRepository;
import com.lifelink.repository.DonorRepository;
import com.lifelink.repository.RequestResponseRepository;
import com.lifelink.repository.UserRepository;
import com.lifelink.security.SecurityUtils;
import com.lifelink.util.DataMaskingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BloodRequestService {

    private final BloodRequestRepository bloodRequestRepository;
    private final RequestResponseRepository requestResponseRepository;
    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final EmailService emailService;

    @Transactional
    public BloodRequest createRequest(BloodRequestDto dto) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (SecurityUtils.getCurrentRole() != Role.RECIPIENT) {
            throw new ApiException("Only recipients can create requests", HttpStatus.FORBIDDEN);
        }

        BloodRequest request = BloodRequest.builder()
                .requestedBy(userId)
                .bloodGroup(dto.getBloodGroup())
                .units(dto.getUnits())
                .hospital(dto.getHospital())
                .city(dto.getCity())
                .urgency(dto.getUrgency())
                .deadline(dto.getDeadline())
                .status(RequestStatus.OPEN)
                .build();
        request = bloodRequestRepository.save(request);
        auditService.log(AuditAction.BLOOD_REQUEST_CREATE, userId, request.getId(), "blood_requests");

        notifyMatchingDonors(request);
        return request;
    }

    public Page<BloodRequest> getRequests(Pageable pageable) {
        Role role = SecurityUtils.getCurrentRole();
        Long userId = SecurityUtils.getCurrentUserId();
        if (role == Role.RECIPIENT) {
            return bloodRequestRepository.findByRequestedBy(userId, pageable);
        }
        if (role == Role.DONOR) {
            User donorUser = userRepository.findById(userId).orElseThrow();
            return bloodRequestRepository.findByStatus(RequestStatus.OPEN, pageable)
                    .map(r -> r);
        }
        return bloodRequestRepository.findAll(pageable);
    }

    public BloodRequest getRequest(Long id) {
        return bloodRequestRepository.findById(id)
                .orElseThrow(() -> new ApiException("Request not found", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public RequestResponse respondToRequest(Long requestId) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (SecurityUtils.getCurrentRole() != Role.DONOR) {
            throw new ApiException("Only donors can respond", HttpStatus.FORBIDDEN);
        }

        BloodRequest request = getRequest(requestId);
        if (request.getStatus() != RequestStatus.OPEN) {
            throw new ApiException("Request is not open", HttpStatus.BAD_REQUEST);
        }

        Donor donor = donorRepository.findByUserId(userId)
                .orElseThrow(() -> new ApiException("Donor profile not found", HttpStatus.NOT_FOUND));

        if (requestResponseRepository.findByRequestIdAndDonorId(requestId, donor.getId()).isPresent()) {
            throw new ApiException("Already responded", HttpStatus.CONFLICT);
        }

        RequestResponse response = RequestResponse.builder()
                .requestId(requestId)
                .donorId(donor.getId())
                .status(ResponseStatus.PENDING)
                .build();
        response = requestResponseRepository.save(response);
        auditService.log(AuditAction.REQUEST_RESPONSE, userId, response.getId(), "request_responses");

        User donorUser = userRepository.findById(userId).orElseThrow();
        User recipient = userRepository.findById(request.getRequestedBy()).orElseThrow();
        emailService.sendDonorResponseEmail(recipient.getEmail(), DataMaskingUtil.maskPhone(donorUser.getPhone()));
        notificationService.createNotification(recipient.getId(),
                "A donor responded to your blood request #" + requestId);

        return response;
    }

    @Transactional
    public BloodRequest updateStatus(Long id, RequestStatus status) {
        BloodRequest request = getRequest(id);
        if (!SecurityUtils.isAdmin() && !request.getRequestedBy().equals(SecurityUtils.getCurrentUserId())) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        request.setStatus(status);
        auditService.log(AuditAction.REQUEST_STATUS_UPDATE, SecurityUtils.getCurrentUserId(), id, "blood_requests");
        return bloodRequestRepository.save(request);
    }

    @Transactional
    public void cancelRequest(Long id) {
        BloodRequest request = getRequest(id);
        if (!request.getRequestedBy().equals(SecurityUtils.getCurrentUserId())) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        request.setStatus(RequestStatus.CANCELLED);
        bloodRequestRepository.save(request);
    }

    private void notifyMatchingDonors(BloodRequest request) {
        List<User> donors = userRepository.findByBloodGroupAndCityAndRole(
                request.getBloodGroup(), request.getCity(), Role.DONOR);

        for (User donor : donors) {
            notificationService.createNotification(donor.getId(),
                    "New blood request: " + request.getBloodGroup() + " in " + request.getCity());
            if (request.getUrgency() == Urgency.CRITICAL) {
                emailService.sendCriticalRequestEmail(donor.getEmail(),
                        request.getBloodGroup().name(), request.getCity());
            } else {
                emailService.sendBloodRequestMatchEmail(donor.getEmail(),
                        request.getBloodGroup().name(), request.getCity(), request.getUrgency().name());
            }
        }
    }
}
