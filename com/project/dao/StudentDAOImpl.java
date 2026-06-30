package com.project.dao;

import com.project.database.DBConnection;
import com.project.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite-backed implementation of {@link StudentDAO}.
 * Uses a shared {@link Connection} obtained from {@link DBConnection} and
 * {@link PreparedStatement} for every query to prevent SQL injection.
 */
public class StudentDAOImpl implements StudentDAO {

    // ───────────────────────── SQL Constants ─────────────────────────

    private static final String INSERT_SQL =
        "INSERT INTO students (student_id, student_name, department, semester) VALUES (?, ?, ?, ?)";

    private static final String UPDATE_SQL =
        "UPDATE students SET student_name = ?, department = ?, semester = ? WHERE student_id = ?";

    private static final String DELETE_SQL =
        "DELETE FROM students WHERE student_id = ?";

    private static final String SELECT_BY_ID_SQL =
        "SELECT student_id, student_name, department, semester FROM students WHERE student_id = ?";

    private static final String SELECT_ALL_SQL =
        "SELECT student_id, student_name, department, semester FROM students ORDER BY student_id";

    private static final String SEARCH_BY_ID_SQL =
        "SELECT student_id, student_name, department, semester FROM students "
        + "WHERE UPPER(student_id) LIKE UPPER(?) ORDER BY student_id";

    // ───────────────────────── Helper ─────────────────────────

    /** Obtains the shared SQLite connection. */
    private Connection getConnection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    /** Maps a single result-set row to a {@link Student} object. */
    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
            rs.getString("student_id"),
            rs.getString("student_name"),
            rs.getString("department"),
            rs.getString("semester")
        );
    }

    // ───────────────────────── CRUD Operations ─────────────────────────

    @Override
    public void addStudent(Student student) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(INSERT_SQL)) {
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getStudentName());
            ps.setString(3, student.getDepartment());
            ps.setString(4, student.getSemester());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean updateStudent(Student student) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(UPDATE_SQL)) {
            ps.setString(1, student.getStudentName());
            ps.setString(2, student.getDepartment());
            ps.setString(3, student.getSemester());
            ps.setString(4, student.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteStudent(String studentId) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(DELETE_SQL)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Student getStudentById(String studentId) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<Student> getAllStudents() throws SQLException {
        List<Student> students = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
        }
        return students;
    }

    @Override
    public List<Student> searchStudentById(String query) throws SQLException {
        List<Student> students = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SEARCH_BY_ID_SQL)) {
            ps.setString(1, "%" + query + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
        }
        return students;
    }
}
