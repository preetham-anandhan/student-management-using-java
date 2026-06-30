package com.project.dao;

import com.project.model.Course;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for Course CRUD operations.
 */
public interface CourseDAO {

    /** Returns all courses in the database, ordered by course ID. */
    List<Course> getAllCourses() throws SQLException;

    /**
     * Retrieves a single course by its exact ID.
     *
     * @param courseId the course's unique ID
     * @return the {@link Course} or {@code null} if not found
     */
    Course getCourseById(String courseId) throws SQLException;

    /** Inserts a new course record. */
    void addCourse(Course course) throws SQLException;

    /**
     * Searches for courses whose ID contains the given query string
     * (case-insensitive partial match).
     *
     * @param query the search term
     * @return matching courses
     */
    List<Course> searchCourseById(String query) throws SQLException;
}
