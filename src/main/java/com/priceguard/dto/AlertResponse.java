package com.priceguard.dto;

import com.priceguard.entity.AlertType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertResponse {

    private Long id;
    private String message;
    private AlertType alertType;
    private boolean isRead;
    private String subscriptionName;
    private LocalDateTime createdAt;
}
