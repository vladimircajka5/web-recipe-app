package com.cajkaisinovi.recipes.service.impl;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.repository.UserRepository;
import com.cajkaisinovi.recipes.service.INotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.cajkaisinovi.recipes.dto.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.service.ICategoryRequestNotificationService;

import java.util.List;

@Service
public class CategoryRequestNotificationServiceImpl implements ICategoryRequestNotificationService {

	private static final Logger log = LoggerFactory.getLogger(CategoryRequestNotificationServiceImpl.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private INotificationService notificationService;

    @Override
    public void notifyAdministratorsOfNewRequest(IngredientCategoryRequestDto request) {
        List<Long> administratorIds;

        try {
            administratorIds = userRepository
                    .findEnabledUserIdsByRoleName("ROLE_ADMIN");

        } catch (DataAccessException exception) {
            log.error(
                    "Could not load administrators for category request {}. "
                            + "The request remains saved.",
                    request.getId(),
                    exception
            );
            return;
        }

        String title = "New ingredient category request";

        String message = request.getRequesterUsername()
                + " suggested the ingredient category \""
                + request.getSuggestedCategoryName()
                + "\".";

        String targetUrl = "/admin/category-requests?requestId="
                + request.getId();

        String eventKey = "category-request:"
                + request.getId()
                + ":submitted";

        for (Long administratorId : administratorIds) {
            try {
                notificationService.createNotification(
                        administratorId,
                        NotificationType.CATEGORY_REQUEST_SUBMITTED,
                        title,
                        message,
                        targetUrl,
                        eventKey
                );

            } catch (RuntimeException exception) {
                log.error(
                        "Could not create notification for category request {} "
                                + "and administrator {}.",
                        request.getId(),
                        administratorId,
                        exception
                );
            }
        }
    }
    

    @Override
    public void notifyRequesterOfDecision(IngredientCategoryRequestDto request) {
        log.info(
                "[DEV ONLY - NO DELIVERY] Category request decision: "
                        + "requestId={}, recipientId={}, status={}",
                request.getId(),
                request.getRequesterId(),
                request.getStatus()
        );
    }
}
