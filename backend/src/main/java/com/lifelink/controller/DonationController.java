package com.lifelink.controller;

import com.lifelink.dto.request.DonationRequest;
import com.lifelink.entity.Donation;
import com.lifelink.service.DonationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/donations")
@RequiredArgsConstructor
public class DonationController {

    private final DonationService donationService;

    @GetMapping("/donor/{id}")
    public ResponseEntity<Page<Donation>> getDonorDonations(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(donationService.getDonorDonations(id, PageRequest.of(page, size)));
    }

    @PostMapping
    public ResponseEntity<Donation> record(@Valid @RequestBody DonationRequest request) {
        return ResponseEntity.ok(donationService.recordDonation(request));
    }
}
