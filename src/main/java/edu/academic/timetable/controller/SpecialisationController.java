package edu.academic.timetable.controller;

import edu.academic.timetable.dto.SpecialisationRequest;
import edu.academic.timetable.dto.SpecialisationResponse;
import edu.academic.timetable.dto.CourseSummary;
import edu.academic.timetable.service.SpecialisationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/specialisations")
public class SpecialisationController {
    private final SpecialisationService service;

    public SpecialisationController(SpecialisationService service) { this.service = service; }

    @GetMapping
    public List<SpecialisationResponse> list(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        return service.list(authorization);
    }

    @GetMapping("/{id}")
    public SpecialisationResponse get(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        return service.get(authorization, id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpecialisationResponse create(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody SpecialisationRequest request) {
        return service.create(authorization, request);
    }

    @PutMapping("/{id}")
    public SpecialisationResponse update(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @Valid @RequestBody SpecialisationRequest request) {
        return service.update(authorization, id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        service.delete(authorization, id);
    }

    @GetMapping("/{id}/available-courses")
    public List<CourseSummary> availableCourses(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id) {
        return service.availableCourses(authorization, id);
    }

    @PutMapping("/{id}/courses/{courseId}")
    public SpecialisationResponse addCourse(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @PathVariable Long courseId) {
        return service.addCourse(authorization, id, courseId);
    }

    @DeleteMapping("/{id}/courses/{courseId}")
    public SpecialisationResponse removeCourse(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable Long id,
            @PathVariable Long courseId) {
        return service.removeCourse(authorization, id, courseId);
    }
}
