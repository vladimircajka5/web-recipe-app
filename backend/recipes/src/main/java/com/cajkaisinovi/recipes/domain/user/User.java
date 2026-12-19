package com.cajkaisinovi.recipes.domain.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

// Represents a registered user, their profile and account security data
@Entity
@Table(name = "app_users")
public class User implements UserDetails {

    // ===== Constants =====

    private static final long serialVersionUID = 1L;


    // ===== Attributes =====

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean enabled = false;

    @Column(name = "last_password_reset_date")
    private Timestamp lastPasswordResetDate;

    @JsonIgnore
    @Column(unique = true, length = 64)
    private String activationTokenHash;

    @JsonIgnore
    private Timestamp activationExpiresAt;

    @JsonIgnore
    @Column(unique = true, length = 64)
    private String passwordResetTokenHash;

    @JsonIgnore
    private Timestamp passwordResetExpiresAt;

    private String profilePictureUrl;

    private String region;

    @Column(precision = 9, scale = 6)
    private BigDecimal regionLatitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal regionLongitude;

    @Column(length = 2000)
    private String biography;


    // ===== Relationships =====

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_role",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id"))
    private List<Role> roles = new ArrayList<>();


    // ===== Constructors =====

    public User() {
    }


    // ===== Spring Security methods =====

    @JsonIgnore
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.roles;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @JsonIgnore
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }


    // ===== Role representation =====

    @JsonIgnore
    public List<String> getRoleNames() {
        List<String> names = new ArrayList<>();

        for (Role role : this.roles) {
            names.add(role.getName());
        }

        return names;
    }


    // ===== Getters =====

    public Long getId() {
        return id;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    @JsonIgnore
    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    public Timestamp getLastPasswordResetDate() {
        return lastPasswordResetDate;
    }

    public String getActivationTokenHash() {
        return activationTokenHash;
    }

    public Timestamp getActivationExpiresAt() {
        return activationExpiresAt;
    }

    public String getPasswordResetTokenHash() {
        return passwordResetTokenHash;
    }

    public Timestamp getPasswordResetExpiresAt() {
        return passwordResetExpiresAt;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public String getRegion() {
        return region;
    }

    public String getBiography() {
        return biography;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public BigDecimal getRegionLatitude() { return regionLatitude; }

    public BigDecimal getRegionLongitude() { return regionLongitude; }

    // ===== Setters =====

    public void setId(Long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Records the password change time so older access tokens can be rejected
    public void setPassword(String password) {
        this.lastPasswordResetDate = new Timestamp(System.currentTimeMillis());
        this.password = password;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setActivationTokenHash(String activationTokenHash) {
        this.activationTokenHash = activationTokenHash;
    }

    public void setActivationExpiresAt(Timestamp activationExpiresAt) {
        this.activationExpiresAt = activationExpiresAt;
    }

    public void setPasswordResetTokenHash(String passwordResetTokenHash) {
        this.passwordResetTokenHash = passwordResetTokenHash;
    }

    public void setPasswordResetExpiresAt(Timestamp passwordResetExpiresAt) {
        this.passwordResetExpiresAt = passwordResetExpiresAt;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public void setBiography(String biography) {
        this.biography = biography;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }

    public void setRegionLatitude(BigDecimal regionLatitude) { this.regionLatitude = regionLatitude; }

    public void setRegionLongitude(BigDecimal regionLongitude) { this.regionLongitude = regionLongitude; }
}
