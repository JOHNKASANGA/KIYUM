package com.MEALONE.KIYUM.service;

import com.MEALONE.KIYUM.model.PushSubscription;
import com.MEALONE.KIYUM.repository.PushSubscriptionRepository;
import nl.martijndwars.webpush.Encoding;
import nl.martijndwars.webpush.Notification;
import nl.martijndwars.webpush.PushService;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Security;
import java.util.Map;

/** Sends a notification to every device that has reminders turned on. */
@Service
public class PushSender {
    private static final Logger log = LoggerFactory.getLogger(PushSender.class);

    private final PushSubscriptionRepository repository;
    private final PushService pushService;
    private final ObjectMapper json = new ObjectMapper();

    public PushSender(PushSubscriptionRepository repository,
                      @Value("${VAPID_PUBLIC_KEY}") String publicKey,
                      @Value("${VAPID_PRIVATE_KEY}") String privateKey,
                      @Value("${VAPID_SUBJECT}") String subject) throws GeneralSecurityException {
        // the push library uses Bouncy Castle for its encryption
        Security.addProvider(new BouncyCastleProvider());
        this.repository = repository;
        this.pushService = new PushService(publicKey, privateKey, subject);
    }

    /** title and body are shown on the phone; url is the page a tap opens. */
    public void sendToAll(String title, String body, String url) {
        // sw.js reads these three names, so they must match
        byte[] message = json.writeValueAsString(Map.of("title", title, "body", body, "url", url))
                .getBytes(StandardCharsets.UTF_8);

        for (PushSubscription s : repository.findAll()) {
            try {
                Notification notification = new Notification(s.getEndpoint(), s.getP256dh(), s.getAuth(), message);
                int status = pushService.send(notification, Encoding.AES128GCM).getStatusLine().getStatusCode();

                if (status == 404 || status == 410) {
                    // the app was deleted or notifications were turned off
                    repository.delete(s);
                    log.info("Removed an expired push subscription");
                } else if (status >= 300) {
                    log.warn("Push was refused with status {}", status);
                }
            } catch (Exception e) {
                // one failing device must not stop the others
                log.warn("Push failed", e);
            }
        }
    }
}