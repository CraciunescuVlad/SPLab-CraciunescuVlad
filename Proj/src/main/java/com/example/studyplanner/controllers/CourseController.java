package com.example.studyplanner.controllers;

import com.example.studyplanner.dto.LessonDto;
import com.example.studyplanner.dto.NewLessonRequest;
import com.example.studyplanner.dto.SummaryDto;
import com.example.studyplanner.dto.CourseDto;
import com.example.studyplanner.service.StudyPlannerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final StudyPlannerService service;

    public CourseController(StudyPlannerService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public CourseDto getCourse(@PathVariable Long id) {
        return service.getCourse(id);
    }

    @GetMapping("/{id}/summary")
    public SummaryDto getCourseSummary(@PathVariable Long id) {
        return service.getCourseSummary(id);
    }

    @PostMapping("/{id}/lessons")
    public ResponseEntity<LessonDto> addLesson(@PathVariable Long id, @RequestBody NewLessonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addLesson(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        service.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}
