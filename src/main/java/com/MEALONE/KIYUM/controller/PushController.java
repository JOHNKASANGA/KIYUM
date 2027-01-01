package com.MEALONE.KIYUM.controller;

import com.MEALONE.KIYUM.model.PushSubscription;
import com.MEALONE.KIYUM.repository.PushSubscriptionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@RestController
public class PushController {
    private final PushSubscriptionRepository pushSubscriptionRepository;
    private final String publicKey;

    public PushController(PushSubscriptionRepository pushSubscriptionRepository, @Value("${VAPID_PUBLIC_KEY}")String publicKey) {
        this.pushSubscriptionRepository = pushSubscriptionRepository;

        this.publicKey = publicKey;
    }

    @Transactional(readOnly = true)
    @GetMapping("/push/key")
    public String getPushKey() {
        return publicKey;
    }
    @PostMapping("/push/subscribe")
    public  void subscribe(@RequestBody PushSubscription incoming){
        PushSubscription pushSubscription= pushSubscriptionRepository.findByEndpoint(incoming.getEndpoint()).orElseGet(PushSubscription::new);

        pushSubscription.setEndpoint(incoming.getEndpoint());
        pushSubscription.setP256dh(incoming.getP256dh());
        pushSubscription.setAuth(incoming.getAuth());
        if (pushSubscription.getCreatedAt() == null) {
            pushSubscription.setCreatedAt(LocalDateTime.now());
        }
        pushSubscriptionRepository.save(pushSubscription);


    }
}
