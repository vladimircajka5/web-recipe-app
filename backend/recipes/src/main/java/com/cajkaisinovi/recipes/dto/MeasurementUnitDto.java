package com.cajkaisinovi.recipes.dto;

import com.cajkaisinovi.recipes.domain.MeasurementUnit;

public class MeasurementUnitDto {

    private final Long id;
    private final String name;
    private final String abbreviation;

    public MeasurementUnitDto(MeasurementUnit unit) {
        this.id = unit.getId();
        this.name = unit.getName();
        this.abbreviation = unit.getAbbreviation();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAbbreviation() {
        return abbreviation;
    }
}