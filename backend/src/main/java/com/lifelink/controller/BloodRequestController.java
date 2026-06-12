package com.lifelink.controller;

import com.lifelink.dto.request.BloodRequestDto;
import com.lifelink.entity.BloodRequest;
import com.lifelink.entity.RequestResponse;
import com.lifelink.model.enums.RequestStatus;
import com.lifelink.service.BloodRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class BloodRequestController {

    private final BloodRequestService bloodRequestService;

    @PostMapping
    public ResponseEntity<BloodRequest> create(@Valid @RequestBody BloodRequestDto dto) {
        return ResponseEntity.ok(bloodRequestService.createRequest(dto));
    }

    @GetMapping
    public ResponseEntity<Page<BloodRequest>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(bloodRequestService.getRequests(PageRequest.of(page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BloodRequest> get(@PathVariable Long id) {
        return ResponseEntity.ok(bloodRequestService.getRequest(id));
    }

    @PutMapping("/{id}/respond")
    public ResponseEntity<RequestResponse> respond(@PathVariable Long id) {
        return ResponseEntity.ok(bloodRequestService.respondToRequest(id));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<BloodRequest> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        RequestStatus status = RequestStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(bloodRequestService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> cancel(@PathVariable Long id) {
        bloodRequestService.cancelRequest(id);
        return ResponseEntity.ok(Map.of("message", "Request cancelled"));
    }
}
