package com.cajkaisinovi.recipes.service.notification.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import com.cajkaisinovi.recipes.domain.NotificationType;
import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.service.notification.ICategoryRequestNotificationService;
import com.cajkaisinovi.recipes.service.notification.INotificationService;

@Service
public class CategoryRequestNotificationServiceImpl
        implements ICategoryRequestNotificationService {

    private static final Logger log =
            LoggerFactory.getLogger(CategoryRequestNotificationServiceImpl.class);

    private static final String ADMIN_ROLE = "ROLE_ADMIN";

    private static final String ADMIN_REQUEST_URL =
            "/admin/category-requests?requestId=";

    private static final String USER_REQUEST_URL =
            "/ingredient-category-requests/";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private INotificationService notificationService;


    // ===== Administrator notifications =====

    @Override
    public void notifyAdministratorsOfNewRequest(
            IngredientCategoryRequestDto request) {

        List<Long> administratorIds = findAdministratorIds(request.getId());

        String title = "New ingredient category request";

        String message = request.getRequesterUsername()
                + " suggested the ingredient category \""
                + request.getSuggestedCategoryName()
                + "\".";

        String targetUrl = ADMIN_REQUEST_URL + request.getId();
        String eventKey = buildEventKey(request.getId(), "submitted");

        for (Long administratorId : administratorIds) {
            createNotification(
                    administratorId,
                    NotificationType.CATEGORY_REQUEST_SUBMITTED,
                    title,
                    message,
                    targetUrl,
                    eventKey
            );
        }
    }


    // ===== Requester notifications =====

    @Override
    public void notifyRequesterOfDecision(
            IngredientCategoryRequestDto request) {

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
                message = buildAlternativeMessage(request, requestDescription);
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

        createNotification(
                request.getRequesterId(),
                NotificationType.CATEGORY_REQUEST_DECIDED,
                title,
                message,
                USER_REQUEST_URL + request.getId(),
                buildEventKey(request.getId(), "decision")
        );
    }


    // ===== Notification helpers =====

    private List<Long> findAdministratorIds(Long requestId) {
        try {
            return userRepository.findEnabledUserIdsByRoleName(ADMIN_ROLE);

        } catch (DataAccessException exception) {
            log.error(
                    "Could not load administrators for category request {}. "
                            + "The request remains saved.",
                    requestId,
                    exception
            );

            return List.of();
        }
    }

    private void createNotification(
            Long recipientId,
            NotificationType type,
            String title,
            String message,
            String targetUrl,
            String eventKey) {

        try {
            notificationService.createNotification(
                    recipientId,
                    type,
                    title,
                    message,
                    targetUrl,
                    eventKey
            );

        } catch (RuntimeException exception) {
            log.error(
                    "Could not create notification for event {} and recipient {}.",
                    eventKey,
                    recipientId,
                    exception
            );
        }
    }

    private String buildEventKey(Long requestId, String action) {
        return "category-request:" + requestId + ":" + action;
    }

    private String buildAlternativeMessage(
            IngredientCategoryRequestDto request,
            String requestDescription) {

        String message = requestDescription
                + " received an alternative suggestion: \""
                + request.getAlternativeCategoryName()
                + "\".";

        String comment = request.getAlternativeComment();

        if (comment != null && !comment.isBlank()) {
            message += " Open request details to read "
                    + "the administrator's comment.";
        }

        return message;
    }
}