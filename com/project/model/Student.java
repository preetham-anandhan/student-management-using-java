package com.project.model;

import java.util.Objects;

/**
 * Model class representing a Student in the Course Registration System.
 * Uses encapsulation with private fields and public getters/setters.
 */
public class Student {
    private String studentId;
    private String studentName;
    private String department;
    private String semester;

    /** Default constructor */
    public Student() {
    }

    /**
     * Parameterized constructor to create a Student instance.
     *
     * @param studentId   unique identifier for the student (e.g., "STU001")
     * @param studentName full name of the student
     * @param department  department the student belongs to (e.g., "CSE", "ECE")
     * @param semester    current semester (e.g., "1", "2", ... "8")
     */
    public Student(String studentId, String studentName, String department, String semester) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.department = department;
        this.semester = semester;
    }

    // ───────────────────────── Getters & Setters ─────────────────────────

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    // ───────────────────────── Object Overrides ─────────────────────────

    @Override
    public String toString() {
        return studentId + " - " + studentName + " (" + department + ", Sem " + semester + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }
}
