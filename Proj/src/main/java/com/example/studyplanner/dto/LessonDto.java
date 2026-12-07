package com.example.studyplanner.dto;

import com.example.studyplanner.model.Lesson;

public record LessonDto(Long id, String title, String note, String imageUrl,
                        int studyMinutes, int difficulty) {

    public static LessonDto from(Lesson lesson) {
        return new LessonDto(lesson.getId(), lesson.getTitle(), lesson.getNote(),
                lesson.getImageUrl(), lesson.getStudyMinutes(), lesson.getDifficulty());
    }
}
