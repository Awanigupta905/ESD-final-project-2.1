package edu.academic.timetable.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "course_code", nullable = false, unique = true, length = 30)
    private String code;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(length = 1000)
    private String description;
    @Column(name = "academic_year", nullable = false, length = 40)
    private String year;
    @Column(nullable = false, length = 24)
    private String term;
    @Column(nullable = false, length = 160)
    private String faculty;
    @Column(nullable = false)
    private Integer credits;
    @Column(nullable = false)
    private Integer capacity;
    protected Course() {}
    public Course(String code, String name, String description,
                  String year, String term, String faculty, Integer credits, Integer capacity) {
        this.code = code; this.name = name; this.description = description;
        this.year = year; this.term = term; this.faculty = faculty; this.credits = credits; this.capacity = capacity;
    }
    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getYear() { return year; }
    public String getTerm() { return term; }
    public String getFaculty() { return faculty; }
    public Integer getCredits() { return credits; }
    public Integer getCapacity() { return capacity; }
}
