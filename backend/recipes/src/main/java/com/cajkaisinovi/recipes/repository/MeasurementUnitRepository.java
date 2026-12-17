package com.cajkaisinovi.recipes.repository;

import com.cajkaisinovi.recipes.domain.MeasurementUnit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MeasurementUnitRepository
        extends JpaRepository<MeasurementUnit, Long> {

    List<MeasurementUnit> findAllByOrderByNameAsc();
}