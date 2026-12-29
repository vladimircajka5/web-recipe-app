package com.cajkaisinovi.recipes.event;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.cajkaisinovi.recipes.service.notification.ICategoryRequestNotificationService;

@Component
public class CategoryRequestNotificationListener {

	@Autowired
    private ICategoryRequestNotificationService notificationService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onRequestSubmitted(CategoryRequestSubmittedEvent event) {
        notificationService.notifyAdministratorsOfNewRequest(
                event.request()
        );
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDecisionRecorded(CategoryRequestDecisionEvent event) {
        notificationService.notifyRequesterOfDecision(
                event.request()
        );
    }
}
