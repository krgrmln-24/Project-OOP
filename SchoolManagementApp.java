import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.*;
import java.util.List;
import java.util.regex.Pattern;

public class SchoolManagementApp extends JFrame {

    private static final String APP_TITLE       = "ENSTA — School Management System";
    private static final String SCHOOL_SHORT    = "ENSTA";
    private static final String SCHOOL_SUBTITLE = "Academic Administration Portal";
    private static final String ADMIN_USERNAME  = "Racim";
    private static final String ADMIN_PASSWORD  = "admin123";

    private static final int WINDOW_WIDTH       = 1100;
    private static final int WINDOW_HEIGHT      = 700;

    private static final Color COLOR_SIDEBAR    = new Color(0x1E293B);
    private static final Color COLOR_PRIMARY    = new Color(0x2563EB);
    private static final Color COLOR_BG         = new Color(0xF1F5F9);
    private static final Color COLOR_CARD       = new Color(0xFFFFFF);
    private static final Color COLOR_BORDER     = new Color(0xCBD5E1);
    private static final Color COLOR_INPUT_BG   = new Color(0xF8FAFC);
    private static final Color COLOR_TEXT_DARK  = new Color(0x0F172A);
    private static final Color COLOR_TEXT_MUTED = new Color(0x64748B);
    private static final Color COLOR_NAV_MUTED  = new Color(0xCBD5E1);
    private static final Color COLOR_SUCCESS    = new Color(0x16A34A);
    private static final Color COLOR_WARNING    = new Color(0xD97706);
    private static final Color COLOR_DANGER     = new Color(0xDC2626);

    private static final double MAX_GRADE       = 20.0;
    private static final double PASSING_GRADE   = 10.0;
    private static final double TD_WEIGHT       = 0.40;
    private static final double EXAM_WEIGHT     = 0.60;

    private static final String[] DEPARTMENTS = {
        "Computer Science (MI)", "Artificial Intelligence", "Cybersecurity",
        "Embedded Systems", "Mathematics"
    };
    private static final String[] STUDY_LEVELS = {
        "MI 1", "MI 2", "L3", "M1", "M2"
    };

    private final List<Student> students = new ArrayList<>();
    private final List<Teacher> teachers = new ArrayList<>();
    private final List<GradeRecord> grades = new ArrayList<>();

    private int studentSeq = 101;
    private int teacherSeq = 201;
    private int gradeSeq   = 301;

    private JPanel mainLayout;
    private JPanel contentArea;
    private JLabel studentCountLbl;
    private JLabel teacherCountLbl;
    private JLabel gradeCountLbl;

    private RoundedButton navStudentsBtn;
    private RoundedButton navTeachersBtn;
    private RoundedButton navGradesBtn;

    public SchoolManagementApp() {
        loadSampleData();
        setTitle(APP_TITLE);
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setMinimumSize(new Dimension(940, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        showLoginView();
        setVisible(true);
    }

    private void loadSampleData() {
        students.add(new Student(nextStudentId(), "Kerrouche Syllia",   "cs.kerrouche@ensta.edu.dz",   "Computer Science (MI)", "MI 2"));
        teachers.add(new Teacher(nextTeacherId(), "Dr. Senhadji",   "senhadji@ensta.edu.dz",   "OOP (Java)",             "Computer Science (MI)"));

        grades.add(new GradeRecord(nextGradeId(), students.get(0), "OOP (Java)",             16.5, 15.0));
    }

    private String nextStudentId() { return "STU-" + (studentSeq++); }
    private String nextTeacherId() { return "TCH-" + (teacherSeq++); }
    private String nextGradeId()   { return "GRD-" + (gradeSeq++);   }

    private void showLoginView() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(COLOR_SIDEBAR);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1),
                new EmptyBorder(32, 36, 32, 36)
        ));
        card.setPreferredSize(new Dimension(390, 390));

        JLabel brandLbl = new JLabel(SCHOOL_SHORT);
        brandLbl.setFont(new Font("SansSerif", Font.BOLD, 28));
        brandLbl.setForeground(COLOR_PRIMARY);
        brandLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLbl = new JLabel(SCHOOL_SUBTITLE);
        subtitleLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitleLbl.setForeground(COLOR_TEXT_MUTED);
        subtitleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLbl = createFieldLabel("Username");
        JTextField userField = createTextField();

        JLabel passLbl = createFieldLabel("Password");
        JPasswordField passField = new JPasswordField();
        styleInput(passField);

        JLabel errorLbl = new JLabel(" ");
        errorLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        errorLbl.setForeground(COLOR_DANGER);
        errorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton loginBtn = createActionButton("Sign In", COLOR_PRIMARY);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hintLbl = new JLabel("Default credentials: " + ADMIN_USERNAME + " / " + ADMIN_PASSWORD);
        hintLbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        hintLbl.setForeground(COLOR_TEXT_MUTED);
        hintLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        Runnable attemptLogin = () -> {
            String u = userField.getText().trim();
            String p = new String(passField.getPassword());
            if (u.equals(ADMIN_USERNAME) && p.equals(ADMIN_PASSWORD)) {
                showDashboardView(u);
            } else {
                errorLbl.setText("Invalid username or password.");
                passField.setText("");
            }
        };

        loginBtn.addActionListener(e -> attemptLogin.run());
        passField.addActionListener(e -> attemptLogin.run());
        userField.addActionListener(e -> passField.requestFocusInWindow());

        card.add(brandLbl);
        card.add(Box.createVerticalStrut(2));
        card.add(subtitleLbl);
        card.add(Box.createVerticalStrut(22));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(userField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passField);
        card.add(Box.createVerticalStrut(10));
        card.add(errorLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(hintLbl);

        root.add(card);
        setContentPane(root);
        revalidate();
        repaint();
        SwingUtilities.invokeLater(userField::requestFocusInWindow);
    }

    private void showDashboardView(String loggedInUser) {
        mainLayout = new JPanel(new BorderLayout());
        mainLayout.setBackground(COLOR_BG);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBackground(COLOR_SIDEBAR);
        sidebar.setBorder(new EmptyBorder(22, 16, 22, 16));

        JLabel logo = new JLabel(SCHOOL_SHORT + " SMS");
        logo.setFont(new Font("SansSerif", Font.BOLD, 22));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userTag = new JLabel("Signed in as: " + loggedInUser);
        userTag.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userTag.setForeground(new Color(0x94A3B8));
        userTag.setAlignmentX(Component.LEFT_ALIGNMENT);

        navStudentsBtn = createNavButton("Students");
        navTeachersBtn = createNavButton("Teachers");
        navGradesBtn   = createNavButton("Grades");

        navStudentsBtn.addActionListener(e -> switchModule("students"));
        navTeachersBtn.addActionListener(e -> switchModule("teachers"));
        navGradesBtn.addActionListener(e -> switchModule("grades"));

        studentCountLbl = createSidebarStatLabel();
        teacherCountLbl = createSidebarStatLabel();
        gradeCountLbl   = createSidebarStatLabel();
        updateSummaryCounts();

        JPanel statsBox = new JPanel();
        statsBox.setLayout(new BoxLayout(statsBox, BoxLayout.Y_AXIS));
        statsBox.setBackground(new Color(0x273449));
        statsBox.setBorder(new EmptyBorder(12, 14, 12, 14));
        statsBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JLabel statsTitle = new JLabel("LIVE OVERVIEW");
        statsTitle.setFont(new Font("SansSerif", Font.BOLD, 10));
        statsTitle.setForeground(new Color(0x94A3B8));
        statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        statsBox.add(statsTitle);
        statsBox.add(Box.createVerticalStrut(6));
        statsBox.add(studentCountLbl);
        statsBox.add(Box.createVerticalStrut(4));
        statsBox.add(teacherCountLbl);
        statsBox.add(Box.createVerticalStrut(4));
        statsBox.add(gradeCountLbl);

        RoundedButton logoutBtn = createActionButton("Logout", COLOR_DANGER);
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> showLoginView());

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(userTag);
        sidebar.add(Box.createVerticalStrut(24));
        sidebar.add(navStudentsBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navTeachersBtn);
        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(navGradesBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(statsBox);
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(logoutBtn);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(COLOR_BG);

        mainLayout.add(sidebar, BorderLayout.WEST);
        mainLayout.add(contentArea, BorderLayout.CENTER);

        setContentPane(mainLayout);
        switchModule("students");
    }

    private void switchModule(String moduleName) {
        setNavActive(navStudentsBtn, moduleName.equals("students"));
        setNavActive(navTeachersBtn, moduleName.equals("teachers"));
        setNavActive(navGradesBtn,   moduleName.equals("grades"));

        contentArea.removeAll();
        switch (moduleName) {
            case "students":
                contentArea.add(buildStudentModule(), BorderLayout.CENTER);
                break;
            case "teachers":
                contentArea.add(buildTeacherModule(), BorderLayout.CENTER);
                break;
            case "grades":
                contentArea.add(buildGradeModule(), BorderLayout.CENTER);
                break;
        }
        contentArea.revalidate();
        contentArea.repaint();
    }

    private void updateSummaryCounts() {
        if (studentCountLbl != null) studentCountLbl.setText("Students: " + students.size());
        if (teacherCountLbl != null) teacherCountLbl.setText("Teachers: " + teachers.size());
        if (gradeCountLbl   != null) gradeCountLbl.setText("Grades: " + grades.size());
    }

    private JPanel buildStudentModule() {
        JPanel page = createPageContainer("Student Registration & Management",
                "Register new students, edit details, or remove records.");

        JTextField nameField  = createTextField();
        JTextField emailField = createTextField();
        JComboBox<String> deptBox  = createComboBox(DEPARTMENTS);
        JComboBox<String> levelBox = createComboBox(STUDY_LEVELS);

        JPanel fieldsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        fieldsRow.setOpaque(false);
        fieldsRow.add(wrapField("Full Name", nameField));
        fieldsRow.add(wrapField("Email", emailField));
        fieldsRow.add(wrapField("Department", deptBox));
        fieldsRow.add(wrapField("Level", levelBox));

        RoundedButton addBtn    = createActionButton("Add Student", COLOR_SUCCESS);
        RoundedButton updateBtn = createActionButton("Update Selected", COLOR_WARNING);
        RoundedButton deleteBtn = createActionButton("Delete Selected", COLOR_DANGER);
        RoundedButton clearBtn  = createActionButton("Clear Form", COLOR_TEXT_MUTED);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnBar.setOpaque(false);
        btnBar.add(addBtn);
        btnBar.add(updateBtn);
        btnBar.add(deleteBtn);
        btnBar.add(clearBtn);

        JPanel formCard = createCardPanel();
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.add(fieldsRow, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);

        String[] cols = {"ID", "Full Name", "Email", "Department", "Level"};
        DefaultTableModel model = createReadOnlyTableModel(cols);
        JTable table = createStyledTable(model);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        Runnable reloadTable = () -> {
            model.setRowCount(0);
            for (Student s : students) {
                model.addRow(new Object[]{s.id, s.fullName, s.email, s.department, s.level});
            }
            updateSummaryCounts();
        };
        reloadTable.run();

        JTextField searchField = createSearchField(sorter);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                Student sel = students.get(modelRow);
                nameField.setText(sel.fullName);
                emailField.setText(sel.email);
                deptBox.setSelectedItem(sel.department);
                levelBox.setSelectedItem(sel.level);
            }
        });

        Runnable clearForm = () -> {
            nameField.setText("");
            emailField.setText("");
            deptBox.setSelectedIndex(0);
            levelBox.setSelectedIndex(0);
            table.clearSelection();
        };

        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String dept = (String) deptBox.getSelectedItem();
            String level = (String) levelBox.getSelectedItem();
            if (name.isEmpty() || email.isEmpty() || dept == null || level == null) {
                showMessage("Please fill in all student fields.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            students.add(new Student(nextStudentId(), name, email, dept, level));
            reloadTable.run();
            clearForm.run();
        });

        updateBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                showMessage("Select a student in the table to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String dept = (String) deptBox.getSelectedItem();
            String level = (String) levelBox.getSelectedItem();
            if (name.isEmpty() || email.isEmpty() || dept == null || level == null) {
                showMessage("Please fill in all student fields.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            Student sel = students.get(modelRow);
            sel.fullName = name;
            sel.email = email;
            sel.department = dept;
            sel.level = level;
            for (GradeRecord gr : grades) {
                if (gr.studentId.equals(sel.id)) {
                    gr.studentName = sel.fullName;
                }
            }
            reloadTable.run();
            clearForm.run();
        });

        deleteBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                showMessage("Select a student in the table to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            Student sel = students.get(modelRow);
            if (confirmDelete("Delete student \"" + sel.fullName + "\" and their grade records?")) {
                grades.removeIf(gr -> gr.studentId.equals(sel.id));
                students.remove(modelRow);
                reloadTable.run();
                clearForm.run();
            }
        });

        clearBtn.addActionListener(e -> clearForm.run());

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.add(wrapField("Search", searchField), BorderLayout.NORTH);
        tableCard.add(createTableScrollPane(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildTeacherModule() {
        JPanel page = createPageContainer("Teacher Management",
                "Manage faculty profiles, assigned modules, and departments.");

        JTextField nameField    = createTextField();
        JTextField emailField   = createTextField();
        JTextField subjectField = createTextField();
        JComboBox<String> deptBox = createComboBox(DEPARTMENTS);

        JPanel fieldsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        fieldsRow.setOpaque(false);
        fieldsRow.add(wrapField("Full Name", nameField));
        fieldsRow.add(wrapField("Email", emailField));
        fieldsRow.add(wrapField("Module", subjectField));
        fieldsRow.add(wrapField("Department", deptBox));

        RoundedButton addBtn    = createActionButton("Add Teacher", COLOR_SUCCESS);
        RoundedButton updateBtn = createActionButton("Update Selected", COLOR_WARNING);
        RoundedButton deleteBtn = createActionButton("Delete Selected", COLOR_DANGER);
        RoundedButton clearBtn  = createActionButton("Clear Form", COLOR_TEXT_MUTED);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnBar.setOpaque(false);
        btnBar.add(addBtn);
        btnBar.add(updateBtn);
        btnBar.add(deleteBtn);
        btnBar.add(clearBtn);

        JPanel formCard = createCardPanel();
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.add(fieldsRow, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);

        String[] cols = {"ID", "Full Name", "Email", "Module", "Department"};
        DefaultTableModel model = createReadOnlyTableModel(cols);
        JTable table = createStyledTable(model);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        Runnable reloadTable = () -> {
            model.setRowCount(0);
            for (Teacher t : teachers) {
                model.addRow(new Object[]{t.id, t.fullName, t.email, t.subject, t.department});
            }
            updateSummaryCounts();
        };
        reloadTable.run();

        JTextField searchField = createSearchField(sorter);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                Teacher sel = teachers.get(modelRow);
                nameField.setText(sel.fullName);
                emailField.setText(sel.email);
                subjectField.setText(sel.subject);
                deptBox.setSelectedItem(sel.department);
            }
        });

        Runnable clearForm = () -> {
            nameField.setText("");
            emailField.setText("");
            subjectField.setText("");
            deptBox.setSelectedIndex(0);
            table.clearSelection();
        };

        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String subject = subjectField.getText().trim();
            String dept = (String) deptBox.getSelectedItem();
            if (name.isEmpty() || email.isEmpty() || subject.isEmpty() || dept == null) {
                showMessage("Please fill in all teacher fields.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            teachers.add(new Teacher(nextTeacherId(), name, email, subject, dept));
            reloadTable.run();
            clearForm.run();
        });

        updateBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                showMessage("Select a teacher in the table to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String subject = subjectField.getText().trim();
            String dept = (String) deptBox.getSelectedItem();
            if (name.isEmpty() || email.isEmpty() || subject.isEmpty() || dept == null) {
                showMessage("Please fill in all teacher fields.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            Teacher sel = teachers.get(modelRow);
            sel.fullName = name;
            sel.email = email;
            sel.subject = subject;
            sel.department = dept;
            reloadTable.run();
            clearForm.run();
        });

        deleteBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                showMessage("Select a teacher in the table to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            Teacher sel = teachers.get(modelRow);
            if (confirmDelete("Delete teacher \"" + sel.fullName + "\"?")) {
                teachers.remove(modelRow);
                reloadTable.run();
                clearForm.run();
            }
        });

        clearBtn.addActionListener(e -> clearForm.run());

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.add(wrapField("Search", searchField), BorderLayout.NORTH);
        tableCard.add(createTableScrollPane(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildGradeModule() {
        String weightHint = String.format(Locale.US,
                "Weighted Average = %.0f%% TD/TP + %.0f%% Exam (Pass >= %.1f / %.0f)",
                TD_WEIGHT * 100, EXAM_WEIGHT * 100, PASSING_GRADE, MAX_GRADE);
        JPanel page = createPageContainer("Grade Management", weightHint);

        JComboBox<Student> studentBox = new JComboBox<>(students.toArray(new Student[0]));
        styleInput(studentBox);

        Set<String> moduleSet = new LinkedHashSet<>();
        for (Teacher t : teachers) {
            moduleSet.add(t.subject);
        }
        JComboBox<String> moduleBox = new JComboBox<>(moduleSet.toArray(new String[0]));
        moduleBox.setEditable(true);
        styleInput(moduleBox);

        JTextField tdField   = createTextField();
        JTextField examField = createTextField();

        JPanel fieldsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        fieldsRow.setOpaque(false);
        fieldsRow.add(wrapField("Student", studentBox));
        fieldsRow.add(wrapField("Module", moduleBox));
        fieldsRow.add(wrapField("TD / TP (/20)", tdField));
        fieldsRow.add(wrapField("Exam (/20)", examField));

        RoundedButton addBtn    = createActionButton("Add Grade", COLOR_SUCCESS);
        RoundedButton updateBtn = createActionButton("Update Selected", COLOR_WARNING);
        RoundedButton deleteBtn = createActionButton("Delete Selected", COLOR_DANGER);
        RoundedButton clearBtn  = createActionButton("Clear Form", COLOR_TEXT_MUTED);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnBar.setOpaque(false);
        btnBar.add(addBtn);
        btnBar.add(updateBtn);
        btnBar.add(deleteBtn);
        btnBar.add(clearBtn);

        JPanel formCard = createCardPanel();
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.add(fieldsRow, BorderLayout.CENTER);
        formCard.add(btnBar, BorderLayout.SOUTH);

        String[] cols = {"ID", "Student", "Module", "TD / TP", "Exam", "Average", "Status"};
        DefaultTableModel model = createReadOnlyTableModel(cols);
        JTable table = createStyledTable(model);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setFont(new Font("SansSerif", Font.BOLD, 13));
                if (!isSelected && value != null) {
                    c.setForeground("Passed".equals(value.toString()) ? COLOR_SUCCESS : COLOR_DANGER);
                }
                return c;
            }
        });

        Runnable reloadTable = () -> {
            model.setRowCount(0);
            for (GradeRecord g : grades) {
                model.addRow(new Object[]{
                    g.id, g.studentName, g.module,
                    String.format(Locale.US, "%.2f", g.tdScore),
                    String.format(Locale.US, "%.2f", g.examScore),
                    String.format(Locale.US, "%.2f", g.average),
                    g.status
                });
            }
            updateSummaryCounts();
        };
        reloadTable.run();

        JTextField searchField = createSearchField(sorter);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int modelRow = table.convertRowIndexToModel(table.getSelectedRow());
                GradeRecord sel = grades.get(modelRow);
                for (int i = 0; i < studentBox.getItemCount(); i++) {
                    if (studentBox.getItemAt(i).id.equals(sel.studentId)) {
                        studentBox.setSelectedIndex(i);
                        break;
                    }
                }
                moduleBox.setSelectedItem(sel.module);
                tdField.setText(String.format(Locale.US, "%.2f", sel.tdScore));
                examField.setText(String.format(Locale.US, "%.2f", sel.examScore));
            }
        });

        Runnable clearForm = () -> {
            if (studentBox.getItemCount() > 0) studentBox.setSelectedIndex(0);
            moduleBox.setSelectedItem("");
            tdField.setText("");
            examField.setText("");
            table.clearSelection();
        };

        addBtn.addActionListener(e -> {
            Student student = (Student) studentBox.getSelectedItem();
            Object modObj = moduleBox.getEditor().getItem();
            String module = modObj == null ? "" : modObj.toString().trim();
            Double td = parseScore(tdField.getText());
            Double exam = parseScore(examField.getText());
            if (!validateGradeInputs(student, module, td, exam)) return;

            grades.add(new GradeRecord(nextGradeId(), student, module, td, exam));
            reloadTable.run();
            clearForm.run();
        });

        updateBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                showMessage("Select a grade record in the table to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Student student = (Student) studentBox.getSelectedItem();
            Object modObj = moduleBox.getEditor().getItem();
            String module = modObj == null ? "" : modObj.toString().trim();
            Double td = parseScore(tdField.getText());
            Double exam = parseScore(examField.getText());
            if (!validateGradeInputs(student, module, td, exam)) return;

            int modelRow = table.convertRowIndexToModel(viewRow);
            GradeRecord sel = grades.get(modelRow);
            sel.setStudent(student);
            sel.module = module;
            sel.setScores(td, exam);
            reloadTable.run();
            clearForm.run();
        });

        deleteBtn.addActionListener(e -> {
            int viewRow = table.getSelectedRow();
            if (viewRow < 0) {
                showMessage("Select a grade record in the table to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int modelRow = table.convertRowIndexToModel(viewRow);
            GradeRecord sel = grades.get(modelRow);
            if (confirmDelete("Delete grade for \"" + sel.studentName + "\" in " + sel.module + "?")) {
                grades.remove(modelRow);
                reloadTable.run();
                clearForm.run();
            }
        });

        clearBtn.addActionListener(e -> clearForm.run());

        JPanel tableCard = createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.add(wrapField("Search", searchField), BorderLayout.NORTH);
        tableCard.add(createTableScrollPane(table), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(formCard, BorderLayout.NORTH);
        body.add(tableCard, BorderLayout.CENTER);

        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private Double parseScore(String text) {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            double val = Double.parseDouble(text.trim().replace(',', '.'));
            return (val >= 0 && val <= MAX_GRADE) ? val : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private boolean validateGradeInputs(Student student, String module, Double td, Double exam) {
        if (student == null || module.isEmpty()) {
            showMessage("Please select a student and enter a module.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (td == null || exam == null) {
            showMessage("TD/TP and Exam scores must be valid numbers between 0 and " + (int) MAX_GRADE + ".",
                    "Invalid Score", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private JPanel createPageContainer(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(COLOR_BG);
        page.setBorder(new EmptyBorder(22, 26, 22, 26));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLbl.setForeground(COLOR_TEXT_DARK);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subLbl.setForeground(COLOR_TEXT_MUTED);

        header.add(titleLbl);
        header.add(Box.createVerticalStrut(2));
        header.add(subLbl);

        page.add(header, BorderLayout.NORTH);
        return page;
    }

    private JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(COLOR_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_BORDER, 1),
                new EmptyBorder(16, 18, 16, 18)
        ));
        return card;
    }

    private JPanel wrapField(String labelText, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        panel.add(createFieldLabel(labelText), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(COLOR_TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        styleInput(tf);
        return tf;
    }

    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> box = new JComboBox<>(items);
        styleInput(box);
        return box;
    }

    private void styleInput(JComponent c) {
        c.setFont(new Font("SansSerif", Font.PLAIN, 13));
        c.setBackground(COLOR_INPUT_BG);
        c.setForeground(COLOR_TEXT_DARK);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        c.setPreferredSize(new Dimension(120, 34));
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (c instanceof JTextField) {
            c.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(COLOR_BORDER, 1),
                    new EmptyBorder(5, 8, 5, 8)
            ));
        }
    }

    private JTextField createSearchField(TableRowSorter<DefaultTableModel> sorter) {
        JTextField searchField = createTextField();
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            private void applyFilter() {
                String text = searchField.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
                }
            }
            @Override public void insertUpdate(DocumentEvent e)  { applyFilter(); }
            @Override public void removeUpdate(DocumentEvent e)  { applyFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        return searchField;
    }

    private DefaultTableModel createReadOnlyTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(COLOR_TEXT_DARK);
        table.setGridColor(new Color(0xE2E8F0));
        table.setSelectionBackground(new Color(0xDBEAFE));
        table.setSelectionForeground(COLOR_TEXT_DARK);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(8, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 13));
        header.setBackground(new Color(0xF8FAFC));
        header.setForeground(COLOR_TEXT_DARK);
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        return table;
    }

    private JScrollPane createTableScrollPane(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(COLOR_BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    private RoundedButton createActionButton(String text, Color bg) {
        return new RoundedButton(text, bg, Color.WHITE, 8);
    }

    private RoundedButton createNavButton(String text) {
        RoundedButton btn = new RoundedButton(text, COLOR_SIDEBAR, COLOR_NAV_MUTED, 8);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setPreferredSize(new Dimension(190, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setBorder(new EmptyBorder(0, 14, 0, 14));
        return btn;
    }

    private void setNavActive(RoundedButton btn, boolean active) {
        btn.setColors(active ? COLOR_PRIMARY : COLOR_SIDEBAR, active ? Color.WHITE : COLOR_NAV_MUTED);
    }

    private JLabel createSidebarStatLabel() {
        JLabel l = new JLabel();
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(Color.WHITE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    private boolean confirmDelete(String message) {
        int res = JOptionPane.showConfirmDialog(this, message, "Confirm Deletion",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        return res == JOptionPane.OK_OPTION;
    }

    private static class RoundedButton extends JButton {
        private Color fillColor;
        private final int radius;
        private boolean hovered = false;

        public RoundedButton(String text, Color fillColor, Color textColor, int radius) {
            super(text);
            this.fillColor = fillColor;
            this.radius = radius;
            setForeground(textColor);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 16, 8, 16));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });
        }

        public void setColors(Color fill, Color fg) {
            this.fillColor = fill;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = hovered ? fillColor.brighter() : fillColor;
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class Student {
        String id;
        String fullName;
        String email;
        String department;
        String level;

        Student(String id, String fullName, String email, String department, String level) {
            this.id = id;
            this.fullName = fullName;
            this.email = email;
            this.department = department;
            this.level = level;
        }

        @Override
        public String toString() {
            return id + " — " + fullName;
        }
    }

    private static class Teacher {
        String id;
        String fullName;
        String email;
        String subject;
        String department;

        Teacher(String id, String fullName, String email, String subject, String department) {
            this.id = id;
            this.fullName = fullName;
            this.email = email;
            this.subject = subject;
            this.department = department;
        }
    }

    private static class GradeRecord {
        String id;
        String studentId;
        String studentName;
        String module;
        double tdScore;
        double examScore;
        double average;
        String status;

        GradeRecord(String id, Student student, String module, double tdScore, double examScore) {
            this.id = id;
            this.studentId = student.id;
            this.studentName = student.fullName;
            this.module = module;
            this.tdScore = tdScore;
            this.examScore = examScore;
            recalculate();
        }

        void setStudent(Student s) {
            this.studentId = s.id;
            this.studentName = s.fullName;
        }

        void setScores(double td, double exam) {
            this.tdScore = td;
            this.examScore = exam;
            recalculate();
        }

        void recalculate() {
            this.average = (tdScore * TD_WEIGHT) + (examScore * EXAM_WEIGHT);
            this.status = average >= PASSING_GRADE ? "Passed" : "Failed";
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SchoolManagementApp::new);
    }
}