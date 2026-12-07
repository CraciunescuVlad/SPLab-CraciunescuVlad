package com.example.studyplanner.dto;

import com.example.studyplanner.model.Course;

import java.util.List;

public record CourseDto(Long id, String name, String professor, List<LessonDto> lessons) {

    public static CourseDto from(Course course) {
        return new CourseDto(course.getId(), course.getName(), course.getProfessor(),
                course.getLessons().stream().map(LessonDto::from).toList());
    }
}
