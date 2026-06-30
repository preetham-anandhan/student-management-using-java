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
 * SQLite-backed implementation of {@link RegistrationDAO}.
 * <p>
 * Business rules enforced here:
 * <ul>
 *   <li>A student cannot register for the same course twice (UNIQUE constraint
 *       + explicit check).</li>
 *   <li>Total registered credits cannot exceed {@value #MAX_CREDITS}.</li>
 * </ul>
 */
public class RegistrationDAOImpl implements RegistrationDAO {

    /** Maximum number of credits a student is allowed to register for. */
    public static final int MAX_CREDITS = 25;

    // ───────────────────────── SQL Constants ─────────────────────────

    private static final String INSERT_SQL =
        "INSERT INTO registrations (student_id, course_id) VALUES (?, ?)";

    private static final String DELETE_SQL =
        "DELETE FROM registrations WHERE student_id = ? AND course_id = ?";

    /**
     * Joins registrations with courses so we can return full Course objects
     * (not just IDs).
     */
    private static final String SELECT_COURSES_SQL =
        "SELECT c.course_id, c.course_name, c.credits, c.faculty "
        + "FROM registrations r "
        + "JOIN courses c ON r.course_id = c.course_id "
        + "WHERE r.student_id = ? "
        + "ORDER BY c.course_id";

    private static final String TOTAL_CREDITS_SQL =
        "SELECT COALESCE(SUM(c.credits), 0) AS total "
        + "FROM registrations r "
        + "JOIN courses c ON r.course_id = c.course_id "
        + "WHERE r.student_id = ?";

    private static final String CHECK_DUPLICATE_SQL =
        "SELECT COUNT(*) FROM registrations WHERE student_id = ? AND course_id = ?";

    // ───────────────────────── Helper ─────────────────────────

    private Connection getConnection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    // ───────────────────────── Operations ─────────────────────────

    @Override
    public void registerCourse(String studentId, String courseId) throws SQLException {
        // 1. Check for duplicate registration
        if (isAlreadyRegistered(studentId, courseId)) {
            throw new SQLException("Student " + studentId
                + " is already registered for course " + courseId + ".");
        }

        // 2. Check credit limit — look up the course's credits first
        int currentCredits = getTotalCredits(studentId);
        int courseCredits = getCourseCredits(courseId);

        if (currentCredits + courseCredits > MAX_CREDITS) {
            throw new SQLException(
                "Cannot register: total credits would be "
                + (currentCredits + courseCredits)
                + ", which exceeds the maximum of " + MAX_CREDITS + ".");
        }

        // 3. Insert registration
        try (PreparedStatement ps = getConnection().prepareStatement(INSERT_SQL)) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean dropCourse(String studentId, String courseId) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(DELETE_SQL)) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Course> getRegisteredCourses(String studentId) throws SQLException {
        List<Course> courses = new ArrayList<>();
        try (PreparedStatement ps = getConnection().prepareStatement(SELECT_COURSES_SQL)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    courses.add(new Course(
                        rs.getString("course_id"),
                        rs.getString("course_name"),
                        rs.getInt("credits"),
                        rs.getString("faculty")
                    ));
                }
            }
        }
        return courses;
    }

    @Override
    public int getTotalCredits(String studentId) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(TOTAL_CREDITS_SQL)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        }
    }

    @Override
    public boolean isAlreadyRegistered(String studentId, String courseId) throws SQLException {
        try (PreparedStatement ps = getConnection().prepareStatement(CHECK_DUPLICATE_SQL)) {
            ps.setString(1, studentId);
            ps.setString(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // ───────────────────────── Private Helpers ─────────────────────────

    /**
     * Looks up the credit value of a single course.
     *
     * @throws SQLException if the course is not found or a DB error occurs
     */
    private int getCourseCredits(String courseId) throws SQLException {
        String sql = "SELECT credits FROM courses WHERE course_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("credits");
                }
                throw new SQLException("Course " + courseId + " not found.");
            }
        }
    }
}
