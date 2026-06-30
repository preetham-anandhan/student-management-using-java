package com.project.model;

import java.util.Objects;

/**
 * Model class representing a Course in the Course Registration System.
 * Stores course details including the assigned faculty member.
 */
public class Course {
    private String courseId;
    private String courseName;
    private int credits;
    private String faculty;

    /** Default constructor */
    public Course() {
    }

    /**
     * Parameterized constructor to create a Course instance.
     *
     * @param courseId   unique course identifier (e.g., "CS101")
     * @param courseName name of the course
     * @param credits    number of credit hours
     * @param faculty    name of the faculty teaching the course
     */
    public Course(String courseId, String courseName, int credits, String faculty) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.credits = credits;
        this.faculty = faculty;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getFaculty() {
        return faculty;
    }

    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }

    // ───────────────────────── Object Overrides ─────────────────────────

    @Override
    public String toString() {
        return courseId + " - " + courseName + " (" + credits + " Credits, " + faculty + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return Objects.equals(courseId, course.courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }
}
