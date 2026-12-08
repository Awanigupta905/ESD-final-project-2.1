package edu.academic.timetable.repository;

import edu.academic.timetable.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findAllByOrderByCodeAsc();
}
