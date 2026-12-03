package com.priceguard.repository;

import com.priceguard.entity.BillingHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillingHistoryRepository extends JpaRepository<BillingHistory, Long> {

    List<BillingHistory> findBySubscriptionIdOrderByBillingDateDesc(Long subscriptionId);

    Optional<BillingHistory> findTopBySubscriptionIdOrderByBillingDateDesc(Long subscriptionId);
}
