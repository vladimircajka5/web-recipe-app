package com.cajkaisinovi.recipes.domain.report;

import com.cajkaisinovi.recipes.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "reports", uniqueConstraints = {
	    @UniqueConstraint(
	        name = "uk_reports_reporter_target",
                columnNames = {"reporter_id", "target_type", "target_id", "photo_key"}
	    )
	})
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false)
    private ReportTargetType targetType;

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(name = "photo_key", nullable = false, length = 255)
    private String photoKey;

    @NotBlank
    @Column(nullable = false, columnDefinition = "text")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "rejection_reason", columnDefinition = "text")
    private String rejectionReason;

    protected Report() {
    }

    public Report(User reporter, ReportTargetType targetType, Long targetId, String reason) {
        this(reporter, targetType, targetId, reason, "");
    }

    public Report(
            User reporter,
            ReportTargetType targetType,
            Long targetId,
            String reason,
            String photoKey) {
        this.reporter = reporter;
        this.targetType = targetType;
        this.targetId = targetId;
        this.reason = reason;
        this.photoKey = photoKey;
        this.status = ReportStatus.NEW;
    }

    @PrePersist
    private void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getReporter() {
        return reporter;
    }

    public ReportTargetType getTargetType() {
        return targetType;
    }

    public Long getTargetId() {
        return targetId;
    }

    public String getReason() {
        return reason;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getPhotoKey() {
        return photoKey;
    }
}