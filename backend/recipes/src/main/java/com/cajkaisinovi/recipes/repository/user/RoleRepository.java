package com.cajkaisinovi.recipes.repository.user;

import com.cajkaisinovi.recipes.domain.user.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

// Database access for user roles
public interface RoleRepository extends JpaRepository<Role, Long> {

    List<Role> findByName(String name);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Role> findOneByName(String name);
}