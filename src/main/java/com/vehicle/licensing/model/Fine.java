package com.vehicle.licensing.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fines")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class  Fine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount; // e.g., 150.00

    @Column(nullable = false, length = 255)
    private String reason; // e.g., "Speeding", "Expired License"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FineStatus status; // PENDING, PAID, DISPUTED

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    // NEW: when the fine was paid (null until then)
    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum FineStatus {
        PENDING,
        PAID,
        DISPUTED
    }
}
