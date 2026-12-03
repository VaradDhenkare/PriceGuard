package com.priceguard.controller;

import com.priceguard.dto.AlertResponse;
import com.priceguard.service.AlertService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
@Tag(name = "Alerts", description = "User alerts and notifications")
@SecurityRequirement(name = "Bearer Authentication")
public class AlertController {

    private final AlertService alertService;

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user alerts", description = "Returns all alerts for a user")
    public ResponseEntity<List<AlertResponse>> getUserAlerts(@PathVariable Long userId) {
        return ResponseEntity.ok(alertService.getUserAlerts(userId));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Mark alert as read", description = "Marks a specific alert as read")
    public ResponseEntity<AlertResponse> markAsRead(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.markAsRead(id));
    }
    
    @GetMapping("/user/{userId}/unread-count")
    @Operation(summary = "Get unread count", description = "Returns the number of unread alerts")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@PathVariable Long userId) {
        long count = alertService.getUnreadCount(userId);
        return ResponseEntity.ok(Map.of("unreadCount", count));
    }
}
