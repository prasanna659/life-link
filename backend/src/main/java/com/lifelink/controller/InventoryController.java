package com.lifelink.controller;

import com.lifelink.dto.request.InventoryUpdateRequest;
import com.lifelink.entity.BloodInventory;
import com.lifelink.model.enums.BloodGroup;
import com.lifelink.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<BloodInventory>> list(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) BloodGroup bloodGroup) {
        return ResponseEntity.ok(inventoryService.search(city, bloodGroup));
    }

    @PutMapping("/update")
    public ResponseEntity<BloodInventory> update(@Valid @RequestBody InventoryUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.updateInventory(request));
    }
}
