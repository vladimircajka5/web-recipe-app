package com.cajkaisinovi.recipes.service.user.impl;

import com.cajkaisinovi.recipes.domain.media.MediaFile;
import com.cajkaisinovi.recipes.domain.user.Role;
import com.cajkaisinovi.recipes.domain.user.User;
import com.cajkaisinovi.recipes.dto.PageResponseDto;
import com.cajkaisinovi.recipes.dto.user.AdminUserDto;
import com.cajkaisinovi.recipes.dto.user.UpdateUserProfileDto;
import com.cajkaisinovi.recipes.dto.user.UserDto;
import com.cajkaisinovi.recipes.exception.GeocodingProviderException;
import com.cajkaisinovi.recipes.repository.recipe.RecipeRepository;
import com.cajkaisinovi.recipes.repository.user.RoleRepository;
import com.cajkaisinovi.recipes.repository.user.UserRepository;
import com.cajkaisinovi.recipes.service.geocoding.GeocodingResult;
import com.cajkaisinovi.recipes.service.geocoding.ILocationGeocodingService;
import com.cajkaisinovi.recipes.service.media.IMediaService;
import com.cajkaisinovi.recipes.service.user.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

// Manages user profiles and administrator roles
@Service
public class UserServiceImpl implements IUserService {

    // ===== Constants =====

    private static final String ADMIN_ROLE = "ROLE_ADMIN";
    private static final int PAGE_SIZE = 5;


    // ===== Dependencies =====

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ILocationGeocodingService locationGeocodingService;

    @Autowired
    private IMediaService mediaService;


    // ===== Configuration =====

    @Value("${app.backend-url}")
    private String backendUrl;


    // ===== User profiles =====

    @Override
    public UserDto findById(Long userId) {
        User user = this.userRepository.findById(userId).orElse(null);

        // NOT_FOUND
        if (user == null) {
            return null;
        }

        // OK
        return toUserDto(user);
    }

    @Override
    @Transactional
    public UserDto updateProfile(Long userId, Long currentUserId, UpdateUserProfileDto dto, MultipartFile profilePicture) {
        validateProfileOwner(userId, currentUserId);

        User user = this.userRepository.findById(userId).orElse(null);

        // NOT_FOUND
        if (user == null) {
            return null;
        }

        String newRegion = dto.getRegion().strip().replaceAll("\\s+", " ");
        boolean regionChanged = !normalizeRegion(user.getRegion()).equals(normalizeRegion(newRegion));
        if (regionChanged) {
            updateRegionCoordinates(user, newRegion);
        }

        applyProfilePicture(user, dto.isRemoveProfilePicture(), profilePicture);
        user.setRegion(newRegion);
        user.setBiography(dto.getBiography());

        User saved = this.userRepository.save(user);

        // OK
        return toUserDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MediaFile findProfilePicture(Long userId, String mediaId) {
        User user = userRepository.findById(userId).orElse(null);

        // NOT_FOUND if the media does not belong to this profile
        if (user == null || !buildProfilePictureUrl(userId, mediaId).equals(user.getProfilePictureUrl())) {
            throw new NoSuchElementException("Profile picture not found.");
        }

        return mediaService.findById(mediaId)
                .orElseThrow(() -> new NoSuchElementException("Profile picture not found."));
    }

    // BAD_REQUEST if a new picture and removal are requested together
    private void applyProfilePicture(User user, boolean removeProfilePicture, MultipartFile profilePicture) {
        if (removeProfilePicture && profilePicture != null) {
            throw new IllegalArgumentException("Choose either a new profile picture or removal.");
        }

        if (profilePicture != null) {
            String mediaId = mediaService.storeImage(profilePicture);
            user.setProfilePictureUrl(buildProfilePictureUrl(user.getId(), mediaId));
        } else if (removeProfilePicture) {
            user.setProfilePictureUrl(null);
        }
    }

    private String buildProfilePictureUrl(Long userId, String mediaId) {
        String base = backendUrl;

        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        return base + "/api/users/" + userId + "/media/" + mediaId;
    }

    // FORBIDDEN if the authenticated user does not own the profile
    private void validateProfileOwner(Long userId, Long currentUserId) {
        if (currentUserId == null || !currentUserId.equals(userId)) {
            throw new AccessDeniedException("You do not own this profile.");
        }
    }

    // helper methods for user region
    private void updateRegionCoordinates(User user, String region) {
        GeocodingResult result;

        try {
            result = this.locationGeocodingService.geocode(region);
        } catch (GeocodingProviderException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "The location provider is unavailable. The profile was not updated.",
                    exception
            );
        }

        switch (result.status()) {
            case RESOLVED -> {
                user.setRegionLatitude(result.latitude());
                user.setRegionLongitude(result.longitude());
            }
            case NOT_FOUND -> throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "The region could not be resolved. Check the name and try again."
            );
            case AMBIGUOUS -> throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "The region is ambiguous. Enter a more specific location."
            );
        }
    }

    private String normalizeRegion(String region) {
        if (region == null) {
            return "";
        }

        return region.strip()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }


    // ===== User administration =====

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<AdminUserDto> findAllForAdministration(String search, int page) {
        validatePage(page);

        Pageable pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("username").ascending());
        Page<User> users = this.userRepository.findByEnabledTrueAndUsernameContainingIgnoreCase(search.trim(), pageable);

        // OK
        return toAdminUserPageDto(users);
    }

    // BAD_REQUEST if the page number is invalid or the database offset would overflow
    private void validatePage(int page) {
        if (page < 0 || page > Integer.MAX_VALUE / PAGE_SIZE) {
            throw new IllegalArgumentException("Invalid page number.");
        }
    }

    @Override
    @Transactional
    public AdminUserDto updateAdminRole(Long userId, Long administratorId, boolean admin) {
        Role adminRole = lockAdminRole(administratorId);
        validateSelfDemotion(userId, administratorId, admin);

        User user = this.userRepository.findById(userId).orElse(null);

        // NOT_FOUND
        if (user == null) {
            return null;
        }

        validateRoleAssignment(user, admin);

        if (applyAdminRole(user, adminRole, admin)) {
            user = this.userRepository.save(user);
        }

        // OK
        return new AdminUserDto(user);
    }

    // INTERNAL_SERVER_ERROR if the role is missing; FORBIDDEN if the actor is no longer an administrator
    // Serializes administrator role changes and checks permissions after acquiring the lock
    private Role lockAdminRole(Long administratorId) {
        Role adminRole = this.roleRepository.findOneByName(ADMIN_ROLE).orElse(null);

        if (adminRole == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Administrator role is not configured.");
        }

        if (!this.userRepository.existsByIdAndEnabledTrueAndRoles_Name(administratorId, ADMIN_ROLE)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator privileges are required.");
        }

        return adminRole;
    }

    // CONFLICT if an administrator attempts to remove their own role
    private void validateSelfDemotion(Long userId, Long administratorId, boolean admin) {
        if (!admin && userId.equals(administratorId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You cannot remove your own administrator role.");
        }
    }

    // CONFLICT if an administrator role is assigned to an inactive account
    private void validateRoleAssignment(User user, boolean admin) {
        if (admin && !user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The account is not active.");
        }
    }

    // Returns whether the user's roles have changed
    private boolean applyAdminRole(User user, Role adminRole, boolean admin) {
        if (admin) {
            if (user.getRoleNames().contains(ADMIN_ROLE)) {
                return false;
            }

            user.getRoles().add(adminRole);
            return true;
        }

        boolean changed = false;

        // Iterates backwards to avoid skipping elements when removing roles
        for (int i = user.getRoles().size() - 1; i >= 0; i--) {
            Role role = user.getRoles().get(i);

            if (ADMIN_ROLE.equals(role.getName())) {
                user.getRoles().remove(i);
                changed = true;
            }
        }

        return changed;
    }


    // ===== DTO mapping =====

    private UserDto toUserDto(User user) {
        long recipeCount = this.recipeRepository.countByAuthorId(user.getId());

        return new UserDto(user, recipeCount);
    }

    private PageResponseDto<AdminUserDto> toAdminUserPageDto(Page<User> users) {
        List<AdminUserDto> content = new ArrayList<>();

        for (User user : users.getContent()) {
            content.add(new AdminUserDto(user));
        }

        Page<AdminUserDto> result = new PageImpl<>(content, users.getPageable(), users.getTotalElements());

        return new PageResponseDto<>(result);
    }
}
