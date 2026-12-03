package com.priceguard.service;

import com.priceguard.dto.BillingHistoryResponse;
import com.priceguard.dto.SubscriptionRequest;
import com.priceguard.dto.SubscriptionResponse;
import com.priceguard.entity.BillingHistory;
import com.priceguard.entity.Subscription;
import com.priceguard.entity.User;
import com.priceguard.exception.ResourceNotFoundException;
import com.priceguard.repository.BillingHistoryRepository;
import com.priceguard.repository.SubscriptionRepository;
import com.priceguard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final BillingHistoryRepository billingHistoryRepository;
    private final UserRepository userRepository;

    public SubscriptionResponse addSubscription(Long userId, SubscriptionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Subscription subscription = Subscription.builder()
                .name(request.getName())
                .platform(request.getPlatform())
                .plan(request.getPlan())
                .billingCycle(request.getBillingCycle())
                .currentAmount(request.getCurrentAmount())
                .previousAmount(request.getCurrentAmount())
                .startDate(request.getStartDate() != null ? request.getStartDate() : LocalDate.now())
                .nextBillingDate(request.getNextBillingDate())
                .autoPayEnabled(request.isAutoPayEnabled())
                .category(request.getCategory())
                .user(user)
                .build();

        Subscription saved = subscriptionRepository.save(subscription);
        
        // Also save initial billing history record if we want to track it immediately or wait for scheduler
        // Let's rely on manual or scheduled updates for future billing records, but we add an initial one here.
        if (saved.getCurrentAmount() != null && saved.getCurrentAmount().compareTo(BigDecimal.ZERO) > 0) {
            BillingHistory initBilling = BillingHistory.builder()
                    .amount(saved.getCurrentAmount())
                    .billingDate(saved.getStartDate())
                    .subscription(saved)
                    .build();
            billingHistoryRepository.save(initBilling);
        }

        log.info("Subscription added: {} for user: {}", saved.getName(), userId);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getUserSubscriptions(Long userId) {
        return subscriptionRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SubscriptionResponse getSubscription(Long id) {
        Subscription sub = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
        return mapToResponse(sub);
    }

    public SubscriptionResponse updateSubscription(Long id, SubscriptionRequest request) {
        Subscription sub = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
        
        // Only update basic fields, amount update handled via billing records or manually here
        sub.setName(request.getName());
        sub.setPlatform(request.getPlatform());
        sub.setPlan(request.getPlan());
        sub.setBillingCycle(request.getBillingCycle());
        
        if (request.getCurrentAmount().compareTo(sub.getCurrentAmount()) != 0) {
            sub.setPreviousAmount(sub.getCurrentAmount());
            sub.setCurrentAmount(request.getCurrentAmount());
        }
        
        if (request.getStartDate() != null) sub.setStartDate(request.getStartDate());
        if (request.getNextBillingDate() != null) sub.setNextBillingDate(request.getNextBillingDate());
        
        sub.setAutoPayEnabled(request.isAutoPayEnabled());
        sub.setCategory(request.getCategory());
        
        Subscription updated = subscriptionRepository.save(sub);
        return mapToResponse(updated);
    }

    public void deleteSubscription(Long id) {
        if (!subscriptionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Subscription", "id", id);
        }
        subscriptionRepository.deleteById(id);
        log.info("Subscription deleted: {}", id);
    }

    @Transactional(readOnly = true)
    public List<BillingHistoryResponse> getBillingHistory(Long subscriptionId) {
        return billingHistoryRepository.findBySubscriptionIdOrderByBillingDateDesc(subscriptionId)
                .stream()
                .map(history -> BillingHistoryResponse.builder()
                        .id(history.getId())
                        .amount(history.getAmount())
                        .billingDate(history.getBillingDate())
                        .createdAt(history.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }
    
    public void addBillingRecord(Long subscriptionId, BigDecimal amount, LocalDate date) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
                 .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", subscriptionId));
                 
        BillingHistory history = BillingHistory.builder()
                .amount(amount)
                .billingDate(date)
                .subscription(sub)
                .build();
                
        billingHistoryRepository.save(history);
        
        // Update current amount if different
        if (amount.compareTo(sub.getCurrentAmount()) != 0) {
             sub.setPreviousAmount(sub.getCurrentAmount());
             sub.setCurrentAmount(amount);
             subscriptionRepository.save(sub);
        }
    }

    public SubscriptionResponse mapToResponse(Subscription subscription) {
        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .name(subscription.getName())
                .platform(subscription.getPlatform())
                .plan(subscription.getPlan())
                .billingCycle(subscription.getBillingCycle())
                .currentAmount(subscription.getCurrentAmount())
                .previousAmount(subscription.getPreviousAmount())
                .startDate(subscription.getStartDate())
                .nextBillingDate(subscription.getNextBillingDate())
                .status(subscription.getStatus())
                .autoPayEnabled(subscription.isAutoPayEnabled())
                .category(subscription.getCategory())
                .createdAt(subscription.getCreatedAt())
                .updatedAt(subscription.getUpdatedAt())
                .build();
    }
}
