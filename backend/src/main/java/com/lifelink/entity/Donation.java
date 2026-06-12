package com.lifelink.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "donations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "donor_id", nullable = false)
    private Long donorId;

    @Column(name = "request_id")
    private Long requestId;

    @Column(nullable = false)
    @Builder.Default
    private int units = 1;

    @Column(name = "donated_at", nullable = false)
    private LocalDateTime donatedAt;

    @PrePersist
    void onCreate() {
        donatedAt = LocalDateTime.now();
    }
}
