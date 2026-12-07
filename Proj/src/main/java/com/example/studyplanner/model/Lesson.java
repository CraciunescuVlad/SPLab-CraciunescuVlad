package com.example.studyplanner.model;

import com.example.studyplanner.visitor.StudyVisitor;
import jakarta.persistence.*;

/**
 * Frunza arborelui: o lectie cu datele ei
 * [Note, Image, Study time (min), Difficulty (1..5)].
 */
@Entity
public class Lesson {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 4000)
    private String note;

    private String imageUrl;

    private int studyMinutes;

    private int difficulty;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    protected Lesson() {
    }

    public Lesson(String title, String note, String imageUrl, int studyMinutes, int difficulty) {
        this.title = title;
        this.note = note;
        this.imageUrl = imageUrl;
        this.studyMinutes = studyMinutes;
        this.difficulty = difficulty;
    }

    public void accept(StudyVisitor visitor) {
        visitor.visitLesson(this);
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getStudyMinutes() {
        return studyMinutes;
    }

    public void setStudyMinutes(int studyMinutes) {
        this.studyMinutes = studyMinutes;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public Course getCourse() {
        return course;
    }

    void setCourse(Course course) {
        this.course = course;
    }
}
