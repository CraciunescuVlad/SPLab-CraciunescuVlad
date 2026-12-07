package com.example.studyplanner.dto;

public record NewLessonRequest(String title, String note, String imageUrl,
                               Integer studyMinutes, Integer difficulty) {
}
