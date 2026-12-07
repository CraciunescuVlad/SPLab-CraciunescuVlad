package com.example.studyplanner.model;

import com.example.studyplanner.visitor.StudyVisitor;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Radacina arborelui: Semester -> Course -> Lesson.
 */
@Entity
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @OneToMany(mappedBy = "semester", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<Course> courses = new ArrayList<>();

    protected Semester() {
    }

    public Semester(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void addCourse(Course course) {
        course.setSemester(this);
        courses.add(course);
    }

    public void accept(StudyVisitor visitor) {
        visitor.visitSemester(this);
        for (Course course : courses) {
            course.accept(visitor);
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Course> getCourses() {
        return courses;
    }
}
