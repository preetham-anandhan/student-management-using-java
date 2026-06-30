package com.project.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Singleton database connection manager for SQLite.
 * <p>
 * The SQLite database file ({@code course_registration.db}) is created
 * automatically in the project root directory.  All tables and sample data
 * are initialised on first use, so there is nothing to install or configure.
 * </p>
 */
public class DBConnection {

    /** SQLite JDBC URL — the .db file lives next to the compiled classes. */
    private static final String URL = "jdbc:sqlite:course_registration.db";

    /** Singleton instance */
    private static DBConnection instance;

    /** The underlying JDBC connection (kept open for the lifetime of the app). */
    private Connection connection;

    // ───────────────────────── Constructor ─────────────────────────

    /**
     * Private constructor — loads the SQLite JDBC driver, opens the connection,
     * enables foreign-key support, and creates schema + sample data.
     */
    private DBConnection() throws SQLException {
        try {
            // Load the SQLite JDBC driver (bundled in sqlite-jdbc JAR)
            Class.forName("org.sqlite.JDBC");
            this.connection = DriverManager.getConnection(URL);

            // SQLite requires an explicit pragma to enforce foreign keys
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON");
            }

            // Create tables and seed sample data on first run
            initializeDatabase();

        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                "SQLite JDBC Driver not found. Make sure sqlite-jdbc JAR is in the classpath.", ex);
        }
    }

    // ───────────────────────── Singleton Access ─────────────────────────

    /**
     * Returns the singleton {@code DBConnection} instance, creating it if
     * necessary or if the previous connection was closed.
     */
    public static synchronized DBConnection getInstance() throws SQLException {
        if (instance == null || instance.getConnection().isClosed()) {
            instance = new DBConnection();
        }
        return instance;
    }

    /** Returns the raw JDBC {@link Connection}. */
    public Connection getConnection() {
        return connection;
    }

    // ───────────────────────── Schema Initialisation ─────────────────────────

    /**
     * Creates all required tables (if they don't already exist) and inserts
     * sample course data when the courses table is empty.
     */
    private void initializeDatabase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {

            // ── Students table ──
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS students ("
                + "  student_id   TEXT PRIMARY KEY,"
                + "  student_name TEXT NOT NULL,"
                + "  department   TEXT NOT NULL,"
                + "  semester     TEXT NOT NULL"
                + ")"
            );

            // ── Courses table ──
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS courses ("
                + "  course_id   TEXT PRIMARY KEY,"
                + "  course_name TEXT NOT NULL,"
                + "  credits     INTEGER NOT NULL,"
                + "  faculty     TEXT NOT NULL"
                + ")"
            );

            // ── Registrations table (many-to-many join with FK constraints) ──
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS registrations ("
                + "  id          INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "  student_id  TEXT NOT NULL,"
                + "  course_id   TEXT NOT NULL,"
                + "  FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE,"
                + "  FOREIGN KEY (course_id)  REFERENCES courses(course_id)  ON DELETE CASCADE,"
                + "  UNIQUE (student_id, course_id)"
                + ")"
            );

            // ── Insert sample courses if the table is empty ──
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM courses");
            if (rs.next() && rs.getInt(1) == 0) {
                insertSampleCourses(stmt);
            }
            rs.close();
        }
    }

    /**
     * Inserts a set of pre-defined courses so the application has data to
     * display immediately after a fresh install.
     */
    private void insertSampleCourses(Statement stmt) throws SQLException {
        String[] inserts = {
            "INSERT INTO courses VALUES ('CS101', 'Java Programming',            4, 'Dr. Sharma')",
            "INSERT INTO courses VALUES ('CS102', 'Object-Oriented Programming', 4, 'Prof. Gupta')",
            "INSERT INTO courses VALUES ('CS103', 'Database Management Systems', 3, 'Dr. Patel')",
            "INSERT INTO courses VALUES ('CS104', 'Operating Systems',           4, 'Prof. Mehta')",
            "INSERT INTO courses VALUES ('CS105', 'Data Structures',             3, 'Dr. Reddy')",
            "INSERT INTO courses VALUES ('CS106', 'Computer Networks',           3, 'Prof. Iyer')",
            "INSERT INTO courses VALUES ('CS107', 'Software Engineering',        3, 'Dr. Singh')",
            "INSERT INTO courses VALUES ('CS108', 'Web Technologies',            4, 'Prof. Kumar')",
            "INSERT INTO courses VALUES ('MA101', 'Engineering Mathematics',     4, 'Dr. Joshi')",
            "INSERT INTO courses VALUES ('EC101', 'Digital Electronics',         3, 'Prof. Nair')",
        };

        for (String sql : inserts) {
            stmt.executeUpdate(sql);
        }
    }
}
