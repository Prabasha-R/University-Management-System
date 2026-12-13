
package com.universitymanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class DashboardFrame extends JFrame {

    private JButton activeButton = null;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);

    private static final CrudPanel.Module STUDENTS = new CrudPanel.Module(
        "Students", "students",
        new String[]{"ID","Student No","Full Name","Email","Phone","Department","Year"},
        new String[]{"Student Number *","Full Name *","Email","Phone","Department","Year Level"},
        new String[]{"student_no","full_name","email","phone","department","year_level"}
    );

    private static final CrudPanel.Module LECTURERS = new CrudPanel.Module(
        "Lecturers", "lecturers",
        new String[]{"ID","Lecturer No","Full Name","Email","Phone","Department"},
        new String[]{"Lecturer Number *","Full Name *","Email","Phone","Department"},
        new String[]{"lecturer_no","full_name","email","phone","department"}
    );

    private static final CrudPanel.Module COURSES = new CrudPanel.Module(
        "Courses", "courses",
        new String[]{"ID","Course Code","Course Name","Credits","Department","Lecturer ID"},
        new String[]{"Course Code *","Course Name *","Credits","Department","Lecturer ID (optional)"},
        new String[]{"course_code","course_name","credits","department","lecturer_id"}
    );

    private static final CrudPanel.Module ENROLLMENTS = new CrudPanel.Module(
        "Enrollments", "enrollments",
        new String[]{"ID","Student ID","Course ID","Semester","Enrolled On"},
        new String[]{"Student ID *","Course ID *","Semester","Enrolled On (YYYY-MM-DD)"},
        new String[]{"student_id","course_id","semester","enrolled_on"}
    );

    private static final CrudPanel.Module ATTENDANCE = new CrudPanel.Module(
        "Attendance", "attendance",
        new String[]{"ID","Student ID","Course ID","Date","Status"},
        new String[]{"Student ID *","Course ID *","Date (YYYY-MM-DD)","Status (Present/Absent)"},
        new String[]{"student_id","course_id","attendance_date","status"}
    );

    private static final CrudPanel.Module RESULTS = new CrudPanel.Module(
        "Results", "results",
        new String[]{"ID","Student ID","Course ID","Assessment","Marks","Grade"},
        new String[]{"Student ID *","Course ID *","Assessment","Marks","Grade"},
        new String[]{"student_id","course_id","assessment","marks","grade"}
    );

    private static final CrudPanel.Module PAYMENTS = new CrudPanel.Module(
        "Payments", "payments",
        new String[]{"ID","Student ID","Amount","Payment Date","Type","Status","Reference"},
        new String[]{"Student ID *","Amount","Payment Date (YYYY-MM-DD)","Payment Type","Status","Reference Number"},
        new String[]{"student_id","amount","payment_date","payment_type","status","reference_no"}
    );

    private HomePanel homePanel;

    public DashboardFrame(String username) {

        setTitle("University Management System | University Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        // ================= SIDEBAR =================

        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.PANEL);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new EmptyBorder(24, 15, 20, 15));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("  U N I M A N A G E R");
        brand.setForeground(Theme.GOLD);
        brand.setFont(Theme.font(19, true));
        sidebar.add(brand);

        JLabel caption = new JLabel("  UNIVERSITY MANAGEMENT");
        caption.setForeground(Theme.MUTED);
        caption.setFont(Theme.font(9, true));

        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(caption);
        sidebar.add(Box.createVerticalStrut(32));

        addNav(sidebar, "Overview", "Dashboard");
        addNav(sidebar, "Students", "Students");
        addNav(sidebar, "Lecturers", "Lecturers");
        addNav(sidebar, "Courses", "Courses");
        addNav(sidebar, "Enrollments", "Enrollments");
        addNav(sidebar, "Attendance", "Attendance");
        addNav(sidebar, "Results", "Results");
        addNav(sidebar, "Payments", "Payments");

        sidebar.add(Box.createVerticalGlue());

        JLabel user = new JLabel("Signed in as " + username);
        user.setForeground(Theme.MUTED);
        user.setFont(Theme.font(10, false));
        sidebar.add(user);

        JButton logout = new JButton("Sign out");
        logout.setAlignmentX(Component.LEFT_ALIGNMENT);
        logout.setForeground(Theme.TEXT);
        logout.setBackground(Theme.PANEL_2);
        logout.setFocusPainted(false);
        logout.setBorderPainted(false);

        logout.addActionListener(e -> {
            if (homePanel != null) {
                homePanel.stopAutoRefresh();
            }

            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(logout);

        add(sidebar, BorderLayout.WEST);

        // ================= MAIN CONTENT =================

        content.setBackground(Theme.BG);

        homePanel = new HomePanel();

        content.add(homePanel, "Dashboard");
        content.add(new CrudPanel(STUDENTS), "Students");
        content.add(new CrudPanel(LECTURERS), "Lecturers");
        content.add(new CrudPanel(COURSES), "Courses");
        content.add(new CrudPanel(ENROLLMENTS), "Enrollments");
        content.add(new CrudPanel(ATTENDANCE), "Attendance");
        content.add(new CrudPanel(RESULTS), "Results");
        content.add(new CrudPanel(PAYMENTS), "Payments");

        add(content, BorderLayout.CENTER);

        cards.show(content, "Dashboard");

    }

    // ================= NAVIGATION =================

    private void addNav(JPanel sidebar, String label, String key) {
        
        

        JButton b = new JButton(label);

        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(200, 42));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(Theme.font(13, true));
        b.setForeground(Color.white);
        b.setBackground(Theme.PANEL_2);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 13, 10, 8));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new java.awt.event.MouseAdapter() {

    @Override
    public void mouseEntered(java.awt.event.MouseEvent e) {
        b.setBackground(Theme.GOLD);
        b.setForeground(Color.BLACK);
    }

   @Override
    public void mouseExited(java.awt.event.MouseEvent e) {
    if (activeButton == b) {
        b.setBackground(Theme.GOLD);
        b.setForeground(Color.BLACK);
    } else {
        b.setBackground(Theme.PANEL_2);
        b.setForeground(Color.white);
    }
}

});

       b.addActionListener(e -> {

    if (activeButton != null) {
        activeButton.setBackground(Theme.PANEL_2);
        activeButton.setForeground(Color.WHITE);
    }

    activeButton = b;

    b.setBackground(Theme.GOLD);
    b.setForeground(Color.BLACK);

    cards.show(content, key);

    if (key.equals("Dashboard")) {
        homePanel.refreshStats();
    }
});

        sidebar.add(b);
        sidebar.add(Box.createVerticalStrut(4));

    }

    // ================= DASHBOARD HOME PANEL =================

    private static class HomePanel extends JPanel {

        private JLabel studentValue;
        private JLabel lecturerValue;
        private JLabel courseValue;
        private JLabel enrollmentValue;

        private final Timer autoRefresh;

        HomePanel() {

            setLayout(new BorderLayout(0, 20));
            setBackground(Theme.BG);
            setBorder(new EmptyBorder(30, 32, 30, 32));

            // ================= HEADER =================

            JPanel head = new JPanel(new BorderLayout());
            head.setOpaque(false);

            JPanel heading = new JPanel();
            heading.setOpaque(false);
            heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

            JLabel title = new JLabel("University Overview");
            title.setForeground(Theme.TEXT);
            title.setFont(Theme.font(26, true));

            JLabel sub = new JLabel(
                "Welcome to your university administration workspace."
            );

            sub.setForeground(Theme.MUTED);
            sub.setFont(Theme.font(12, false));

            heading.add(title);
            heading.add(Box.createVerticalStrut(7));
            heading.add(sub);

            // ================= REFRESH BUTTON =================

            // JButton refreshButton = new JButton("Refresh");

            // refreshButton.setForeground(Theme.BG);
            // refreshButton.setBackground(Theme.GOLD);
            // refreshButton.setFont(Theme.font(12, true));
            // refreshButton.setFocusPainted(false);
            // refreshButton.setBorderPainted(false);
            // refreshButton.setCursor(
            //     Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
            // );

            // refreshButton.addActionListener(e -> refreshStats());

            // head.add(heading, BorderLayout.CENTER);
            // head.add(refreshButton, BorderLayout.EAST);

            // add(head, BorderLayout.NORTH);

            // ================= STATISTICS =================

            JPanel body = new JPanel(new BorderLayout(0, 18));
            body.setOpaque(false);

            JPanel stats = new JPanel(new GridLayout(2, 2, 15, 15));
            stats.setOpaque(false);

            studentValue = new JLabel("0");
            lecturerValue = new JLabel("0");
            courseValue = new JLabel("0");
            enrollmentValue = new JLabel("0");

            stats.add(stat("TOTAL STUDENTS", studentValue));
            stats.add(stat("TOTAL LECTURERS", lecturerValue));
            stats.add(stat("TOTAL COURSES", courseValue));
            stats.add(stat("TOTAL ENROLLMENTS", enrollmentValue));

            body.add(stats, BorderLayout.NORTH);

            // ================= GETTING STARTED =================

            JPanel info = new JPanel();

            info.setBackground(Theme.PANEL);
            info.setBorder(new EmptyBorder(22, 24, 22, 24));
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

            JLabel h = new JLabel("Getting started");
            h.setForeground(Theme.GOLD);
            h.setFont(Theme.font(17, true));

            info.add(h);
            info.add(Box.createVerticalStrut(12));

            info.add(note(
                "01",
                "Register students and lecturers in their respective sections."
            ));

            info.add(note(
                "02",
                "Create courses and assign lecturer IDs where applicable."
            ));

            info.add(note(
                "03",
                "Use student and course database IDs to create enrollments, attendance and results."
            ));

            info.add(note(
                "04",
                "Record payments and keep your university records up to date."
            ));

            body.add(info, BorderLayout.CENTER);

            add(body, BorderLayout.CENTER);

            // Initial refresh
            refreshStats();

            // Automatic refresh every 5 seconds
            autoRefresh = new Timer(5000, e -> refreshStats());
            autoRefresh.start();

        }

        // ================= STAT CARD =================

        private JPanel stat(String label, JLabel value) {

            JPanel p = new JPanel(new BorderLayout(0, 10));

            p.setBackground(Theme.PANEL);
            p.setBorder(new EmptyBorder(20, 22, 20, 20));

            JLabel l = new JLabel(label);
            l.setForeground(Theme.MUTED);
            l.setFont(Theme.font(10, true));

            value.setForeground(Theme.GOLD);
            value.setFont(Theme.font(31, true));

            p.add(l, BorderLayout.NORTH);
            p.add(value, BorderLayout.CENTER);

            return p;

        }

        // ================= REFRESH STATISTICS =================

        public void refreshStats() {

            studentValue.setText(count("students"));
            lecturerValue.setText(count("lecturers"));
            courseValue.setText(count("courses"));
            enrollmentValue.setText(count("enrollments"));

        }

        // ================= DATABASE COUNT =================

        private String count(String table) {

            try (
                Connection c = Database.connect();
                Statement s = c.createStatement();
                ResultSet r = s.executeQuery(
                    "SELECT COUNT(*) FROM " + table
                )
            ) {

                return r.next()
                    ? String.valueOf(r.getInt(1))
                    : "0";

            } catch (SQLException e) {

                return "0";

            }

        }

        // ================= STOP AUTO REFRESH =================

        public void stopAutoRefresh() {

            autoRefresh.stop();

        }

        // ================= INFO NOTES =================

        private JLabel note(String n, String text) {

            JLabel l = new JLabel(n + "     " + text);

            l.setForeground(Theme.TEXT);
            l.setFont(Theme.font(12, false));
            l.setBorder(new EmptyBorder(8, 0, 8, 0));

            return l;

        }

    }

}
