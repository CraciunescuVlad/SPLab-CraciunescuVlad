package com.example.studyplanner.persistence;

import com.example.studyplanner.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
}
