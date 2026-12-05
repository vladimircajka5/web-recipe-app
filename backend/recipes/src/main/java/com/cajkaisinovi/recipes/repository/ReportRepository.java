package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.Report;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
}