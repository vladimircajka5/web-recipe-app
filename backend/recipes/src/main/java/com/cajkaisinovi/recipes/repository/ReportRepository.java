package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Report;
import com.cajkaisinovi.recipes.domain.ReportStatus;
import com.cajkaisinovi.recipes.domain.ReportTargetType;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportRepository extends JpaRepository<Report, Long> {
	boolean existsByReporter_IdAndTargetTypeAndTargetId(Long reporterId, ReportTargetType targetType, Long targetId);
	
	Page<Report> findByReporter_Id(Long reporterId, Pageable pageable);

	@Override
	@EntityGraph(attributePaths = "reporter")
	Page<Report> findAll(Pageable pageable);

	@EntityGraph(attributePaths = "reporter")
	Page<Report> findByStatus(ReportStatus status, Pageable pageable);

	@Override
	@EntityGraph(attributePaths = "reporter")
    Optional<Report> findById(Long id);
	
	boolean existsByIdAndReporter_Id(Long id, Long reporterId);
	
	@Modifying
	@Query("""
	        update Report report
	        set report.status = :newStatus
	        where report.id = :reportId
	          and report.reporter.id = :reporterId
	          and report.status = :currentStatus
	        """)
	int updateStatusForReporter(
	        @Param("reportId") long reportId,
	        @Param("reporterId") Long reporterId,
	        @Param("currentStatus") ReportStatus currentStatus,
	        @Param("newStatus") ReportStatus newStatus
	);

	@Modifying
	@Query("""
        update Report report
        set report.status = :newStatus,
            report.rejectionReason = :rejectionReason
        where report.id = :reportId
          and report.status = :currentStatus
        """)
	int updateStatusForDecision(
			@Param("reportId") Long reportId,
			@Param("currentStatus") ReportStatus currentStatus,
			@Param("newStatus") ReportStatus newStatus,
			@Param("rejectionReason") String rejectionReason
	);

}