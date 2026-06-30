package com.project.dao;

import com.project.model.Course;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for Registration operations.
 * Handles the many-to-many relationship between Students and Courses.
 */
public interface RegistrationDAO {

    /**
     * Registers a student for a course.
     *
     * @param studentId the student's ID
     * @param courseId  the course's ID
     * @throws SQLException if a DB error occurs (e.g., duplicate or FK violation)
     */
    void registerCourse(String studentId, String courseId) throws SQLException;

    /**
     * Drops (un-registers) a student from a course.
     *
     * @param studentId the student's ID
     * @param courseId  the course's ID
     * @return {@code true} if a registration was deleted
     */
    boolean dropCourse(String studentId, String courseId) throws SQLException;

    /**
     * Returns the full {@link Course} objects for every course a student is
     * registered in.
     *
     * @param studentId the student's ID
     * @return list of registered courses (may be empty, never {@code null})
     */
    List<Course> getRegisteredCourses(String studentId) throws SQLException;

    /**
     * Calculates the sum of credits for all courses a student is registered in.
     *
     * @param studentId the student's ID
     * @return total credits (0 if none registered)
     */
    int getTotalCredits(String studentId) throws SQLException;

    /**
     * Checks whether a student is already registered for a specific course.
     *
     * @param studentId the student's ID
     * @param courseId  the course's ID
     * @return {@code true} if already registered
     */
    boolean isAlreadyRegistered(String studentId, String courseId) throws SQLException;
}
