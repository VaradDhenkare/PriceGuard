package com.priceguard.scheduler;

import com.priceguard.entity.AlertType;
import com.priceguard.entity.BillingHistory;
import com.priceguard.entity.Subscription;
import com.priceguard.entity.SubscriptionStatus;
import com.priceguard.repository.BillingHistoryRepository;
import com.priceguard.repository.SubscriptionRepository;
import com.priceguard.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class BillingCheckScheduler {

    private final SubscriptionRepository subscriptionRepository;
    private final BillingHistoryRepository billingHistoryRepository;
    private final AlertService alertService;

    // Checks every day at midnight (for demo, you can change the cron expression)
    // Here we use fixedRate = 24 hours to simulate daily check
    @Scheduled(fixedRate = 86400000) 
    @Transactional
    public void processBillingCycles() {
        log.info("═══ Starting scheduled billing cycle check ═══");
        LocalDate today = LocalDate.now();

        List<Subscription> activeSubscriptions = subscriptionRepository.findByStatus(SubscriptionStatus.ACTIVE);

        for (Subscription sub : activeSubscriptions) {
            try {
                if (sub.getNextBillingDate() != null && !sub.getNextBillingDate().isAfter(today)) {
                    log.info("Processing billing for: {}", sub.getName());
                    
                    // Here we check if the current amount is higher than previous amount
                    if (sub.getPreviousAmount() != null && sub.getCurrentAmount().compareTo(sub.getPreviousAmount()) > 0) {
                        BigDecimal increase = sub.getCurrentAmount().subtract(sub.getPreviousAmount());
                        String msg = String.format("%s price increased from ₹%.2f to ₹%.2f (by ₹%.2f)",
                                sub.getName(), sub.getPreviousAmount(), sub.getCurrentAmount(), increase);
                        
                        alertService.createAlert(sub, msg, AlertType.PRICE_INCREASE);
                    }
                    
                    alertService.createAlert(sub, sub.getName() + " has been renewed.", AlertType.RENEWAL_REMINDER);
                    
                    // Simulate payment by adding billing history record
                    BillingHistory history = BillingHistory.builder()
                            .amount(sub.getCurrentAmount())
                            .billingDate(sub.getNextBillingDate())
                            .subscription(sub)
                            .build();
                    billingHistoryRepository.save(history);
                    
                    // Update the next billing date
                    LocalDate nextDate = calculateNextBillingDate(sub.getNextBillingDate(), sub);
                    sub.setNextBillingDate(nextDate);
                    
                    // The previous amount will now be the current amount for the next run
                    sub.setPreviousAmount(sub.getCurrentAmount());
                    subscriptionRepository.save(sub);
                }
            } catch (Exception e) {
                 log.error("Failed to process billing for subscription {}", sub.getId(), e);
            }
        }
        log.info("═══ Billing cycle check completed ═══");
    }
    
    private LocalDate calculateNextBillingDate(LocalDate currentDate, Subscription sub) {
        switch(sub.getBillingCycle()) {
            case MONTHLY: return currentDate.plusMonths(1);
            case QUARTERLY: return currentDate.plusMonths(3);
            case YEARLY: return currentDate.plusYears(1);
            default: return currentDate.plusMonths(1);
        }
    }
}
