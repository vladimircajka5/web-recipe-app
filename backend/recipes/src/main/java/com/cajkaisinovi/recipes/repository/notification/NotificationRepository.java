package com.cajkaisinovi.recipes.repository.notification;

import com.cajkaisinovi.recipes.domain.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Optional<Notification> findByIdAndRecipient_Id(Long id, Long recipientId);

    boolean existsByRecipient_IdAndEventKey(Long recipientId, String eventKey);

    Optional<Notification> findByRecipient_IdAndEventKey(Long recipientId, String eventKey);

    Page<Notification> findByRecipient_Id(Long recipientId, Pageable pageable);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        UPDATE Notification notification
        SET notification.read = :read
        WHERE notification.id = :id
          AND notification.recipient.id = :recipientId
        """)
    int updateReadForRecipient(
            @Param("id") Long id,
            @Param("recipientId") Long recipientId,
            @Param("read") boolean read);
}
