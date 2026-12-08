package edu.academic.timetable.dto;

import jakarta.validation.constraints.NotBlank;

public record GoogleRequest(@NotBlank String credential) {}
