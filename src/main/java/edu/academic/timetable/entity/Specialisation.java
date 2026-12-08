package edu.academic.timetable.entity;

import jakarta.persistence.*;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "specialisations", uniqueConstraints =
        @UniqueConstraint(name = "uq_specialisation_code", columnNames = "code"))
public class Specialisation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 20)
    private String code;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(name = "program_year", nullable = false)
    private Integer year;
    @Column(name = "credits_required", nullable = false)
    private Integer creditsRequired;
    @ManyToMany
    @JoinTable(name = "specialisation_courses",
            joinColumns = @JoinColumn(name = "specialisation_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id"))
    @OrderBy("code ASC")
    private Set<Course> courses = new LinkedHashSet<>();

    protected Specialisation() {}
    public Specialisation(String code, String name, String description, Integer year, Integer creditsRequired) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.year = year;
        this.creditsRequired = creditsRequired;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Integer getYear() { return year; }
    public Integer getCreditsRequired() { return creditsRequired; }
    public Set<Course> getCourses() { return courses; }

    public void addCourse(Course course) { courses.add(course); }
    public void removeCourse(Course course) { courses.remove(course); }

    public void update(String code, String name, String description, Integer year, Integer creditsRequired) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.year = year;
        this.creditsRequired = creditsRequired;
    }
}
