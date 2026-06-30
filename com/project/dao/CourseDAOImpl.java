package com.project.dao;

import com.project.database.DBConnection;
import com.project.model.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * SQLite-backed implementation of {@link CourseDAO}.
 */
public class CourseDAOImpl implements CourseDAO {

    // ───────────────────────── SQL Constants ─────────────────────────

    private static final String SELECT_ALL_SQL =
        "SELECT course_id, course_name, credits, faculty FROM courses ORDER BY course_id";

    private static final String SELECT_BY_ID_SQL =
        "SELECT course_id, course_name, credits, faculty FROM courses WHERE course_id = ?";

    private static final String INSERT_SQL =
        "INSERT INTO courses (course_id, course_name, credits, faculty) VALUES (?, ?, ?, ?)";

    private static final String SEARCH_BY_ID_SQL =
        "SELECT course_id, course_name, credits, faculty FROM courses "
        + "WHERE UPPER(course_id) LIKE UPPER(?) ORDER BY course_id";

    // ───────────────────────── Helper ─────────────────────────

    private Connection getConnection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        return new Course(
            rs.getString("course_id"),
            rs.getString("course_name"),
            rs.getInt("credits"),
            rs.getString("faculty")
        );
    }

    // ───────────────────────── CRUD Operations ─────────────────────────

    @Override
    public List<Course> getAllCourses() throws SQLException {
        List<Course> courses = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(mapRow(rs));
            }
        }
        return courses;
    }

    @Override
    public Course getCourseById(String courseId) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setString(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public void addCourse(Course course) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(INSERT_SQL)) {
            ps.setString(1, course.getCourseId());
            ps.setString(2, course.getCourseName());
            ps.setInt(3, course.getCredits());
            ps.setString(4, course.getFaculty());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Course> searchCourseById(String query) throws SQLException {
        List<Course> courses = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SEARCH_BY_ID_SQL)) {
            ps.setString(1, "%" + query + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    courses.add(mapRow(rs));
                }
            }
        }
        return courses;
    }
}
