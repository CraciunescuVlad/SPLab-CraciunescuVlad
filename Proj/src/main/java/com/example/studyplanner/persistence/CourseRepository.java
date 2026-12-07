package com.example.studyplanner.persistence;

import com.example.studyplanner.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
