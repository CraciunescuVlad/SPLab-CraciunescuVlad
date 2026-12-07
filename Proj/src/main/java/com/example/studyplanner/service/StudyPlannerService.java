package com.example.studyplanner.service;

import com.example.studyplanner.dto.*;
import com.example.studyplanner.model.Course;
import com.example.studyplanner.model.Lesson;
import com.example.studyplanner.model.Semester;
import com.example.studyplanner.persistence.CourseRepository;
import com.example.studyplanner.persistence.LessonRepository;
import com.example.studyplanner.persistence.SemesterRepository;
import com.example.studyplanner.visitor.SummaryVisitor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StudyPlannerService {

    private final SemesterRepository semesterRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;

    public StudyPlannerService(SemesterRepository semesterRepository,
                               CourseRepository courseRepository,
                               LessonRepository lessonRepository) {
        this.semesterRepository = semesterRepository;
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
    }

    // ---------- <add> ----------

    public SemesterDto addSemester(NewSemesterRequest request) {
        Semester semester = new Semester(requireText(request.name(), "name"), request.description());
        return SemesterDto.from(semesterRepository.save(semester));
    }

    public CourseDto addCourse(Long semesterId, NewCourseRequest request) {
        Semester semester = findSemester(semesterId);
        Course course = new Course(requireText(request.name(), "name"), request.professor());
        semester.addCourse(course);
        return CourseDto.from(courseRepository.save(course));
    }

    public LessonDto addLesson(Long courseId, NewLessonRequest request) {
        Course course = findCourse(courseId);
        int minutes = request.studyMinutes() == null ? 0 : request.studyMinutes();
        int difficulty = request.difficulty() == null ? 1 : request.difficulty();
        if (minutes < 0) {
            throw new IllegalArgumentException("studyMinutes must be >= 0");
        }
        if (difficulty < 1 || difficulty > 5) {
            throw new IllegalArgumentException("difficulty must be between 1 and 5");
        }
        Lesson lesson = new Lesson(requireText(request.title(), "title"), request.note(),
                request.imageUrl(), minutes, difficulty);
        course.addLesson(lesson);
        return LessonDto.from(lessonRepository.save(lesson));
    }

    // ---------- <view> ----------

    @Transactional(readOnly = true)
    public List<SemesterDto> getAllSemesters() {
        return semesterRepository.findAll().stream().map(SemesterDto::from).toList();
    }

    @Transactional(readOnly = true)
    public SemesterDto getSemester(Long id) {
        return SemesterDto.from(findSemester(id));
    }

    @Transactional(readOnly = true)
    public CourseDto getCourse(Long id) {
        return CourseDto.from(findCourse(id));
    }

    @Transactional(readOnly = true)
    public LessonDto getLesson(Long id) {
        return LessonDto.from(findLesson(id));
    }

    // ---------- <summary> ----------

    @Transactional(readOnly = true)
    public SummaryDto getSemesterSummary(Long id) {
        Semester semester = findSemester(id);
        SummaryVisitor visitor = new SummaryVisitor();
        semester.accept(visitor);
        List<SummaryDto> perCourse = semester.getCourses().stream().map(this::summarize).toList();
        return SummaryDto.of("semester", semester.getId(), semester.getName(), visitor, perCourse);
    }

    @Transactional(readOnly = true)
    public SummaryDto getCourseSummary(Long id) {
        return summarize(findCourse(id));
    }

    private SummaryDto summarize(Course course) {
        SummaryVisitor visitor = new SummaryVisitor();
        course.accept(visitor);
        return SummaryDto.of("course", course.getId(), course.getName(), visitor, List.of());
    }

    // ---------- delete (sterge si subarborele) ----------

    public void deleteSemester(Long id) {
        semesterRepository.delete(findSemester(id));
    }

    public void deleteCourse(Long id) {
        Course course = findCourse(id);
        course.getSemester().getCourses().remove(course);
    }

    public void deleteLesson(Long id) {
        Lesson lesson = findLesson(id);
        lesson.getCourse().getLessons().remove(lesson);
    }

    // ---------- helpers ----------

    Semester findSemester(Long id) {
        return semesterRepository.findById(id).orElseThrow(() -> new NotFoundException("Semester", id));
    }

    Course findCourse(Long id) {
        return courseRepository.findById(id).orElseThrow(() -> new NotFoundException("Course", id));
    }

    Lesson findLesson(Long id) {
        return lessonRepository.findById(id).orElseThrow(() -> new NotFoundException("Lesson", id));
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }
}
