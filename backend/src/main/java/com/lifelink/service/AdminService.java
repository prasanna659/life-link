package com.lifelink.service;

import com.lifelink.dto.response.DonorResponse;
import com.lifelink.dto.response.PagedResponse;
import com.lifelink.entity.AuditLog;
import com.lifelink.entity.BloodInventory;
import com.lifelink.entity.BloodRequest;
import com.lifelink.entity.Donor;
import com.lifelink.entity.User;
import com.lifelink.model.enums.BloodGroup;
import com.lifelink.model.enums.RequestStatus;
import com.lifelink.model.enums.Role;
import com.lifelink.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final BloodRequestRepository bloodRequestRepository;
    private final BloodInventoryRepository inventoryRepository;
    private final AuditService auditService;
    private final UserMapper userMapper;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDonors", userRepository.countByRole(Role.DONOR));
        stats.put("totalRequests", bloodRequestRepository.count());
        stats.put("fulfilledRequests", bloodRequestRepository.countByStatus(RequestStatus.FULFILLED));
        stats.put("pendingRequests", bloodRequestRepository.countByStatus(RequestStatus.OPEN));
        stats.put("availableDonors", donorRepository.countByAvailableTrue());

        Map<String, Integer> inventoryByGroup = new HashMap<>();
        for (BloodGroup group : BloodGroup.values()) {
            int total = inventoryRepository.findAll().stream()
                    .filter(i -> i.getBloodGroup() == group)
                    .mapToInt(BloodInventory::getUnitsAvailable)
                    .sum();
            inventoryByGroup.put(group.name(), total);
        }
        stats.put("inventoryByBloodGroup", inventoryByGroup);
        return stats;
    }

    public PagedResponse<DonorResponse> getDonors(Pageable pageable) {
        Page<User> users = userRepository.findByRole(Role.DONOR, pageable);
        List<DonorResponse> content = users.getContent().stream()
                .map(u -> {
                    Donor donor = donorRepository.findByUserId(u.getId()).orElse(null);
                    if (donor == null) return null;
                    return userMapper.toDonorResponse(donor, u, null, Role.ADMIN);
                })
                .filter(r -> r != null)
                .toList();
        return PagedResponse.<DonorResponse>builder()
                .content(content)
                .page(users.getNumber())
                .size(users.getSize())
                .totalElements(users.getTotalElements())
                .totalPages(users.getTotalPages())
                .build();
    }

    public Page<BloodRequest> getRequests(Pageable pageable) {
        return bloodRequestRepository.findAll(pageable);
    }

    public Page<AuditLog> getAuditLogs(Pageable pageable) {
        return auditService.getLogs(pageable);
    }
}
