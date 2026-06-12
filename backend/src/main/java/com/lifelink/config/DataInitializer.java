package com.lifelink.config;

import com.lifelink.entity.User;
import com.lifelink.model.enums.BloodGroup;
import com.lifelink.model.enums.Role;
import com.lifelink.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@lifelink.in")) {
            userRepository.save(User.builder()
                    .name("System Admin")
                    .email("admin@lifelink.in")
                    .password(passwordEncoder.encode("Admin@12345"))
                    .role(Role.ADMIN)
                    .phone("9876543210")
                    .city("Mumbai")
                    .bloodGroup(BloodGroup.O_POS)
                    .age("30")
                    .verified(true)
                    .build());
        }
    }
}
