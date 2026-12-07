package com.example.studyplanner.visitor;

import com.example.studyplanner.model.Course;
import com.example.studyplanner.model.Lesson;
import com.example.studyplanner.model.Semester;

/**
 * Visitor pattern: operatii pe arborele Semester -> Course -> Lesson
 * fara a modifica clasele modelului.
 */
public interface StudyVisitor {

    void visitSemester(Semester semester);

    void visitCourse(Course course);

    void visitLesson(Lesson lesson);
}
