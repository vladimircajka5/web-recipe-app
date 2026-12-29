package com.cajkaisinovi.recipes.service.notification.impl;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.service.notification.INotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.service.notification.ICategoryRequestNotificationService;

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
        String title;
        String message;

        String requestDescription = "Your request #"
                + request.getId()
                + " for category \""
                + request.getSuggestedCategoryName()
                + "\"";

        switch (request.getStatus()) {
            case APPROVED -> {
                title = "Category request accepted";

                message = requestDescription
                        + " was accepted. The category \""
                        + request.getCreatedCategoryName()
                        + "\" is now available.";
            }

            case REJECTED -> {
                title = "Category request rejected";

                message = requestDescription + " was rejected.";
            }

            case ALTERNATIVE_SUGGESTED -> {
                title = "Alternative category suggested";

                message = requestDescription
                        + " received an alternative suggestion: \""
                        + request.getAlternativeCategoryName()
                        + "\".";

                if (request.getAlternativeComment() != null
                        && !request.getAlternativeComment().isBlank()) {

                    message += " Open request details to read "
                            + "the administrator's comment.";
                }
            }

            default -> {
                log.warn(
                        "No decision notification created for category request {} "
                                + "with status {}.",
                        request.getId(),
                        request.getStatus()
                );
                return;
            }
        }

        String targetUrl = "/ingredient-category-requests/"
                + request.getId();

        String eventKey = "category-request:"
                + request.getId()
                + ":decision";

        try {
            notificationService.createNotification(
                    request.getRequesterId(),
                    NotificationType.CATEGORY_REQUEST_DECIDED,
                    title,
                    message,
                    targetUrl,
                    eventKey
            );

        } catch (RuntimeException exception) {
            log.error(
                    "Could not create decision notification for category request {} "
                            + "and requester {}. The decision remains saved.",
                    request.getId(),
                    request.getRequesterId(),
                    exception
            );
        }
    }
}
