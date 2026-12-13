package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByIdAndRecipient_Id(Long id, Long recipientId);

    boolean existsByRecipient_IdAndEventKey(Long recipientId, String eventKey);

    Optional<Notification> findByRecipient_IdAndEventKey(Long recipientId, String eventKey);

    Page<Notification> findByRecipient_Id(Long recipientId, Pageable pageable);
}
