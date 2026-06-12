package com.lifelink.entity;

import com.lifelink.annotation.EncryptedField;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "donors")
@EntityListeners(com.lifelink.listener.EncryptionEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "last_donation")
    private LocalDate lastDonation;

    @Column(name = "total_donations")
    @Builder.Default
    private int totalDonations = 0;

    @Column(name = "is_available")
    @Builder.Default
    private boolean available = true;

    @EncryptedField
    @Column(name = "medical_notes", length = 2048)
    private String medicalNotes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
