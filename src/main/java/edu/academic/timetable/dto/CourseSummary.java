package edu.academic.timetable.dto;

public record CourseSummary(
        Long id,
        String code,
        String name,
        String description,
        String year,
        String term,
        String faculty,
        Integer credits,
        Integer capacity
) {}
