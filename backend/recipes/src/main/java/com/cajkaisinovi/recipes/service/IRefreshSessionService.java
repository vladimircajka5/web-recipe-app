package com.cajkaisinovi.recipes.service;

import com.cajkaisinovi.recipes.domain.User;
import com.cajkaisinovi.recipes.dto.UserTokenStateDto;

public interface IRefreshSessionService {

    UserTokenStateDto createSession(User user);

    UserTokenStateDto refresh(String refreshToken);

    void logout(String refreshToken);
}