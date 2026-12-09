package com.cajkaisinovi.recipes.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import com.cajkaisinovi.recipes.dto.IngredientCategoryRequestDto;
import com.cajkaisinovi.recipes.service.ICategoryRequestNotificationService;

@Service
@Profile("!notifications")
public class DevCategoryRequestNotificationServiceImpl implements ICategoryRequestNotificationService {

	private static final Logger log = LoggerFactory.getLogger(DevCategoryRequestNotificationServiceImpl.class);

    @Override
    public void notifyAdministratorsOfNewRequest(IngredientCategoryRequestDto request) {
        log.info(
                "[DEV ONLY - NO DELIVERY] New category request: "
                        + "requestId={}, requesterId={}, audience=ROLE_ADMIN",
                request.getId(),
                request.getRequesterId()
        );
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
