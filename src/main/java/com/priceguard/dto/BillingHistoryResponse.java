package com.priceguard.dto;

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
public class BillingHistoryResponse {

    private Long id;
    private BigDecimal amount;
    private LocalDate billingDate;
    private LocalDateTime createdAt;
}
