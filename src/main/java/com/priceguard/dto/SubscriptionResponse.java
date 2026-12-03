package com.priceguard.dto;

import com.priceguard.entity.BillingCycle;
import com.priceguard.entity.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {

    private Long id;
    private String name;
    private String platform;
    private String plan;
    private BillingCycle billingCycle;
    private BigDecimal currentAmount;
    private BigDecimal previousAmount;
    private LocalDate startDate;
    private LocalDate nextBillingDate;
    private SubscriptionStatus status;
    private boolean autoPayEnabled;
    private String category;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
