package com.priceguard.dto;

import com.priceguard.entity.BillingCycle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRequest {

    @NotBlank(message = "Subscription name is required")
    private String name;

    @NotBlank(message = "Platform is required")
    private String platform;

    private String plan;

    @NotNull(message = "Billing cycle is required")
    private BillingCycle billingCycle;

    @NotNull(message = "Current amount is required")
    private BigDecimal currentAmount;

    private LocalDate startDate;

    private LocalDate nextBillingDate;

    private boolean autoPayEnabled;

    private String category;
}
