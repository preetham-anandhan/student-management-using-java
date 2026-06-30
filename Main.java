import com.project.database.DBConnection;
import com.project.view.CourseRegistrationFrame;

import javax.swing.*;

/**
 * Entry point for the Course Registration System.
 * <p>
 * Initialises the SQLite database (creating tables and sample data on first
 * run) and then launches the Swing GUI on the Event Dispatch Thread.
 * </p>
 */
public class Main {

    public static void main(String[] args) {
        // 1. Initialise database connection & schema
        try {
            DBConnection.getInstance();
            System.out.println("Database connected successfully (SQLite).");
        } catch (Exception ex) {
            System.err.println("FATAL: Could not initialise database — " + ex.getMessage());
            JOptionPane.showMessageDialog(null,
                "Failed to connect to database:\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // 2. Launch GUI on the Swing Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look-and-feel for a native feel on Windows
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing look-and-feel
            }

            CourseRegistrationFrame frame = new CourseRegistrationFrame();
            frame.setVisible(true);
        });
    }
}
