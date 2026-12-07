package com.example.studyplanner.dto;

import com.example.studyplanner.model.Semester;

import java.util.List;

public record SemesterDto(Long id, String name, String description, List<CourseDto> courses) {

    public static SemesterDto from(Semester semester) {
        return new SemesterDto(semester.getId(), semester.getName(), semester.getDescription(),
                semester.getCourses().stream().map(CourseDto::from).toList());
    }
}
