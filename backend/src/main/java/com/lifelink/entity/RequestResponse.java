package com.lifelink.entity;

import com.lifelink.model.enums.ResponseStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "request_responses", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"request_id", "donor_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RequestResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Column(name = "donor_id", nullable = false)
    private Long donorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private ResponseStatus status = ResponseStatus.PENDING;

    @Column(name = "responded_at", nullable = false)
    private LocalDateTime respondedAt;

    @PrePersist
    void onCreate() {
        respondedAt = LocalDateTime.now();
    }
}
