package edu.academic.timetable.repository;

import edu.academic.timetable.entity.Specialisation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SpecialisationRepository extends JpaRepository<Specialisation, Long> {
    boolean existsByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
    Optional<Specialisation> findByCodeIgnoreCase(String code);
}
