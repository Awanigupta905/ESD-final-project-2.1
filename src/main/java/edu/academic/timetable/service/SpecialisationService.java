package edu.academic.timetable.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import edu.academic.timetable.dto.CourseSummary;
import edu.academic.timetable.dto.SpecialisationRequest;
import edu.academic.timetable.dto.SpecialisationResponse;
import edu.academic.timetable.entity.Course;
import edu.academic.timetable.entity.Specialisation;
import edu.academic.timetable.repository.CourseRepository;
import edu.academic.timetable.repository.SpecialisationRepository;

@Service
public class SpecialisationService {
    private final SpecialisationRepository specialisations;
    private final CourseRepository courses;
    private final AuthService auth;

    public SpecialisationService(SpecialisationRepository specialisations, CourseRepository courses, AuthService auth) {
        this.specialisations = specialisations;
        this.courses = courses;
        this.auth = auth;
    }

    @Transactional(readOnly = true)
    public List<SpecialisationResponse> list(String token) {
        auth.requireUser(token);
        return specialisations.findAll(Sort.by(Sort.Order.asc("name"))).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SpecialisationResponse get(String token, Long id) {
        auth.requireUser(token);
        return toResponse(findSpecialisation(id));
    }

    @Transactional
    public SpecialisationResponse create(String token, SpecialisationRequest request) {
        auth.requireAdmin(token);
        String code = normalizeCode(request.code());
        String name = request.name().trim();
        ensureCodeUnique(code, null);
        Specialisation saved = specialisations.save(new Specialisation(code, name, normalizeDescription(request.description()),
                request.year(), request.creditsRequired()));
        return toResponse(saved);
    }

    @Transactional
    public SpecialisationResponse update(String token, Long id, SpecialisationRequest request) {
        auth.requireAdmin(token);
        Specialisation existing = findSpecialisation(id);
        String code = normalizeCode(request.code());
        String name = request.name().trim();
        ensureCodeUnique(code, id);
        existing.update(code, name, normalizeDescription(request.description()), request.year(), request.creditsRequired());
        return toResponse(existing);
    }

    @Transactional
    public void delete(String token, Long id) {
        auth.requireAdmin(token);
        Specialisation existing = findSpecialisation(id);
        if (!existing.getCourses().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This specialisation has registered courses. Reassign or remove those courses before deleting it.");
        }
        specialisations.delete(existing);
    }

    @Transactional(readOnly = true)
    public List<CourseSummary> availableCourses(String token, Long id) {
        auth.requireUser(token);
        Specialisation specialisation = findSpecialisation(id);
        Set<Long> linkedIds = specialisation.getCourses().stream().map(Course::getId).collect(Collectors.toSet());
        return courses.findAllByOrderByCodeAsc().stream()
                .filter(course -> !linkedIds.contains(course.getId()))
                .map(this::toCourseSummary).toList();
    }

    @Transactional
    public SpecialisationResponse addCourse(String token, Long specialisationId, Long courseId) {
        auth.requireAdmin(token);
        Specialisation specialisation = findSpecialisation(specialisationId);
        Course course = courses.findById(courseId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Course was not found"));
        specialisation.addCourse(course);
        return toResponse(specialisation);
    }

    @Transactional
    public SpecialisationResponse removeCourse(String token, Long specialisationId, Long courseId) {
        auth.requireAdmin(token);
        Specialisation specialisation = findSpecialisation(specialisationId);
        Course course = courses.findById(courseId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Course was not found"));
        if (!specialisation.getCourses().remove(course)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Course is not linked to this specialisation");
        }
        return toResponse(specialisation);
    }

    private Specialisation findSpecialisation(Long id) {
        return specialisations.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Specialisation was not found"));
    }

    private void ensureCodeUnique(String code, Long currentId) {
        boolean duplicateCode = currentId == null
                ? specialisations.existsByCodeIgnoreCase(code)
                : specialisations.existsByCodeIgnoreCaseAndIdNot(code, currentId);
        if (duplicateCode) throw new ResponseStatusException(HttpStatus.CONFLICT, "A specialisation with this code already exists");
    }

    private SpecialisationResponse toResponse(Specialisation item) {
        List<CourseSummary> courseRows = item.getCourses().stream()
                .map(this::toCourseSummary)
                .toList();
        return new SpecialisationResponse(item.getId(), item.getCode(), item.getName(), item.getDescription(),
                item.getYear(), item.getCreditsRequired(), courseRows);
    }

    private CourseSummary toCourseSummary(Course course) {
        return new CourseSummary(course.getId(), course.getCode(), course.getName(), course.getDescription(),
                course.getYear(), course.getTerm(), course.getFaculty(), course.getCredits(), course.getCapacity());
    }

    private String normalizeCode(String code) { return code.trim().toUpperCase(); }
    private String normalizeDescription(String description) {
        if (description == null || description.isBlank()) return null;
        return description.trim();
    }
}
