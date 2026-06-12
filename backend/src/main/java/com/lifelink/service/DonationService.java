package com.lifelink.service;

import com.lifelink.dto.request.DonationRequest;
import com.lifelink.entity.Donation;
import com.lifelink.entity.Donor;
import com.lifelink.exception.ApiException;
import com.lifelink.model.enums.AuditAction;
import com.lifelink.model.enums.RequestStatus;
import com.lifelink.repository.BloodRequestRepository;
import com.lifelink.repository.DonationRepository;
import com.lifelink.repository.DonorRepository;
import com.lifelink.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DonationService {

    private final DonationRepository donationRepository;
    private final DonorRepository donorRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final InventoryService inventoryService;
    private final AuditService auditService;

    public Page<Donation> getDonorDonations(Long donorId, Pageable pageable) {
        Donor donor = donorRepository.findById(donorId)
                .orElseThrow(() -> new ApiException("Donor not found", HttpStatus.NOT_FOUND));
        if (!donor.getUserId().equals(SecurityUtils.getCurrentUserId()) && !SecurityUtils.isAdmin()) {
            throw new ApiException("Access denied", HttpStatus.FORBIDDEN);
        }
        return donationRepository.findByDonorId(donorId, pageable);
    }

    @Transactional
    public Donation recordDonation(DonationRequest request) {
        if (!SecurityUtils.isAdmin()) {
            throw new ApiException("Only admin can record donations", HttpStatus.FORBIDDEN);
        }

        Donor donor = donorRepository.findById(request.getDonorId())
                .orElseThrow(() -> new ApiException("Donor not found", HttpStatus.NOT_FOUND));

        Donation donation = Donation.builder()
                .donorId(request.getDonorId())
                .requestId(request.getRequestId())
                .units(request.getUnits())
                .build();
        donation = donationRepository.save(donation);

        donor.setTotalDonations(donor.getTotalDonations() + 1);
        donor.setLastDonation(LocalDate.now());
        donorRepository.save(donor);

        if (request.getRequestId() != null) {
            bloodRequestRepository.findById(request.getRequestId()).ifPresent(req -> {
                req.setStatus(RequestStatus.FULFILLED);
                bloodRequestRepository.save(req);
            });
        }

        auditService.log(AuditAction.DONATION_RECORDED, SecurityUtils.getCurrentUserId(), donation.getId(), "donations");
        return donation;
    }
}
