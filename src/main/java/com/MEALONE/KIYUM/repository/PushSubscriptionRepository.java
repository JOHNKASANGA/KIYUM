package com.MEALONE.KIYUM.repository;

import com.MEALONE.KIYUM.model.PushSubscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PushSubscriptionRepository extends JpaRepository<PushSubscription, Long> {
     Optional<PushSubscription> findByEndpoint(String endpoint);
}
