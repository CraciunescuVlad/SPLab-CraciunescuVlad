package com.example.studyplanner.model;

import com.example.studyplanner.visitor.StudyVisitor;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Nivelul 2 din arbore: un curs dintr-un semestru.
 */
@Entity
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String professor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id")
    private Semester semester;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Lesson> lessons = new ArrayList<>();

    protected Course() {
    }

    public Course(String name, String professor) {
        this.name = name;
        this.professor = professor;
    }

    public void addLesson(Lesson lesson) {
        lesson.setCourse(this);
        lessons.add(lesson);
    }

    public void accept(StudyVisitor visitor) {
        visitor.visitCourse(this);
        for (Lesson lesson : lessons) {
            lesson.accept(visitor);
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getProfessor() {
        return professor;
    }

    public void setProfessor(String professor) {
        this.professor = professor;
    }

    public Semester getSemester() {
        return semester;
    }

    void setSemester(Semester semester) {
        this.semester = semester;
    }

    public List<Lesson> getLessons() {
        return lessons;
    }
}
