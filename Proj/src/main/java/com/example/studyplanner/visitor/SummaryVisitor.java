package com.example.studyplanner.visitor;

import com.example.studyplanner.model.Course;
import com.example.studyplanner.model.Lesson;
import com.example.studyplanner.model.Semester;

/**
 * Parcurge un subarbore si aduna statisticile pentru <summary>.
 */
public class SummaryVisitor implements StudyVisitor {

    private int courseCount;
    private int lessonCount;
    private int totalMinutes;
    private int difficultySum;
    private Lesson hardestLesson;

    @Override
    public void visitSemester(Semester semester) {
        // nimic de numarat la nivelul semestrului; copiii sunt vizitati prin accept()
    }

    @Override
    public void visitCourse(Course course) {
        courseCount++;
    }

    @Override
    public void visitLesson(Lesson lesson) {
        lessonCount++;
        totalMinutes += lesson.getStudyMinutes();
        difficultySum += lesson.getDifficulty();
        if (hardestLesson == null || lesson.getDifficulty() > hardestLesson.getDifficulty()) {
            hardestLesson = lesson;
        }
    }

    public int getCourseCount() {
        return courseCount;
    }

    public int getLessonCount() {
        return lessonCount;
    }

    public int getTotalMinutes() {
        return totalMinutes;
    }

    public double getAverageDifficulty() {
        if (lessonCount == 0) {
            return 0;
        }
        return Math.round(difficultySum * 100.0 / lessonCount) / 100.0;
    }

    public Lesson getHardestLesson() {
        return hardestLesson;
    }
}
