package edu.academic.timetable.dto;

import java.util.List;

public record SpecialisationResponse(
        Long id,
        String code,
        String name,
        String description,
        Integer year,
        Integer creditsRequired,
        List<CourseSummary> courses
) {}
