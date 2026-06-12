package com.lifelink.controller;

import com.lifelink.dto.request.DonorUpdateRequest;
import com.lifelink.dto.response.DonorResponse;
import com.lifelink.dto.response.PagedResponse;
import com.lifelink.model.enums.BloodGroup;
import com.lifelink.service.DonorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/donors")
@RequiredArgsConstructor
public class DonorController {

    private final DonorService donorService;

    @GetMapping
    public ResponseEntity<PagedResponse<DonorResponse>> searchDonors(
            @RequestParam(required = false) BloodGroup bloodGroup,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(donorService.searchDonors(bloodGroup, city, PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonorResponse> getDonor(@PathVariable Long id) {
        return ResponseEntity.ok(donorService.getDonor(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DonorResponse> updateDonor(@PathVariable Long id, @RequestBody DonorUpdateRequest request) {
        return ResponseEntity.ok(donorService.updateDonor(id, request));
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<DonorResponse> toggleAvailability(
            @PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean available = body.getOrDefault("available", true);
        return ResponseEntity.ok(donorService.toggleAvailability(id, available));
    }
}
