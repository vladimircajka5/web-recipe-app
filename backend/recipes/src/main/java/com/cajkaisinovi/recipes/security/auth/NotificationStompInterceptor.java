package com.cajkaisinovi.recipes.security.auth;

import com.cajkaisinovi.recipes.security.jwt.TokenUtils;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class NotificationStompInterceptor implements ChannelInterceptor {

    @Autowired
    private TokenUtils tokenUtils;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {

        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor == null) {
            throw new AccessDeniedException("Unsupported notification message.");
        }

        StompCommand command = accessor.getCommand();

        if (command == null) {
            return message;
        }

        if (command == StompCommand.CONNECT) {
            TokenBasedAuthentication authentication = authenticate(accessor.getFirstNativeHeader("Authorization"));

            accessor.setUser(authentication);
            accessor.removeNativeHeader("Authorization");

            return message;
        }

        // Allow connection cleanup even if authentication has expired
        if (command == StompCommand.DISCONNECT) {
            return message;
        }

        if (!(accessor.getUser() instanceof TokenBasedAuthentication authentication)) {

            throw new AccessDeniedException("Authentication is required for notifications.");
        }

        validateAuthentication(authentication);

        if (command == StompCommand.SUBSCRIBE) {
            if (!"/user/queue/notifications".equals(accessor.getDestination())) {

                throw new AccessDeniedException("Only your own notifications are accessible.");
            }

            return message;
        }

        if (command == StompCommand.UNSUBSCRIBE) {
            return message;
        }

        throw new AccessDeniedException("This notification operation is not allowed.");
    }

    private TokenBasedAuthentication authenticate(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {

            throw new BadCredentialsException("A valid notification token is required.");
        }

        String token = authorization.substring(7).strip();

        try {
            String username = tokenUtils.getUsernameFromToken(token);

            if (username == null || username.isBlank()) {
                throw new BadCredentialsException("Invalid notification token.");
            }

            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (!Boolean.TRUE.equals(tokenUtils.validateToken(token, userDetails))) {

                throw new BadCredentialsException("Invalid notification token.");
            }

            TokenBasedAuthentication authentication = new TokenBasedAuthentication(userDetails);

            authentication.setToken(token);

            return authentication;

        } catch (JwtException | UsernameNotFoundException | IllegalArgumentException exception) {

            throw new BadCredentialsException("Invalid or expired notification token.");
        }
    }

    private void validateAuthentication(TokenBasedAuthentication authentication) {

        try {
            if (!Boolean.TRUE.equals(tokenUtils.validateToken(
                    authentication.getToken(),
                    authentication.getPrincipal()))) {

                throw new BadCredentialsException("Invalid notification token.");
            }

        } catch (JwtException | IllegalArgumentException exception) {
            throw new BadCredentialsException("Invalid or expired notification token.");
        }
    }
}