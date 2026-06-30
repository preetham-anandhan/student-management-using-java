package com.project.dao;

import com.project.model.Student;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for Student CRUD operations.
 * All implementations must use {@link java.sql.PreparedStatement} for queries.
 */
public interface StudentDAO {

    /**
     * Inserts a new student record into the database.
     *
     * @param student the student to add
     * @throws SQLException if a database error occurs or the ID already exists
     */
    void addStudent(Student student) throws SQLException;

    /**
     * Updates an existing student record.
     *
     * @param student the student with updated field values
     * @return {@code true} if a row was updated, {@code false} if not found
     */
    boolean updateStudent(Student student) throws SQLException;

    /**
     * Deletes a student by their ID.  Cascading deletes will remove
     * associated registrations.
     *
     * @param studentId the student's unique ID
     * @return {@code true} if a row was deleted
     */
    boolean deleteStudent(String studentId) throws SQLException;

    /**
     * Retrieves a single student by ID.
     *
     * @param studentId the student's unique ID
     * @return the {@link Student} or {@code null} if not found
     */
    Student getStudentById(String studentId) throws SQLException;

    /**
     * Returns every student in the database, ordered by ID.
     */
    List<Student> getAllStudents() throws SQLException;

    /**
     * Searches for students whose ID contains the given query string
     * (case-insensitive partial match).
     *
     * @param query the search term
     * @return matching students
     */
    List<Student> searchStudentById(String query) throws SQLException;
}
