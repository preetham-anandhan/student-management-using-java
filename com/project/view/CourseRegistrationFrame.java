package com.project.view;

import com.project.dao.*;
import com.project.model.Course;
import com.project.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

/**
 * Main GUI frame for the Course Registration System.
 * <p>
 * Uses a {@link JTabbedPane} with four tabs:
 * <ol>
 *   <li><b>Student Registration</b> – add / update / delete students</li>
 *   <li><b>Course Management</b>   – view courses, register / drop</li>
 *   <li><b>Registered Courses</b>  – view a student's registrations & credits</li>
 *   <li><b>Search</b>              – search students / courses by ID</li>
 * </ol>
 */
public class CourseRegistrationFrame extends JFrame {

    // ───────────────────────── Colour Palette (Clean Light Theme) ─────────────────────────

    private static final Color BG_DARK       = new Color(241, 245, 249); // Slate 100
    private static final Color BG_PANEL      = new Color(255, 255, 255); // White
    private static final Color BG_FIELD      = new Color(248, 250, 252); // Slate 50 (light contrast for fields)
    private static final Color ACCENT        = new Color(37, 99, 235);   // Blue 600
    private static final Color ACCENT_HOVER  = new Color(29, 78, 216);   // Blue 700
    private static final Color TEXT_PRIMARY   = new Color(15, 23, 42);   // Slate 900
    private static final Color TEXT_SECONDARY = new Color(71, 85, 105);  // Slate 600
    private static final Color SUCCESS_GREEN  = new Color(22, 163, 74);   // Green 600
    private static final Color ERROR_RED      = new Color(220, 38, 38);   // Red 600
    private static final Color TABLE_ROW_ALT  = new Color(241, 245, 249); // Slate 100
    private static final Color TABLE_HEADER   = new Color(226, 232, 240); // Slate 200
    private static final Color BORDER_COLOR   = new Color(148, 163, 184); // Slate 400 (much darker, visible border)

    // ───────────────────────── Fonts ─────────────────────────

    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_FIELD  = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TABLE  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_TAB    = new Font("Segoe UI", Font.BOLD, 14);

    // ───────────────────────── DAOs ─────────────────────────

    private final StudentDAO      studentDAO      = new StudentDAOImpl();
    private final CourseDAO        courseDAO        = new CourseDAOImpl();
    private final RegistrationDAO registrationDAO = new RegistrationDAOImpl();

    // ───────────────────────── Tab 1: Student Registration ─────────────────────────

    private final JTextField txtStudentId   = createStyledField(12);
    private final JTextField txtStudentName = createStyledField(18);
    private final JComboBox<String> cbDepartment = createStyledCombo(
        new String[]{"CSE", "ECE", "EEE", "MECH", "CIVIL", "IT", "AIDS", "AIML"});
    private final JComboBox<String> cbSemester = createStyledCombo(
        new String[]{"1", "2", "3", "4", "5", "6", "7", "8"});
    private final DefaultTableModel studentTableModel =
        new DefaultTableModel(new String[]{"Student ID", "Name", "Department", "Semester"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable studentTable = createStyledTable(studentTableModel);

    // ───────────────────────── Tab 2: Course Management ─────────────────────────

    private final DefaultTableModel courseTableModel =
        new DefaultTableModel(new String[]{"Course ID", "Course Name", "Credits", "Faculty"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable courseTable = createStyledTable(courseTableModel);
    private final JTextField txtRegStudentId = createStyledField(12);
    private final JTextField txtRegCourseId  = createStyledField(12);

    // ───────────────────────── Tab 3: Registered Courses ─────────────────────────

    private final DefaultTableModel regCoursesTableModel =
        new DefaultTableModel(new String[]{"Course ID", "Course Name", "Credits", "Faculty"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable regCoursesTable = createStyledTable(regCoursesTableModel);
    private final JTextField txtViewStudentId = createStyledField(12);
    private final JLabel lblTotalCredits = new JLabel("Total Credits: 0 / 25");

    // ───────────────────────── Tab 4: Search ─────────────────────────

    private final JTextField txtSearchQuery = createStyledField(18);
    private final JComboBox<String> cbSearchType = createStyledCombo(
        new String[]{"Student ID", "Course ID"});
    private final DefaultTableModel searchTableModel =
        new DefaultTableModel(new String[]{"ID", "Name", "Detail 1", "Detail 2"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    private final JTable searchTable = createStyledTable(searchTableModel);

    // ═══════════════════════════════════════════════════════════════════
    //  CONSTRUCTOR
    // ═══════════════════════════════════════════════════════════════════

    public CourseRegistrationFrame() {
        super("Course Registration System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 680);
        setMinimumSize(new Dimension(800, 600));
        getContentPane().setBackground(BG_DARK);

        // Apply input restrictions to prevent wrong data entry
        applyAlphanumericFilter(txtStudentId);
        applyLettersOnlyFilter(txtStudentName);
        applyAlphanumericFilter(txtRegStudentId);
        applyAlphanumericFilter(txtRegCourseId);
        applyAlphanumericFilter(txtViewStudentId);
        applyAlphanumericSpaceFilter(txtSearchQuery);

        // Build the tabbed pane
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT_TAB);
        tabs.setBackground(BG_DARK);
        tabs.setForeground(TEXT_PRIMARY);

        tabs.addTab("📋 Student Registration", buildStudentPanel());
        tabs.addTab("📚 Course Management",    buildCoursePanel());
        tabs.addTab("✅ Registered Courses",   buildRegisteredPanel());
        tabs.addTab("🔍 Search",               buildSearchPanel());

        // Header label
        JLabel header = new JLabel("  Course Registration System", SwingConstants.LEFT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(ACCENT);
        header.setOpaque(true);
        header.setBackground(BG_DARK);
        header.setBorder(new EmptyBorder(12, 16, 8, 16));

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        // Load initial data
        loadStudentTable();
        loadCourseTable();

        setLocationRelativeTo(null);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  TAB 1 — STUDENT REGISTRATION
    // ═══════════════════════════════════════════════════════════════════

    private JPanel buildStudentPanel() {
        JPanel panel = createDarkPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // ── Form ──
        JPanel form = createDarkPanel(new GridBagLayout());
        form.setBorder(createStyledBorder("Student Details"));
        GridBagConstraints gc = defaultGbc();

        addFormRow(form, gc, 0, "Student ID:",  txtStudentId);
        addFormRow(form, gc, 1, "Name:",        txtStudentName);
        addFormRow(form, gc, 2, "Department:",  cbDepartment);
        addFormRow(form, gc, 3, "Semester:",    cbSemester);

        // ── Buttons ──
        JPanel buttons = createDarkPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnAdd    = createStyledButton("Add Student",    ACCENT);
        JButton btnUpdate = createStyledButton("Update Student", new Color(245, 158, 11));
        JButton btnDelete = createStyledButton("Delete Student", ERROR_RED);
        JButton btnClear  = createStyledButton("Clear",          TEXT_SECONDARY);
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        btnAdd.addActionListener(this::onAddStudent);
        btnUpdate.addActionListener(this::onUpdateStudent);
        btnDelete.addActionListener(this::onDeleteStudent);
        btnClear.addActionListener(e -> clearStudentForm());

        JPanel top = createDarkPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        // ── Table ──
        JScrollPane scroll = createStyledScrollPane(studentTable);
        scroll.setBorder(createStyledBorder("All Students"));

        // Click-to-fill
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() >= 0) {
                int row = studentTable.getSelectedRow();
                txtStudentId.setText(studentTableModel.getValueAt(row, 0).toString());
                txtStudentName.setText(studentTableModel.getValueAt(row, 1).toString());
                cbDepartment.setSelectedItem(studentTableModel.getValueAt(row, 2).toString());
                cbSemester.setSelectedItem(studentTableModel.getValueAt(row, 3).toString());
            }
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── Student Handlers ──

    private void onAddStudent(ActionEvent e) {
        String id   = txtStudentId.getText().trim();
        String name = txtStudentName.getText().trim();
        String dept = (String) cbDepartment.getSelectedItem();
        String sem  = (String) cbSemester.getSelectedItem();

        if (id.isEmpty() || name.isEmpty()) {
            showError("Student ID and Name are required.");
            return;
        }
        
        // Input Validation: Ensure ID is alphanumeric and Name contains only letters/spaces
        if (!id.matches("^[a-zA-Z0-9]+$")) {
            showError("Student ID must be alphanumeric (no special characters).");
            return;
        }
        if (!name.matches("^[a-zA-Z\\s]+$")) {
            showError("Student Name can only contain letters and spaces.");
            return;
        }
        try {
            if (studentDAO.getStudentById(id) != null) {
                showError("Student ID '" + id + "' already exists.");
                return;
            }
            studentDAO.addStudent(new Student(id, name, dept, sem));
            loadStudentTable();
            clearStudentForm();
            showSuccess("Student '" + id + "' added successfully!");
        } catch (SQLException ex) {
            showError("Error adding student: " + ex.getMessage());
        }
    }

    private void onUpdateStudent(ActionEvent e) {
        String id   = txtStudentId.getText().trim();
        String name = txtStudentName.getText().trim();
        String dept = (String) cbDepartment.getSelectedItem();
        String sem  = (String) cbSemester.getSelectedItem();

        if (id.isEmpty() || name.isEmpty()) {
            showError("Student ID and Name are required.");
            return;
        }
        
        // Input Validation: Ensure Name contains only letters/spaces
        if (!name.matches("^[a-zA-Z\\s]+$")) {
            showError("Student Name can only contain letters and spaces.");
            return;
        }
        try {
            boolean updated = studentDAO.updateStudent(new Student(id, name, dept, sem));
            if (updated) {
                loadStudentTable();
                clearStudentForm();
                showSuccess("Student '" + id + "' updated successfully!");
            } else {
                showError("Student ID '" + id + "' not found.");
            }
        } catch (SQLException ex) {
            showError("Error updating student: " + ex.getMessage());
        }
    }

    private void onDeleteStudent(ActionEvent e) {
        String id = txtStudentId.getText().trim();
        if (id.isEmpty()) {
            showError("Enter a Student ID to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete student '" + id + "' and all registrations?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = studentDAO.deleteStudent(id);
            if (deleted) {
                loadStudentTable();
                clearStudentForm();
                showSuccess("Student '" + id + "' deleted.");
            } else {
                showError("Student ID '" + id + "' not found.");
            }
        } catch (SQLException ex) {
            showError("Error deleting student: " + ex.getMessage());
        }
    }

    private void clearStudentForm() {
        txtStudentId.setText("");
        txtStudentName.setText("");
        cbDepartment.setSelectedIndex(0);
        cbSemester.setSelectedIndex(0);
        studentTable.clearSelection();
    }

    private void loadStudentTable() {
        try {
            List<Student> students = studentDAO.getAllStudents();
            studentTableModel.setRowCount(0);
            for (Student s : students) {
                studentTableModel.addRow(new Object[]{
                    s.getStudentId(), s.getStudentName(), s.getDepartment(), s.getSemester()
                });
            }
        } catch (SQLException ex) {
            showError("Error loading students: " + ex.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  TAB 2 — COURSE MANAGEMENT
    // ═══════════════════════════════════════════════════════════════════

    private JPanel buildCoursePanel() {
        JPanel panel = createDarkPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // ── Available Courses Table ──
        JScrollPane scroll = createStyledScrollPane(courseTable);
        scroll.setBorder(createStyledBorder("Available Courses"));

        // ── Registration Form ──
        JPanel regForm = createDarkPanel(new GridBagLayout());
        regForm.setBorder(createStyledBorder("Register / Drop a Course"));
        GridBagConstraints gc = defaultGbc();

        addFormRow(regForm, gc, 0, "Student ID:", txtRegStudentId);
        addFormRow(regForm, gc, 1, "Course ID:",  txtRegCourseId);

        JPanel regButtons = createDarkPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JButton btnRegister = createStyledButton("Register Course", SUCCESS_GREEN);
        JButton btnDrop     = createStyledButton("Drop Course",     ERROR_RED);
        regButtons.add(btnRegister);
        regButtons.add(btnDrop);

        btnRegister.addActionListener(this::onRegisterCourse);
        btnDrop.addActionListener(this::onDropCourse);

        // Auto-fill Course ID from table click
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && courseTable.getSelectedRow() >= 0) {
                txtRegCourseId.setText(
                    courseTableModel.getValueAt(courseTable.getSelectedRow(), 0).toString());
            }
        });

        JPanel bottom = createDarkPanel(new BorderLayout());
        bottom.add(regForm, BorderLayout.CENTER);
        bottom.add(regButtons, BorderLayout.SOUTH);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void onRegisterCourse(ActionEvent e) {
        String studentId = txtRegStudentId.getText().trim();
        String courseId  = txtRegCourseId.getText().trim();
        if (studentId.isEmpty() || courseId.isEmpty()) {
            showError("Both Student ID and Course ID are required.");
            return;
        }
        
        // Input Validation: Check for valid alphanumeric format
        if (!studentId.matches("^[a-zA-Z0-9]+$") || !courseId.matches("^[a-zA-Z0-9]+$")) {
            showError("IDs must be alphanumeric.");
            return;
        }
        try {
            // Verify student exists
            if (studentDAO.getStudentById(studentId) == null) {
                showError("Student ID '" + studentId + "' not found. Register the student first.");
                return;
            }
            // Verify course exists
            if (courseDAO.getCourseById(courseId) == null) {
                showError("Course ID '" + courseId + "' not found.");
                return;
            }
            registrationDAO.registerCourse(studentId, courseId);
            showSuccess("Successfully registered " + studentId + " for " + courseId + "!");
        } catch (SQLException ex) {
            showError(ex.getMessage());
        }
    }

    private void onDropCourse(ActionEvent e) {
        String studentId = txtRegStudentId.getText().trim();
        String courseId  = txtRegCourseId.getText().trim();
        if (studentId.isEmpty() || courseId.isEmpty()) {
            showError("Both Student ID and Course ID are required.");
            return;
        }
        
        // Input Validation
        if (!studentId.matches("^[a-zA-Z0-9]+$") || !courseId.matches("^[a-zA-Z0-9]+$")) {
            showError("IDs must be alphanumeric.");
            return;
        }
        try {
            boolean dropped = registrationDAO.dropCourse(studentId, courseId);
            if (dropped) {
                showSuccess("Dropped course " + courseId + " for student " + studentId + ".");
            } else {
                showError("Registration not found for " + studentId + " / " + courseId + ".");
            }
        } catch (SQLException ex) {
            showError("Error dropping course: " + ex.getMessage());
        }
    }

    private void loadCourseTable() {
        try {
            List<Course> courses = courseDAO.getAllCourses();
            courseTableModel.setRowCount(0);
            for (Course c : courses) {
                courseTableModel.addRow(new Object[]{
                    c.getCourseId(), c.getCourseName(), c.getCredits(), c.getFaculty()
                });
            }
        } catch (SQLException ex) {
            showError("Error loading courses: " + ex.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  TAB 3 — REGISTERED COURSES
    // ═══════════════════════════════════════════════════════════════════

    private JPanel buildRegisteredPanel() {
        JPanel panel = createDarkPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // ── Lookup Form ──
        JPanel lookup = createDarkPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        lookup.setBorder(createStyledBorder("View Registered Courses"));
        JLabel lbl = new JLabel("Student ID:");
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_PRIMARY);
        lookup.add(lbl);
        lookup.add(txtViewStudentId);
        JButton btnView = createStyledButton("View Courses", ACCENT);
        lookup.add(btnView);

        // ── Credits label ──
        lblTotalCredits.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTotalCredits.setForeground(ACCENT);
        lblTotalCredits.setBorder(new EmptyBorder(4, 12, 4, 12));
        lookup.add(Box.createHorizontalStrut(20));
        lookup.add(lblTotalCredits);

        // ── Table ──
        JScrollPane scroll = createStyledScrollPane(regCoursesTable);
        scroll.setBorder(createStyledBorder("Courses Registered by Student"));

        btnView.addActionListener(e -> onViewRegistered());

        panel.add(lookup, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void onViewRegistered() {
        String studentId = txtViewStudentId.getText().trim();
        if (studentId.isEmpty()) {
            showError("Enter a Student ID to view registrations.");
            return;
        }
        try {
            if (studentDAO.getStudentById(studentId) == null) {
                showError("Student ID '" + studentId + "' not found.");
                return;
            }
            List<Course> courses = registrationDAO.getRegisteredCourses(studentId);
            int totalCredits = registrationDAO.getTotalCredits(studentId);

            regCoursesTableModel.setRowCount(0);
            for (Course c : courses) {
                regCoursesTableModel.addRow(new Object[]{
                    c.getCourseId(), c.getCourseName(), c.getCredits(), c.getFaculty()
                });
            }
            lblTotalCredits.setText("Total Credits: " + totalCredits + " / 25");
            if (totalCredits >= 25) {
                lblTotalCredits.setForeground(ERROR_RED);
            } else if (totalCredits >= 20) {
                lblTotalCredits.setForeground(new Color(245, 158, 11)); // warning amber
            } else {
                lblTotalCredits.setForeground(SUCCESS_GREEN);
            }
        } catch (SQLException ex) {
            showError("Error loading registrations: " + ex.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  TAB 4 — SEARCH
    // ═══════════════════════════════════════════════════════════════════

    private JPanel buildSearchPanel() {
        JPanel panel = createDarkPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // ── Search Form ──
        JPanel searchForm = createDarkPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        searchForm.setBorder(createStyledBorder("Search"));

        JLabel lblType = new JLabel("Search By:");
        lblType.setFont(FONT_LABEL);
        lblType.setForeground(TEXT_PRIMARY);
        searchForm.add(lblType);
        searchForm.add(cbSearchType);

        JLabel lblQuery = new JLabel("Query:");
        lblQuery.setFont(FONT_LABEL);
        lblQuery.setForeground(TEXT_PRIMARY);
        searchForm.add(lblQuery);
        searchForm.add(txtSearchQuery);

        JButton btnSearch = createStyledButton("Search", ACCENT);
        searchForm.add(btnSearch);

        // ── Table ──
        JScrollPane scroll = createStyledScrollPane(searchTable);
        scroll.setBorder(createStyledBorder("Search Results"));

        btnSearch.addActionListener(this::onSearch);

        // Update column headers based on search type
        cbSearchType.addActionListener(e -> {
            String type = (String) cbSearchType.getSelectedItem();
            if ("Student ID".equals(type)) {
                searchTableModel.setColumnIdentifiers(
                    new String[]{"Student ID", "Name", "Department", "Semester"});
            } else {
                searchTableModel.setColumnIdentifiers(
                    new String[]{"Course ID", "Course Name", "Credits", "Faculty"});
            }
            searchTableModel.setRowCount(0);
        });

        panel.add(searchForm, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void onSearch(ActionEvent e) {
        String query = txtSearchQuery.getText().trim();
        if (query.isEmpty()) {
            showError("Enter a search query.");
            return;
        }
        
        // Input Validation: Prevent dangerous characters in search (basic injection prevention)
        if (!query.matches("^[a-zA-Z0-9\\s]+$")) {
            showError("Search query contains invalid characters.");
            return;
        }
        String searchType = (String) cbSearchType.getSelectedItem();
        searchTableModel.setRowCount(0);

        try {
            if ("Student ID".equals(searchType)) {
                searchTableModel.setColumnIdentifiers(
                    new String[]{"Student ID", "Name", "Department", "Semester"});
                List<Student> results = studentDAO.searchStudentById(query);
                if (results.isEmpty()) {
                    showInfo("No students found matching '" + query + "'.");
                }
                for (Student s : results) {
                    searchTableModel.addRow(new Object[]{
                        s.getStudentId(), s.getStudentName(), s.getDepartment(), s.getSemester()
                    });
                }
            } else {
                searchTableModel.setColumnIdentifiers(
                    new String[]{"Course ID", "Course Name", "Credits", "Faculty"});
                List<Course> results = courseDAO.searchCourseById(query);
                if (results.isEmpty()) {
                    showInfo("No courses found matching '" + query + "'.");
                }
                for (Course c : results) {
                    searchTableModel.addRow(new Object[]{
                        c.getCourseId(), c.getCourseName(), c.getCredits(), c.getFaculty()
                    });
                }
            }
        } catch (SQLException ex) {
            showError("Search error: " + ex.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    //  UI FACTORY HELPERS — Styled Components
    // ═══════════════════════════════════════════════════════════════════

    /** Creates a dark-themed JPanel with the given layout. */
    private JPanel createDarkPanel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(BG_DARK);
        return p;
    }

    /** Creates a styled JTextField with dark background and light text. */
    private static JTextField createStyledField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_FIELD);
        field.setBackground(BG_FIELD);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        return field;
    }

    /** Creates a styled JComboBox with dark background. */
    private static JComboBox<String> createStyledCombo(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(FONT_FIELD);
        combo.setBackground(BG_FIELD);
        combo.setForeground(TEXT_PRIMARY);
        return combo;
    }

    /** Creates a styled button with the given accent colour. */
    private JButton createStyledButton(String text, Color accentColor) {
        JButton btn = new JButton(text);
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBackground(accentColor);
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor.darker(), 1),
            BorderFactory.createEmptyBorder(8, 18, 8, 18)));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(accentColor.darker());
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(accentColor);
            }
        });
        return btn;
    }

    /** Creates a styled JTable with alternating row colours and dark theme. */
    private static JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer,
                                             int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? BG_PANEL : TABLE_ROW_ALT);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(ACCENT);
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        };
        table.setFont(FONT_TABLE);
        table.setBackground(BG_PANEL);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(28);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_TITLE);
        header.setBackground(TABLE_HEADER);
        header.setForeground(TEXT_PRIMARY);
        header.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        ((DefaultTableCellRenderer) header.getDefaultRenderer())
            .setHorizontalAlignment(SwingConstants.LEFT);

        return table;
    }

    /** Wraps a table in a styled JScrollPane. */
    private JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(BG_PANEL);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        return sp;
    }

    /** Creates a TitledBorder with the dark theme colours. */
    private TitledBorder createStyledBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COLOR), title);
        border.setTitleColor(ACCENT);
        border.setTitleFont(FONT_TITLE);
        return border;
    }

    /** Returns default GridBagConstraints for form layouts. */
    private GridBagConstraints defaultGbc() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        return gc;
    }

    /** Adds a label + component row to a GridBagLayout form. */
    private void addFormRow(JPanel form, GridBagConstraints gc,
                            int row, String labelText, JComponent comp) {
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        JLabel label = new JLabel(labelText);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_PRIMARY);
        form.add(label, gc);

        gc.gridx = 1;
        gc.weightx = 1.0;
        form.add(comp, gc);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  MESSAGE DIALOGS
    // ═══════════════════════════════════════════════════════════════════

    private void showSuccess(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    // ═══════════════════════════════════════════════════════════════════
    //  INPUT FILTERS
    // ═══════════════════════════════════════════════════════════════════

    private void applyLettersOnlyFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) return;
                if (string.matches("^[a-zA-Z\\s]+$")) super.insertString(fb, offset, string, attr);
                else Toolkit.getDefaultToolkit().beep();
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) return;
                if (text.matches("^[a-zA-Z\\s]*$")) super.replace(fb, offset, length, text, attrs);
                else Toolkit.getDefaultToolkit().beep();
            }
        });
    }

    private void applyAlphanumericFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) return;
                if (string.matches("^[a-zA-Z0-9]+$")) super.insertString(fb, offset, string, attr);
                else Toolkit.getDefaultToolkit().beep();
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) return;
                if (text.matches("^[a-zA-Z0-9]*$")) super.replace(fb, offset, length, text, attrs);
                else Toolkit.getDefaultToolkit().beep();
            }
        });
    }

    private void applyAlphanumericSpaceFilter(JTextField field) {
        ((AbstractDocument) field.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
                if (string == null) return;
                if (string.matches("^[a-zA-Z0-9\\s]+$")) super.insertString(fb, offset, string, attr);
                else Toolkit.getDefaultToolkit().beep();
            }
            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
                if (text == null) return;
                if (text.matches("^[a-zA-Z0-9\\s]*$")) super.replace(fb, offset, length, text, attrs);
                else Toolkit.getDefaultToolkit().beep();
            }
        });
    }
}
