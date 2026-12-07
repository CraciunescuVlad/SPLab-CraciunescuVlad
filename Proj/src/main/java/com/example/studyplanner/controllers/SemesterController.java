package com.example.studyplanner.controllers;

import com.example.studyplanner.dto.CourseDto;
import com.example.studyplanner.dto.NewCourseRequest;
import com.example.studyplanner.dto.NewSemesterRequest;
import com.example.studyplanner.dto.SemesterDto;
import com.example.studyplanner.dto.SummaryDto;
import com.example.studyplanner.service.StudyPlannerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/semesters")
public class SemesterController {

    private final StudyPlannerService service;

    public SemesterController(StudyPlannerService service) {
        this.service = service;
    }

    @GetMapping
    public List<SemesterDto> getAllSemesters() {
        return service.getAllSemesters();
    }

    @GetMapping("/{id}")
    public SemesterDto getSemester(@PathVariable Long id) {
        return service.getSemester(id);
    }

    @GetMapping("/{id}/summary")
    public SummaryDto getSemesterSummary(@PathVariable Long id) {
        return service.getSemesterSummary(id);
    }

    @PostMapping
    public ResponseEntity<SemesterDto> addSemester(@RequestBody NewSemesterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addSemester(request));
    }

    @PostMapping("/{id}/courses")
    public ResponseEntity<CourseDto> addCourse(@PathVariable Long id, @RequestBody NewCourseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addCourse(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSemester(@PathVariable Long id) {
        service.deleteSemester(id);
        return ResponseEntity.noContent().build();
    }
}
