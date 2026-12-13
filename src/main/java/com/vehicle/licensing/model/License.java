package com.vehicle.licensing.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "licenses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class License {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "license_number", nullable = false, unique = true, length = 50)
    private String licenseNumber;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LicenseStatus status; // e.g., ACTIVE, EXPIRED, SUSPENDED

    // One license per vehicle: renewing updates this same row
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false, unique = true)
    private Vehicle vehicle;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * NEW (computed, not stored): a license silently expires when its date passes, even though the
     * stored status still says ACTIVE. This is what the API shows, so it is always correct without
     * needing a scheduled job to flip the status.
     */
    @Transient
    public LicenseStatus getEffectiveStatus() {
        return status == LicenseStatus.ACTIVE && expiryDate.isBefore(LocalDate.now())
                ? LicenseStatus.EXPIRED
                : status;
    }

    public enum LicenseStatus {
        ACTIVE,
        EXPIRED,
        SUSPENDED,
        REVOKED
    }
}
