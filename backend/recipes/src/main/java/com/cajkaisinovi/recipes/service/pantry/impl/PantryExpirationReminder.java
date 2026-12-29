package com.cajkaisinovi.recipes.service.pantry.impl;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.domain.PantryItem;
import com.cajkaisinovi.recipes.repository.pantry.PantryItemRepository;
import com.cajkaisinovi.recipes.service.notification.INotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;

@Component
public class PantryExpirationReminder {
    @Autowired
    private PantryItemRepository pantryItemRepository;

    @Autowired
    private INotificationService notificationService;

    @Value("${app.pantry.reminders.zone:Europe/Belgrade}")
    private String reminderZone;

    @Scheduled(
            cron = "${app.pantry.reminders.cron:0 0 9 * * *}",
            zone = "${app.pantry.reminders.zone:Europe/Belgrade}"
    )
    public void sendExpirationReminders() {
        LocalDate expirationDate = LocalDate.now(ZoneId.of(reminderZone)).plusDays(7);

        for (PantryItem item : pantryItemRepository.findExpiringOn(expirationDate)) {
            notificationService.createNotification(
                    item.getOwner().getId(),
                    NotificationType.INGREDIENT_EXPIRING,
                    "Ingredient expiring soon",
                    item.getIngredient().getName() + " expires on " + expirationDate + ".",
                    "/pantry?itemId=" + item.getId(),
                    "pantry-expiring:" + item.getId() + ":" + expirationDate
            );
        }
    }
}
