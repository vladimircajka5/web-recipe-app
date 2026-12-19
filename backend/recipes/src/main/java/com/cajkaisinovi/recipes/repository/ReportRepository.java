package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.report.Report;
import com.cajkaisinovi.recipes.domain.report.ReportStatus;
import com.cajkaisinovi.recipes.domain.report.ReportTargetType;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReportRepository extends JpaRepository<Report, Long> {
	boolean existsByReporter_IdAndTargetTypeAndTargetIdAndPhotoKey(
			Long reporterId,
			ReportTargetType targetType,
			Long targetId,
			String photoKey
	);
	
	Page<Report> findByReporter_Id(Long reporterId, Pageable pageable);

	Page<Report> findByReporter_IdAndStatus(Long reporterId, ReportStatus status, Pageable pageable);

	@Override
	@Query(value = """
        SELECT r
        FROM Report r
        JOIN FETCH r.reporter
        """, countQuery = """
        SELECT COUNT(r)
        FROM Report r
        """)
	Page<Report> findAll(Pageable pageable);

	@Query(value = """
        SELECT r
        FROM Report r
        JOIN FETCH r.reporter
        WHERE r.status = :status
        """, countQuery = """
        SELECT COUNT(r)
        FROM Report r
        WHERE r.status = :status
        """)
	Page<Report> findByStatus(@Param("status") ReportStatus status, Pageable pageable);

	@Override
	@Query("""
        SELECT r
        FROM Report r
        JOIN FETCH r.reporter
        WHERE r.id = :id
        """)
	Optional<Report> findById(@Param("id") Long id);
	
	boolean existsByIdAndReporter_Id(Long id, Long reporterId);

	Optional<Report> findByIdAndReporter_Id(Long reportId, Long reporterId);
	
	@Modifying
	@Query("""
	        UPDATE Report report
	        SET report.status = :newStatus
	        WHERE report.id = :reportId
	          AND report.reporter.id = :reporterId
	          AND report.status = :currentStatus
	        """)
	int updateStatusForReporter(
	        @Param("reportId") long reportId,
	        @Param("reporterId") Long reporterId,
	        @Param("currentStatus") ReportStatus currentStatus,
	        @Param("newStatus") ReportStatus newStatus
	);

	@Modifying
	@Query("""
        UPDATE Report report
        SET report.status = :newStatus,
            report.rejectionReason = :rejectionReason
        WHERE report.id = :reportId
          AND report.status = :currentStatus
        """)
	int updateStatusForDecision(
			@Param("reportId") Long reportId,
			@Param("currentStatus") ReportStatus currentStatus,
			@Param("newStatus") ReportStatus newStatus,
			@Param("rejectionReason") String rejectionReason
	);

}