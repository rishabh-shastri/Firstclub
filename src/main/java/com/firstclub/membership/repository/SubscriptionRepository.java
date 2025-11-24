package com.firstclub.membership.repository;

import com.firstclub.membership.entity.Subscription;
import com.firstclub.membership.entity.Tier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, String> {


    Optional<Subscription> findByUserId(String userId);

    Optional<Subscription> findByUserIdAndStatus(String userId, String name);

}
