package com.example.studyplanner;

import com.example.studyplanner.dto.*;
import com.example.studyplanner.service.NotFoundException;
import com.example.studyplanner.service.StudyPlannerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:servicetest")
@Transactional
class StudyPlannerServiceTests {

    @Autowired
    StudyPlannerService service;

    @Test
    void addBuildsTheTree() {
        SemesterDto semester = service.addSemester(new NewSemesterRequest("Anul 3 Sem 1", null));
        CourseDto course = service.addCourse(semester.id(), new NewCourseRequest("SP", "Prof"));
        LessonDto lesson = service.addLesson(course.id(),
                new NewLessonRequest("Composite", "notite", null, 90, 3));

        assertNotNull(lesson.id());
        assertEquals(90, lesson.studyMinutes());
        assertEquals(3, lesson.difficulty());
    }

    @Test
    void addRejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> service.addSemester(new NewSemesterRequest(" ", null)));
        SemesterDto semester = service.addSemester(new NewSemesterRequest("S", null));
        CourseDto course = service.addCourse(semester.id(), new NewCourseRequest("C", null));
        assertThrows(IllegalArgumentException.class,
                () -> service.addLesson(course.id(), new NewLessonRequest("L", null, null, 10, 9)));
        assertThrows(NotFoundException.class,
                () -> service.addCourse(9999L, new NewCourseRequest("C", null)));
    }

    @Test
    void viewReturnsTheWholeTree() {
        SemesterDto semester = service.addSemester(new NewSemesterRequest("Sem", null));
        CourseDto course = service.addCourse(semester.id(), new NewCourseRequest("SP", null));
        service.addLesson(course.id(), new NewLessonRequest("Visitor", null, null, 30, 2));
        service.addLesson(course.id(), new NewLessonRequest("Observer", null, null, 45, 4));

        SemesterDto loaded = service.getSemester(semester.id());
        assertEquals(1, loaded.courses().size());
        assertEquals(2, loaded.courses().get(0).lessons().size());
        assertEquals("Observer", service.getCourse(course.id()).lessons().get(1).title());
        assertThrows(NotFoundException.class, () -> service.getLesson(12345L));
    }

    @Test
    void summaryAggregatesTheSubtree() {
        SemesterDto semester = service.addSemester(new NewSemesterRequest("Sem", null));
        CourseDto sp = service.addCourse(semester.id(), new NewCourseRequest("SP", null));
        CourseDto pw = service.addCourse(semester.id(), new NewCourseRequest("PW", null));
        service.addLesson(sp.id(), new NewLessonRequest("Visitor", null, null, 60, 2));
        service.addLesson(sp.id(), new NewLessonRequest("Observer", null, null, 45, 5));
        service.addLesson(pw.id(), new NewLessonRequest("HTML", null, null, 30, 2));

        SummaryDto summary = service.getSemesterSummary(semester.id());
        assertEquals(2, summary.courseCount());
        assertEquals(3, summary.lessonCount());
        assertEquals(135, summary.totalMinutes());
        assertEquals("2h 15m", summary.totalTime());
        assertEquals(3.0, summary.averageDifficulty());
        assertEquals("Observer", summary.hardestLesson());
        assertEquals(2, summary.courses().size());
        assertEquals(105, summary.courses().get(0).totalMinutes());

        SummaryDto empty = service.getCourseSummary(
                service.addCourse(semester.id(), new NewCourseRequest("Empty", null)).id());
        assertEquals(0, empty.lessonCount());
        assertNull(empty.hardestLesson());
    }
}
