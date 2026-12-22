package com.cajkaisinovi.recipes.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationDeliveryListener {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationDeliveryListener.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotificationCreated(NotificationCreatedEvent event) {
        try {
            messagingTemplate.convertAndSendToUser(
                    event.recipientUsername(),
                    "/queue/notifications",
                    event.notification()
            );

        } catch (MessagingException exception) {
            log.warn(
                    "Real-time delivery failed for notification {}. "
                            + "The notification remains stored.",
                    event.notification().getId(),
                    exception
            );
        }
    }
}
