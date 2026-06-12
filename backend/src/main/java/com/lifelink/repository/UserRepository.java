package com.lifelink.repository;

import com.lifelink.entity.User;
import com.lifelink.model.enums.BloodGroup;
import com.lifelink.model.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByVerificationToken(String token);
    boolean existsByEmail(String email);
    Page<User> findByRole(Role role, Pageable pageable);
    List<User> findByBloodGroupAndCityAndRole(BloodGroup bloodGroup, String city, Role role);
    long countByRole(Role role);
}
