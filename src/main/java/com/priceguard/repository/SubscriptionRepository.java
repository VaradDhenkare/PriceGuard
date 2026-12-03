package com.priceguard.repository;

import com.priceguard.entity.Subscription;
import com.priceguard.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUserId(Long userId);

    List<Subscription> findByUserIdAndStatus(Long userId, SubscriptionStatus status);

    List<Subscription> findByUserIdAndCategory(Long userId, String category);
    
    // For the scheduler
    List<Subscription> findByStatus(SubscriptionStatus status);
}
