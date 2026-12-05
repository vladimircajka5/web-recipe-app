package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.ReportTargetType;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
	boolean existsByReporter_IdAndTargetTypeAndTargetId(Long reporterId, ReportTargetType targetType, Long targetId);
	
	Page<Report> findByReporter_Id(Long reporterId, Pageable pageable);
}