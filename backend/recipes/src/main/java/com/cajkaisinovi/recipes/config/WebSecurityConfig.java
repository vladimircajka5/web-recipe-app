package com.cajkaisinovi.recipes.config;

import com.cajkaisinovi.recipes.security.auth.RestAuthenticationEntryPoint;
import com.cajkaisinovi.recipes.security.auth.TokenAuthenticationFilter;
import com.cajkaisinovi.recipes.security.jwt.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Configures authentication, endpoint access and CORS
// Adapted from the Spring Security exercise with injected authentication dependencies
// and access rules for application-specific endpoints
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    // ===== Dependencies =====

    @Autowired
    private RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Autowired
    private TokenUtils tokenUtils;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;


    // ===== Configuration =====

    @Value("${app.frontend-url}")
    private String frontendUrl;


    // ===== Authentication configuration =====

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);

        authProvider.setPasswordEncoder(passwordEncoder);

        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }


    // ===== Security filter chain =====

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults());
        http.csrf(csrf -> csrf.disable());
        http.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.exceptionHandling(exceptionHandling -> exceptionHandling.authenticationEntryPoint(restAuthenticationEntryPoint));

        configureAuthorization(http);

        http.addFilterBefore(
                new TokenAuthenticationFilter(tokenUtils, userDetailsService),
                UsernamePasswordAuthenticationFilter.class);

        http.authenticationProvider(authenticationProvider());

        return http.build();
    }


    private void configureAuthorization(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(request -> {

            // Public authentication endpoints
            request.requestMatchers(HttpMethod.POST,
                    "/api/auth/login",
                    "/api/auth/signup",
                    "/api/auth/refresh",
                    "/api/auth/logout",
                    "/api/auth/activate",
                    "/api/auth/forgot-password",
                    "/api/auth/reset-password"
            ).permitAll();

            request.requestMatchers(HttpMethod.GET, "/api/auth/check-identifier").permitAll();

            request.requestMatchers("/error").permitAll();

            // Public recipe and profile endpoints
            request.requestMatchers(HttpMethod.GET,
                    "/api/recipes",
                    "/api/recipes/*",
                    "/api/recipes/*/media/*",
                    "/api/recipes/*/modifications",
                    "/api/users/*",
                    "/api/users/*/media/*",
                    "/api/users/*/recipes",
                    "/api/recipes/*/comments"
            ).permitAll();

            // Administrator-only endpoints
            request.requestMatchers("/api/admin/**").hasRole("ADMIN");

            // Public classification and ingredient data
            request.requestMatchers(HttpMethod.GET,
                    "/api/meal-types",
                    "/api/dish-types",
                    "/api/dietary-types",
                    "/api/ingredient-categories",
                    "/api/allergens",
                    "/api/ingredients",
                    "/api/ingredients/*/allergens"
            ).permitAll();

            // Classification and allergen management
            request.requestMatchers(
                    "/api/meal-types",
                    "/api/meal-types/*",
                    "/api/dish-types",
                    "/api/dish-types/*",
                    "/api/dietary-types",
                    "/api/dietary-types/*",
                    "/api/ingredient-categories",
                    "/api/ingredient-categories/*",
                    "/api/allergens",
                    "/api/allergens/*",
                    "/api/ingredients/*/allergens"
            ).hasRole("ADMIN");

            // WebSocket handshake
            request.requestMatchers(HttpMethod.GET, "/ws/notifications").permitAll();

            // All other endpoints require authentication
            request.anyRequest().authenticated();
        });
    }


    // ===== CORS configuration =====

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(frontendUrl));
        configuration.setAllowedMethods(List.of("POST", "PUT", "GET", "OPTIONS", "DELETE", "PATCH"));
        configuration.setAllowedHeaders(List.of("*"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
