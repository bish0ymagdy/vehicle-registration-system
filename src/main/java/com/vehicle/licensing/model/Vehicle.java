package com.vehicle.licensing.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "vehicles", uniqueConstraints = {
        @UniqueConstraint(columnNames = "vin"),
        @UniqueConstraint(columnNames = "plate_number")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 17)
    private String vin; // Vehicle Identification Number (typically 17 chars)

    // nullable. The plate can be assigned by the admin when the registration is approved.
    @Column(name = "plate_number", unique = true, length = 20)
    private String plateNumber;

    @Column(nullable = false, length = 50)
    private String make; // e.g., Toyota, Ford

    @Column(nullable = false, length = 50)
    private String model; // e.g., Corolla, Focus

    @Column(name = "manufacture_year", nullable = false)
    private int manufactureYear;

    @Column(nullable = false, length = 30)
    private String color;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private VehicleStatus status = VehicleStatus.PENDING;

    // Many vehicles can belong to one owner (User)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum VehicleStatus {
        PENDING,
        APPROVED,
        REJECTED
    }
}
