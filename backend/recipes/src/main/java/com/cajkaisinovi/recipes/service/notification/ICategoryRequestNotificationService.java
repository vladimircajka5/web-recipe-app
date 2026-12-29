package com.cajkaisinovi.recipes.service.notification;

import com.cajkaisinovi.recipes.dto.classification.IngredientCategoryRequestDto;

public interface ICategoryRequestNotificationService {

    
    //Notifies users with ROLE_ADMIN about a newly submitted request.
    void notifyAdministratorsOfNewRequest(IngredientCategoryRequestDto request);

    //Notifies the user identified by request.getRequesterId().
    //The request status identifies the administrator's decision.
    void notifyRequesterOfDecision(IngredientCategoryRequestDto request);
}
