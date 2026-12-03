package com.priceguard.service;

import com.priceguard.dto.AlertResponse;
import com.priceguard.entity.Alert;
import com.priceguard.entity.AlertType;
import com.priceguard.entity.Subscription;
import com.priceguard.entity.User;
import com.priceguard.exception.ResourceNotFoundException;
import com.priceguard.repository.AlertRepository;
import com.priceguard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AlertService {

    private final AlertRepository alertRepository;
    private final UserRepository userRepository;

    public void createAlert(Subscription subscription, String message, AlertType type) {
        Alert alert = Alert.builder()
                .message(message)
                .alertType(type)
                .subscription(subscription)
                .user(subscription.getUser())
                .build();
        alertRepository.save(alert);
        log.info("Created {} alert for user {}", type, subscription.getUser().getId());
    }

    @Transactional(readOnly = true)
    public List<AlertResponse> getUserAlerts(Long userId) {
        return alertRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public AlertResponse markAsRead(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert", "id", alertId));
        alert.setRead(true);
        Alert saved = alertRepository.save(alert);
        return mapToResponse(saved);
    }
    
    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return alertRepository.countByUserIdAndIsReadFalse(userId);
    }

    private AlertResponse mapToResponse(Alert alert) {
        return AlertResponse.builder()
                .id(alert.getId())
                .message(alert.getMessage())
                .alertType(alert.getAlertType())
                .isRead(alert.isRead())
                .subscriptionName(alert.getSubscription().getName())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}
