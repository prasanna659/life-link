package com.lifelink.repository;

import com.lifelink.entity.BloodInventory;
import com.lifelink.model.enums.BloodGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BloodInventoryRepository extends JpaRepository<BloodInventory, Long> {
    Optional<BloodInventory> findByHospitalNameAndCityAndBloodGroup(String hospitalName, String city, BloodGroup bloodGroup);
    List<BloodInventory> findByCityAndBloodGroup(String city, BloodGroup bloodGroup);
    List<BloodInventory> findByUnitsAvailableLessThanEqual(int units);
}
