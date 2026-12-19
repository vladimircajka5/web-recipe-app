package com.cajkaisinovi.recipes.dto.report;

import com.cajkaisinovi.recipes.domain.report.Report;
import com.cajkaisinovi.recipes.domain.report.ReportStatus;
import com.cajkaisinovi.recipes.domain.report.ReportTargetType;

import java.time.LocalDateTime;

public class ReportDto {

    private final Long id;
    private final ReportTargetType targetType;
    private final Long targetId;
    private final String reason;
    private final ReportStatus status;
    private final String rejectionReason;
    private final LocalDateTime createdAt;

    private final String photoKey;

    public ReportDto(Report report) {
        this.id = report.getId();
        this.targetType = report.getTargetType();
        this.targetId = report.getTargetId();
        this.reason = report.getReason();
        this.status = report.getStatus();
        this.rejectionReason = report.getRejectionReason();
        this.createdAt = report.getCreatedAt();
        this.photoKey = report.getPhotoKey();
    }

    public Long getId() {
        return id;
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