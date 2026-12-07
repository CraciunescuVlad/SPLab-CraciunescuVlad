package com.example.studyplanner.persistence;

import com.example.studyplanner.model.Semester;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SemesterRepository extends JpaRepository<Semester, Long> {
}
