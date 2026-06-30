package com.project.model;

/**
 * Model class representing a course Registration (many-to-many relationship
 * between Students and Courses).
 */
public class Registration {
    private int id;          // Auto-incremented primary key
    private String studentId;
    private String courseId;

    /** Default constructor */
    public Registration() {
    }

    /**
     * Constructor used when creating a new registration (id is auto-generated).
     *
     * @param studentId the student registering
     * @param courseId  the course being registered for
     */
    public Registration(String studentId, String courseId) {
        this.studentId = studentId;
        this.courseId = courseId;
    }

    /**
     * Full constructor including the database-generated id.
     *
     * @param id        auto-generated registration id
     * @param studentId the student's id
     * @param courseId  the course's id
     */
    public Registration(int id, String studentId, String courseId) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    @Override
    public String toString() {
        return "Registration{id=" + id + ", studentId='" + studentId + "', courseId='" + courseId + "'}";
    }
}
