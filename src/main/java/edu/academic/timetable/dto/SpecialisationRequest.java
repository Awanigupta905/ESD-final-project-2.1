package edu.academic.timetable.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SpecialisationRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9-]{2,20}", message = "must be 2 to 20 letters, numbers, or hyphens") String code,
        @NotBlank @Size(min = 2, max = 120) String name,
        @Size(max = 1000) String description,
        @NotNull @Min(1) @Max(8) Integer year,
        @NotNull @Min(0) @Max(200) Integer creditsRequired
) {}
