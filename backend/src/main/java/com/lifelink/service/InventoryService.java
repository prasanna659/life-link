package com.lifelink.service;

import com.lifelink.dto.request.InventoryUpdateRequest;
import com.lifelink.entity.BloodInventory;
import com.lifelink.entity.InventoryHistory;
import com.lifelink.entity.User;
import com.lifelink.model.enums.AuditAction;
import com.lifelink.model.enums.BloodGroup;
import com.lifelink.model.enums.Role;
import com.lifelink.repository.BloodInventoryRepository;
import com.lifelink.repository.InventoryHistoryRepository;
import com.lifelink.repository.UserRepository;
import com.lifelink.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final BloodInventoryRepository inventoryRepository;
    private final InventoryHistoryRepository historyRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public List<BloodInventory> getAll() {
        return inventoryRepository.findAll();
    }

    public List<BloodInventory> search(String city, BloodGroup bloodGroup) {
        if (city != null && bloodGroup != null) {
            return inventoryRepository.findByCityAndBloodGroup(city, bloodGroup);
        }
        return inventoryRepository.findAll();
    }

    @Transactional
    public BloodInventory updateInventory(InventoryUpdateRequest request) {
        BloodInventory inventory = inventoryRepository
                .findByHospitalNameAndCityAndBloodGroup(request.getHospitalName(), request.getCity(), request.getBloodGroup())
                .orElse(BloodInventory.builder()
                        .hospitalName(request.getHospitalName())
                        .city(request.getCity())
                        .bloodGroup(request.getBloodGroup())
                        .unitsAvailable(0)
                        .build());

        int previous = inventory.getUnitsAvailable();
        inventory.setUnitsAvailable(request.getUnitsAvailable());
        inventory = inventoryRepository.save(inventory);

        historyRepository.save(InventoryHistory.builder()
                .inventoryId(inventory.getId())
                .previousUnits(previous)
                .newUnits(inventory.getUnitsAvailable())
                .changedBy(SecurityUtils.getCurrentUserId())
                .changeReason(request.getChangeReason() != null ? request.getChangeReason() : "Manual update")
                .build());

        auditService.log(AuditAction.INVENTORY_UPDATE, SecurityUtils.getCurrentUserId(), inventory.getId(), "blood_inventory");

        if (inventory.getUnitsAvailable() == 0) {
            notifyAdminsLowStock(inventory);
        }

        return inventory;
    }

    private void notifyAdminsLowStock(BloodInventory inventory) {
        userRepository.findByRole(Role.ADMIN, org.springframework.data.domain.Pageable.unpaged())
                .getContent()
                .forEach(admin -> notificationService.createNotification(admin.getId(),
                        "Low stock alert: " + inventory.getBloodGroup() + " at " + inventory.getHospitalName()));
    }
}
