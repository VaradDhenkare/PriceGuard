package com.priceguard.controller;

import com.priceguard.dto.BillingHistoryResponse;
import com.priceguard.dto.SubscriptionRequest;
import com.priceguard.dto.SubscriptionResponse;
import com.priceguard.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions", description = "Subscription tracking and management endpoints")
@SecurityRequirement(name = "Bearer Authentication")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/user/{userId}")
    @Operation(summary = "Add a new subscription", description = "Adds a subscription to the user's tracking list")
    public ResponseEntity<SubscriptionResponse> addSubscription(
            @PathVariable Long userId,
            @Valid @RequestBody SubscriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subscriptionService.addSubscription(userId, request));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user's subscriptions", description = "Returns all subscriptions tracked by the user")
    public ResponseEntity<List<SubscriptionResponse>> getUserSubscriptions(@PathVariable Long userId) {
        return ResponseEntity.ok(subscriptionService.getUserSubscriptions(userId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get subscription details", description = "Returns details of a specific tracked subscription")
    public ResponseEntity<SubscriptionResponse> getSubscription(@PathVariable Long id) {
        return ResponseEntity.ok(subscriptionService.getSubscription(id));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "Update subscription", description = "Updates an existing subscription")
    public ResponseEntity<SubscriptionResponse> updateSubscription(
            @PathVariable Long id,
            @Valid @RequestBody SubscriptionRequest request) {
        return ResponseEntity.ok(subscriptionService.updateSubscription(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete subscription", description = "Removes a subscription from the tracking list")
    public ResponseEntity<Void> deleteSubscription(@PathVariable Long id) {
        subscriptionService.deleteSubscription(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/{id}/billing")
    @Operation(summary = "Get billing history", description = "Returns billing history for a subscription")
    public ResponseEntity<List<BillingHistoryResponse>> getBillingHistory(@PathVariable Long id) {
         return ResponseEntity.ok(subscriptionService.getBillingHistory(id));
    }
    
    @PostMapping("/{id}/billing")
    @Operation(summary = "Add billing record", description = "Manually add a billing record")
    public ResponseEntity<Void> addBillingRecord(
           @PathVariable Long id,
           @RequestBody Map<String, String> request) {
           
        BigDecimal amount = new BigDecimal(request.get("amount"));
        LocalDate date = LocalDate.parse(request.get("date"));
        
        subscriptionService.addBillingRecord(id, amount, date);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
