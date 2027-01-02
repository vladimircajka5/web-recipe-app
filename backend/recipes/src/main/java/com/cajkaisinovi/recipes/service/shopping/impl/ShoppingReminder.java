package com.cajkaisinovi.recipes.service.shopping.impl;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.domain.shopping.ShoppingList;
import com.cajkaisinovi.recipes.repository.shopping.ShoppingListRepository;
import com.cajkaisinovi.recipes.service.notification.INotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

@Component
public class ShoppingReminder {

    private static final Logger logger = LoggerFactory.getLogger(ShoppingReminder.class);

    private final ShoppingListRepository shoppingListRepository;
    private final INotificationService notificationService;
    private final TransactionTemplate transactionTemplate;

    public ShoppingReminder(
            ShoppingListRepository shoppingListRepository,
            INotificationService notificationService,
            PlatformTransactionManager transactionManager) {
        this.shoppingListRepository = shoppingListRepository;
        this.notificationService = notificationService;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    @Scheduled(fixedDelayString = "${app.shopping.reminders.interval-ms:30000}")
    public void sendShoppingReminders() {
        Instant now = Instant.now();
        Instant earliest = now.minus(Duration.ofDays(2));

        for (Long listId : shoppingListRepository.findDueReminderIds(earliest, now)) {
            try {
                transactionTemplate.executeWithoutResult(
                        status -> shoppingListRepository.findByIdForReminder(listId).ifPresent(this::sendIfDue)
                );
            } catch (RuntimeException exception) {
                logger.warn("Could not send the shopping reminder for list {}", listId, exception);
            }
        }
    }

    private void sendIfDue(ShoppingList list) {
        Instant now = Instant.now();
        Instant plannedAt = list.getPlannedShoppingAt();
        String plannedZone = list.getPlannedShoppingZone();

        if (list.getArchivedAt() != null || plannedAt == null || plannedZone == null || plannedAt.isAfter(now)) {
            return;
        }

        ZoneId zone = ZoneId.of(plannedZone);
        if (!plannedAt.atZone(zone).toLocalDate().equals(now.atZone(zone).toLocalDate())) {
            return;
        }

        notificationService.createNotificationInCurrentTransaction(
                list.getOwner().getId(),
                NotificationType.SHOPPING_REMINDER,
                "Time to shop",
                "It’s time to shop for \"" + list.getName() + "\".",
                "/shopping-lists/" + list.getId(),
                "shopping-reminder:" + list.getId() + ":" + plannedAt
        );
    }
}
