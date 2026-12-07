package com.example.studyplanner.controllers;

import com.example.studyplanner.dto.LessonDto;
import com.example.studyplanner.service.StudyPlannerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    private final StudyPlannerService service;

    public LessonController(StudyPlannerService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public LessonDto getLesson(@PathVariable Long id) {
        return service.getLesson(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        service.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}
