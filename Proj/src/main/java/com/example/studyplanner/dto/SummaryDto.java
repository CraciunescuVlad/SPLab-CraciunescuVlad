package com.example.studyplanner.dto;

import com.example.studyplanner.visitor.SummaryVisitor;

import java.util.List;

public record SummaryDto(String type, Long id, String name,
                         int courseCount, int lessonCount,
                         int totalMinutes, String totalTime,
                         double averageDifficulty, String hardestLesson,
                         List<SummaryDto> courses) {

    public static SummaryDto of(String type, Long id, String name,
                                SummaryVisitor visitor, List<SummaryDto> courses) {
        int minutes = visitor.getTotalMinutes();
        String hardest = visitor.getHardestLesson() == null ? null : visitor.getHardestLesson().getTitle();
        return new SummaryDto(type, id, name,
                visitor.getCourseCount(), visitor.getLessonCount(),
                minutes, (minutes / 60) + "h " + (minutes % 60) + "m",
                visitor.getAverageDifficulty(), hardest, courses);
    }
}
