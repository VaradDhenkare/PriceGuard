package com.priceguard.recommendation;

import com.priceguard.entity.Subscription;
import com.priceguard.entity.BillingCycle;
import com.priceguard.entity.SubscriptionStatus;
import com.priceguard.repository.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class RecommendationService {

    private final SubscriptionRepository subscriptionRepository;

    public List<String> generateRecommendations(Long userId) {
        List<String> recommendations = new ArrayList<>();
        List<Subscription> subscriptions = subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE);

        for (Subscription sub : subscriptions) {
            
            // Recommends annual plan if paying monthly
            if (sub.getBillingCycle() == BillingCycle.MONTHLY && sub.getCurrentAmount() != null) {
                // Heuristic: Annual plan is usually ~10x monthly cost (2 months free)
                BigDecimal estimatedAnnualCost = sub.getCurrentAmount().multiply(new BigDecimal("10"));
                BigDecimal currentAnnualCost = sub.getCurrentAmount().multiply(new BigDecimal("12"));
                BigDecimal savings = currentAnnualCost.subtract(estimatedAnnualCost);
                
                recommendations.add("Consider switching to an annual plan for " + sub.getName() + ". You could save approximately ₹" + savings.toPlainString() + " per year.");
            }
            
            // Warns about price increase
            if (sub.getPreviousAmount() != null && sub.getCurrentAmount() != null) {
                if (sub.getCurrentAmount().compareTo(sub.getPreviousAmount()) > 0) {
                     BigDecimal increase = sub.getCurrentAmount().subtract(sub.getPreviousAmount());
                     recommendations.add("The price of " + sub.getName() + " has increased by ₹" + increase.toPlainString() + ". Check if a cheaper tier is available.");
                }
            }
        }
        
        // Checks for unused subscription (heuristic: let's pretend we have a way to know it's unused. 
        // For the sake of the project, we'll flag any subscription older than 6 months without being touched).
        for (Subscription sub : subscriptions) {
             if (sub.getStartDate() != null && ChronoUnit.MONTHS.between(sub.getStartDate(), LocalDate.now()) > 6) {
                  recommendations.add("You've been subscribed to " + sub.getName() + " for over 6 months! Ensure you are still getting value out of it, or consider putting it on pause.");
             }
        }

        return recommendations;
    }
}
