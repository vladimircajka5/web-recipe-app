package com.cajkaisinovi.recipes.service.auth;

import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.auth.UserTokenStateDto;

// Manages refresh sessions used to keep users logged in
public interface IRefreshSessionService {

    UserTokenStateDto createSession(User user);

    UserTokenStateDto refresh(String refreshToken);

    void logout(String refreshToken);
}