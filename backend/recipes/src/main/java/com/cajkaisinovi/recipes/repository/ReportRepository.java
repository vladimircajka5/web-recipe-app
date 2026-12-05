package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.ReportTargetType;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
	boolean existsByReporter_IdAndTargetTypeAndTargetId(
	        Long reporterId, ReportTargetType targetType, Long targetId);
}