package com.priceguard.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a recurring subscription tracked by the user.
 *
 * Examples: Netflix Premium, Spotify Family, Cult.fit Monthly, Adobe Creative Cloud.
 *
 * The system monitors billing history for price changes and generates
 * alerts when a price increase is detected.
 */
@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Subscription name is required")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Platform is required")
    @Column(nullable = false)
    private String platform;  // e.g., "Netflix", "Spotify", "Adobe"

    private String plan;  // e.g., "Premium", "Basic", "Family"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BillingCycle billingCycle = BillingCycle.MONTHLY;

    @NotNull(message = "Current amount is required")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal currentAmount;

    @Column(precision = 10, scale = 2)
    private BigDecimal previousAmount;

    private LocalDate startDate;

    private LocalDate nextBillingDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;

    @Builder.Default
    private boolean autoPayEnabled = true;

    private String category;  // e.g., "OTT", "Fitness", "Cloud", "Music"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "subscription", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BillingHistory> billingHistory = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
