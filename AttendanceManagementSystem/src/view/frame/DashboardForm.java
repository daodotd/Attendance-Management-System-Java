package main.view.frame;

import main.dao.DBConnection;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import main.view.panel.AttendancePanel;
import main.view.panel.EmployeePanel;
import main.view.panel.QrPanel;
import main.view.panel.ReportPanel;
import main.view.panel.SettingPanel;

/**
 *
 * @author punmo
 */
public class DashboardForm extends javax.swing.JFrame {

    private EmployeePanel employeePanel;
    private QrPanel qrPanel;
    private AttendancePanel attendancePanel;
    private ReportPanel reportsPanel;
    private SettingPanel settingPanel;

    public DashboardForm(String username) {
        initComponents();
        
        setResizable(false);
        setTitle("Quản Lý Chấm Công - Bảng Điều Khiển");

        lblAccount.setText(username);

        setupAllRoundedPanels();

        // Initialize all panels with username
        employeePanel = new EmployeePanel(username);
        qrPanel = new QrPanel(username);
        attendancePanel = new AttendancePanel(username);
        reportsPanel = new ReportPanel(username);
        settingPanel = new SettingPanel(username);

        // Add all panels to container and set initial positions
        getContentPane().add(employeePanel);
        getContentPane().add(qrPanel);
        getContentPane().add(attendancePanel);
        getContentPane().add(reportsPanel);
        getContentPane().add(settingPanel);

        // Set size and position for panels
        int x = sidebarDashboard.getX();
        int y = sidebarDashboard.getY();
        int width = sidebarDashboard.getWidth();
        int height = sidebarDashboard.getHeight();

        employeePanel.setBounds(x, y, width, height);
        qrPanel.setBounds(x, y, width, height);
        attendancePanel.setBounds(x, y, width, height);
        reportsPanel.setBounds(x, y, width, height);
        settingPanel.setBounds(x, y, width, height);

        // Hide all panels except the initial dashboard
        employeePanel.setVisible(false);
        qrPanel.setVisible(false);
        attendancePanel.setVisible(false);
        reportsPanel.setVisible(false);
        settingPanel.setVisible(false);
        sidebarDashboard.setVisible(true);

        loadDashboardStatistics();
    }

    // Method to fetch and display dashboard statistics
    private void loadDashboardStatistics() {
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM user_details) AS total_employees, " +
                "(SELECT COUNT(*) FROM user_attendance WHERE date = CURDATE()) AS employees_present, " +
                "((SELECT COUNT(*) FROM user_details) - (SELECT COUNT(*) FROM user_attendance WHERE date = CURDATE())) AS employees_absent, " +
                "(SELECT COUNT(*) FROM user_attendance WHERE date = CURDATE() AND TIME(check_in) > '08:30:00') AS employees_late, " +
                "(SELECT COUNT(*) FROM overtime WHERE overtime_date = CURDATE()) AS employees_overtime";

        try (Connection conn = DBConnection.getCon();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            if (rs.next()) {
                lblTotalValue.setText(String.valueOf(rs.getInt("total_employees")));
                lblPresentValue.setText(String.valueOf(rs.getInt("employees_present")));
                lblAbsentValue.setText(String.valueOf(rs.getInt("employees_absent")));
                lblLateArrivalsValue.setText(String.valueOf(rs.getInt("employees_late")));
                lblOvertimeValue.setText(String.valueOf(rs.getInt("employees_overtime")));
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi lấy dữ liệu thống kê bảng điều khiển: " + e.getMessage());
            lblTotalValue.setText("0");
            lblPresentValue.setText("0");
            lblAbsentValue.setText("0");
            lblLateArrivalsValue.setText("0");
            lblOvertimeValue.setText("0");
        }
    }

    // Method to show a specific panel and hide others
    private void showPanel(javax.swing.JPanel panelToShow) {
        sidebarDashboard.setVisible(false);
        employeePanel.setVisible(false);
        qrPanel.setVisible(false);
        attendancePanel.setVisible(false);
        reportsPanel.setVisible(false);
        settingPanel.setVisible(false);

        panelToShow.setVisible(true);
        panelToShow.repaint();
        panelToShow.revalidate();
    }

    private void setupRoundedPanel(javax.swing.JPanel panel, int radius, Color borderColor, float borderThickness) {
        panel.setOpaque(false);
        panel.setBorder(new RoundedBorder(radius, borderColor, borderThickness) {
            @Override
            public java.awt.Insets getBorderInsets(java.awt.Component c) {
                return new java.awt.Insets((int) (borderThickness + 1), (int) (borderThickness + 1),
                        (int) (borderThickness + 1), (int) (borderThickness + 1));
            }
        });
    }

    private void setupAllRoundedPanels() {
        setupRoundedPanel(jPanel1, 40, new Color(240, 240, 240), 3.0f);     // Light Gray
        setupRoundedPanel(jPanel2, 20, new Color(129, 200, 133), 2.0f);     // Light Green
        setupRoundedPanel(jPanel3, 20, new Color(130, 140, 210), 2.0f);     // Light Blue
        setupRoundedPanel(jPanel4, 20, new Color(255, 150, 150), 2.0f);     // Light Red
        setupRoundedPanel(jPanel5, 20, new Color(255, 200, 100), 2.0f);     // Light Orange
        setupRoundedPanel(jPanel6, 20, new Color(200, 120, 210), 2.0f);     // Light Purple
    }

    private class RoundedBorder extends javax.swing.border.AbstractBorder {
        private final int radius;
        private final Color borderColor;
        private final float borderThickness;

        RoundedBorder(int radius, Color borderColor, float borderThickness) {
            this.radius = radius;
            this.borderColor = borderColor;
            this.borderThickness = borderThickness;
        }

        @Override
        public void paintBorder(java.awt.Component c, java.awt.Graphics g, int x, int y, int width, int height) {
            java.awt.Graphics2D g2d = (java.awt.Graphics2D) g.create();
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.setColor(c.getBackground());
            g2d.fillRoundRect(x, y, width - 1, height - 1, radius, radius);

            int adjustedX = x + (int) (borderThickness / 2);
            int adjustedY = y + (int) (borderThickness / 2);
            int adjustedWidth = width - (int) borderThickness - 1;
            int adjustedHeight = height - (int) borderThickness - 1;

            g2d.setColor(borderColor);
            g2d.setStroke(new java.awt.BasicStroke(borderThickness));
            g2d.drawRoundRect(adjustedX, adjustedY, adjustedWidth, adjustedHeight, radius, radius);
            g2d.dispose();
        }

        @Override
        public java.awt.Insets getBorderInsets(java.awt.Component c) {
            return new java.awt.Insets((int) (borderThickness + 1), (int) (borderThickness + 1),
                    (int) (borderThickness + 1), (int) (borderThickness + 1));
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        jPanel7 = new javax.swing.JPanel();
        sidebarDashboard = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        lblAccount = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        lblAbsent = new javax.swing.JLabel();
        lblAbsentValue = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblPresent = new javax.swing.JLabel();
        lblPresentValue = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        lblLateArrivals = new javax.swing.JLabel();
        lblLateArrivalsValue = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        lblOvertime = new javax.swing.JLabel();
        lblOvertimeValue = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        lblTotalEmployees = new javax.swing.JLabel();
        lblTotalValue = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        sidebarPane = new javax.swing.JPanel();
        jButton = new javax.swing.JPanel();
        btnEmployee = new javax.swing.JButton();
        btnQR = new javax.swing.JButton();
        btnAttendance = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        btnSetting = new javax.swing.JButton();
        btnSummary = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();

        jScrollPane1.setViewportView(jTextPane1);

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1000, 560));

        sidebarDashboard.setBackground(new java.awt.Color(241, 245, 249));
        sidebarDashboard.setMaximumSize(new java.awt.Dimension(793, 548));
        sidebarDashboard.setMinimumSize(new java.awt.Dimension(793, 548));

        jPanel1.setBackground(new java.awt.Color(30, 41, 59));

        jLabel2.setFont(new java.awt.Font("SansSerif", 1, 24)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Bảng điều khiển");

        btnLogout.setBackground(new java.awt.Color(250, 250, 250));
        btnLogout.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        btnLogout.setText("Đăng xuất");
        btnLogout.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnLogout.setFocusPainted(false);
        btnLogout.setMaximumSize(new java.awt.Dimension(100, 30));
        btnLogout.setMinimumSize(new java.awt.Dimension(100, 30));
        btnLogout.setPreferredSize(new java.awt.Dimension(100, 30));
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        lblAccount.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        lblAccount.setForeground(new java.awt.Color(255, 255, 255));
        lblAccount.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblAccount.setToolTipText("");
        lblAccount.setMaximumSize(new java.awt.Dimension(150, 50));
        lblAccount.setMinimumSize(new java.awt.Dimension(150, 50));
        lblAccount.setName(""); // NOI18N
        lblAccount.setPreferredSize(new java.awt.Dimension(150, 50));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblAccount, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(lblAccount, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLogout, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(11, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setEnabled(false);
        jPanel2.setMaximumSize(new java.awt.Dimension(300, 100));
        jPanel2.setMinimumSize(new java.awt.Dimension(300, 100));
        jPanel2.setPreferredSize(new java.awt.Dimension(300, 100));

        lblAbsent.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        lblAbsent.setForeground(new java.awt.Color(102, 102, 102));
        lblAbsent.setText("❎ Nhân viên vắng mặt");

        lblAbsentValue.setFont(new java.awt.Font("SansSerif", 1, 36)); // NOI18N
        lblAbsentValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblAbsentValue.setMaximumSize(new java.awt.Dimension(80, 50));
        lblAbsentValue.setMinimumSize(new java.awt.Dimension(80, 50));
        lblAbsentValue.setPreferredSize(new java.awt.Dimension(80, 50));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(lblAbsent))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(109, 109, 109)
                        .addComponent(lblAbsentValue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(103, 103, 103))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblAbsent)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblAbsentValue, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setEnabled(false);
        jPanel3.setMaximumSize(new java.awt.Dimension(400, 200));
        jPanel3.setMinimumSize(new java.awt.Dimension(300, 100));

        lblPresent.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        lblPresent.setForeground(new java.awt.Color(102, 102, 102));
        lblPresent.setText("☑️ Nhân viên đi làm");

        lblPresentValue.setFont(new java.awt.Font("SansSerif", 1, 36)); // NOI18N
        lblPresentValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblPresentValue.setMaximumSize(new java.awt.Dimension(80, 50));
        lblPresentValue.setMinimumSize(new java.awt.Dimension(80, 50));
        lblPresentValue.setPreferredSize(new java.awt.Dimension(80, 50));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(lblPresent))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(110, 110, 110)
                        .addComponent(lblPresentValue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(110, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblPresent)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPresentValue, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        lblPresentValue.getAccessibleContext().setAccessibleDescription("");

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));
        jPanel4.setEnabled(false);
        jPanel4.setMaximumSize(new java.awt.Dimension(400, 200));
        jPanel4.setMinimumSize(new java.awt.Dimension(300, 100));
        jPanel4.setPreferredSize(new java.awt.Dimension(300, 100));

        lblLateArrivals.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        lblLateArrivals.setForeground(new java.awt.Color(102, 102, 102));
        lblLateArrivals.setText("⚠️️ Nhân viên đi trễ");

        lblLateArrivalsValue.setFont(new java.awt.Font("SansSerif", 1, 36)); // NOI18N
        lblLateArrivalsValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLateArrivalsValue.setMaximumSize(new java.awt.Dimension(80, 50));
        lblLateArrivalsValue.setMinimumSize(new java.awt.Dimension(80, 50));
        lblLateArrivalsValue.setPreferredSize(new java.awt.Dimension(80, 50));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblLateArrivals)
                    .addComponent(lblLateArrivalsValue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(111, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblLateArrivals)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblLateArrivalsValue, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));
        jPanel5.setEnabled(false);
        jPanel5.setMaximumSize(new java.awt.Dimension(400, 200));
        jPanel5.setMinimumSize(new java.awt.Dimension(300, 100));
        jPanel5.setPreferredSize(new java.awt.Dimension(300, 100));

        lblOvertime.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        lblOvertime.setForeground(new java.awt.Color(102, 102, 102));
        lblOvertime.setText("⏰ Nhân viên làm thêm giờ");

        lblOvertimeValue.setFont(new java.awt.Font("SansSerif", 1, 36)); // NOI18N
        lblOvertimeValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblOvertimeValue.setMaximumSize(new java.awt.Dimension(80, 50));
        lblOvertimeValue.setMinimumSize(new java.awt.Dimension(80, 50));
        lblOvertimeValue.setPreferredSize(new java.awt.Dimension(80, 50));

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblOvertime)
                .addContainerGap(74, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblOvertimeValue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(106, 106, 106))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblOvertime)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblOvertimeValue, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jPanel6.setBackground(new java.awt.Color(255, 255, 255));
        jPanel6.setEnabled(false);
        jPanel6.setMaximumSize(new java.awt.Dimension(400, 200));
        jPanel6.setMinimumSize(new java.awt.Dimension(300, 100));
        jPanel6.setPreferredSize(new java.awt.Dimension(300, 100));

        lblTotalEmployees.setFont(new java.awt.Font("SansSerif", 0, 18)); // NOI18N
        lblTotalEmployees.setForeground(new java.awt.Color(102, 102, 102));
        lblTotalEmployees.setText("👥 Tổng số nhân viên");

        lblTotalValue.setFont(new java.awt.Font("SansSerif", 1, 36)); // NOI18N
        lblTotalValue.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblTotalValue.setMaximumSize(new java.awt.Dimension(80, 50));
        lblTotalValue.setMinimumSize(new java.awt.Dimension(80, 50));
        lblTotalValue.setPreferredSize(new java.awt.Dimension(80, 50));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTotalEmployees)
                .addContainerGap(116, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel6Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTotalValue, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(106, 106, 106))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTotalEmployees)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTotalValue, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        jLabel6.setFont(new java.awt.Font("SansSerif", 0, 32)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 102, 102));
        jLabel6.setText("Thống Kê Chấm Công Hiện Tại");

        javax.swing.GroupLayout sidebarDashboardLayout = new javax.swing.GroupLayout(sidebarDashboard);
        sidebarDashboard.setLayout(sidebarDashboardLayout);
        sidebarDashboardLayout.setHorizontalGroup(
            sidebarDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarDashboardLayout.createSequentialGroup()
                .addGroup(sidebarDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(sidebarDashboardLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(sidebarDashboardLayout.createSequentialGroup()
                        .addGroup(sidebarDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(sidebarDashboardLayout.createSequentialGroup()
                                .addGap(47, 47, 47)
                                .addGroup(sidebarDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(90, 90, 90)
                                .addGroup(sidebarDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jPanel5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(sidebarDashboardLayout.createSequentialGroup()
                                .addGap(241, 241, 241)
                                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 50, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(sidebarDashboardLayout.createSequentialGroup()
                .addGap(172, 172, 172)
                .addComponent(jLabel6)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        sidebarDashboardLayout.setVerticalGroup(
            sidebarDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sidebarDashboardLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel6)
                .addGap(37, 37, 37)
                .addGroup(sidebarDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 105, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(sidebarDashboardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(60, Short.MAX_VALUE))
        );

        sidebarPane.setBackground(new java.awt.Color(26, 33, 55));
        sidebarPane.setMinimumSize(new java.awt.Dimension(200, 560));
        sidebarPane.setName(""); // NOI18N
        sidebarPane.setPreferredSize(new java.awt.Dimension(200, 560));

        jButton.setBackground(new java.awt.Color(26, 33, 55));

        btnEmployee.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnEmployee.setForeground(new java.awt.Color(255, 255, 255));
        btnEmployee.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/employee.png"))); // NOI18N
        btnEmployee.setText("Nhân Viên");
        btnEmployee.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 22, 1, 1));
        btnEmployee.setContentAreaFilled(false);
        btnEmployee.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnEmployee.setIconTextGap(20);
        btnEmployee.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnEmployeeMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnEmployeeMouseExited(evt);
            }
        });
        btnEmployee.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEmployeeActionPerformed(evt);
            }
        });

        btnQR.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnQR.setForeground(new java.awt.Color(255, 255, 255));
        btnQR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/qr.png"))); // NOI18N
        btnQR.setText("Mã QR");
        btnQR.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 21, 1, 1));
        btnQR.setContentAreaFilled(false);
        btnQR.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnQR.setIconTextGap(15);
        btnQR.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnQRMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnQRMouseExited(evt);
            }
        });
        btnQR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQRActionPerformed(evt);
            }
        });

        btnAttendance.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnAttendance.setForeground(new java.awt.Color(255, 255, 255));
        btnAttendance.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/attendance.png"))); // NOI18N
        btnAttendance.setText("Chấm Công");
        btnAttendance.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 20, 1, 1));
        btnAttendance.setContentAreaFilled(false);
        btnAttendance.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnAttendance.setIconTextGap(15);
        btnAttendance.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnAttendanceMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnAttendanceMouseExited(evt);
            }
        });
        btnAttendance.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAttendanceActionPerformed(evt);
            }
        });

        btnReports.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnReports.setForeground(new java.awt.Color(255, 255, 255));
        btnReports.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/reports.png"))); // NOI18N
        btnReports.setText("Báo Cáo");
        btnReports.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 19, 1, 1));
        btnReports.setContentAreaFilled(false);
        btnReports.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnReports.setIconTextGap(13);
        btnReports.setPreferredSize(new java.awt.Dimension(96, 24));
        btnReports.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnReportsMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnReportsMouseExited(evt);
            }
        });
        btnReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportsActionPerformed(evt);
            }
        });

        btnSetting.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnSetting.setForeground(new java.awt.Color(255, 255, 255));
        btnSetting.setText("Cài Đặt");
        btnSetting.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        btnSetting.setContentAreaFilled(false);
        btnSetting.setPreferredSize(new java.awt.Dimension(96, 24));
        btnSetting.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSettingMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSettingMouseExited(evt);
            }
        });
        btnSetting.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSettingActionPerformed(evt);
            }
        });

        btnSummary.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnSummary.setForeground(new java.awt.Color(255, 255, 255));
        btnSummary.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/main.png"))); // NOI18N
        btnSummary.setText("Thống Kê");
        btnSummary.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 18, 1, 1));
        btnSummary.setContentAreaFilled(false);
        btnSummary.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnSummary.setIconTextGap(17);
        btnSummary.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSummaryMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSummaryMouseExited(evt);
            }
        });
        btnSummary.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSummaryActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jButtonLayout = new javax.swing.GroupLayout(jButton);
        jButton.setLayout(jButtonLayout);
        jButtonLayout.setHorizontalGroup(
            jButtonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnEmployee, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnQR, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnAttendance, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
            .addComponent(btnReports, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnSetting, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnSummary, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jButtonLayout.setVerticalGroup(
            jButtonLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jButtonLayout.createSequentialGroup()
                .addGap(41, 41, 41)
                .addComponent(btnSummary, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnEmployee, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnQR, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnAttendance, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnReports, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 195, Short.MAX_VALUE)
                .addComponent(btnSetting, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jLabel1.setFont(new java.awt.Font("SansSerif", 1, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Quản Lý Chấm Công");

        javax.swing.GroupLayout sidebarPaneLayout = new javax.swing.GroupLayout(sidebarPane);
        sidebarPane.setLayout(sidebarPaneLayout);
        sidebarPaneLayout.setHorizontalGroup(
            sidebarPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        sidebarPaneLayout.setVerticalGroup(
            sidebarPaneLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sidebarPaneLayout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                .addComponent(jButton, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(sidebarPane, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sidebarDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sidebarPane, javax.swing.GroupLayout.DEFAULT_SIZE, 597, Short.MAX_VALUE)
            .addComponent(sidebarDashboard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        this.dispose();
        LoginForm loginForm = new LoginForm();
        loginForm.setVisible(true);
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnEmployeeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnEmployeeMouseEntered
        btnEmployee.setBackground(new java.awt.Color(45, 52, 75));
        btnEmployee.setOpaque(true);
    }//GEN-LAST:event_btnEmployeeMouseEntered

    private void btnEmployeeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnEmployeeMouseExited
        btnEmployee.setBackground(new java.awt.Color(26, 33, 55));
        btnEmployee.setOpaque(false);
    }//GEN-LAST:event_btnEmployeeMouseExited

    private void btnQRMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnQRMouseEntered
        btnQR.setBackground(new java.awt.Color(45, 52, 75));
        btnQR.setOpaque(true);
    }//GEN-LAST:event_btnQRMouseEntered

    private void btnQRMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnQRMouseExited
        btnQR.setBackground(new java.awt.Color(26, 33, 55));
        btnQR.setOpaque(false);
    }//GEN-LAST:event_btnQRMouseExited

    private void btnAttendanceMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAttendanceMouseEntered
        btnAttendance.setBackground(new java.awt.Color(45, 52, 75));
        btnAttendance.setOpaque(true);
    }//GEN-LAST:event_btnAttendanceMouseEntered

    private void btnAttendanceMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAttendanceMouseExited
        btnAttendance.setBackground(new java.awt.Color(26, 33, 55));
        btnAttendance.setOpaque(false);
    }//GEN-LAST:event_btnAttendanceMouseExited

    private void btnReportsMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnReportsMouseEntered
        btnReports.setBackground(new java.awt.Color(45, 52, 75));
        btnReports.setOpaque(true);
    }//GEN-LAST:event_btnReportsMouseEntered

    private void btnReportsMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnReportsMouseExited
        btnReports.setBackground(new java.awt.Color(26, 33, 55));
        btnReports.setOpaque(false);
    }//GEN-LAST:event_btnReportsMouseExited

    private void btnSettingMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSettingMouseEntered
        btnSetting.setBackground(new java.awt.Color(45, 52, 75));
        btnSetting.setOpaque(true);
    }//GEN-LAST:event_btnSettingMouseEntered

    private void btnSettingMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSettingMouseExited
        btnSetting.setBackground(new java.awt.Color(26, 33, 55));
        btnSetting.setOpaque(false);
    }//GEN-LAST:event_btnSettingMouseExited

    private void btnEmployeeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEmployeeActionPerformed
        showPanel(employeePanel);
    }//GEN-LAST:event_btnEmployeeActionPerformed

    private void btnSummaryMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSummaryMouseEntered
        btnSummary.setBackground(new java.awt.Color(45, 52, 75));
        btnSummary.setOpaque(true);
    }//GEN-LAST:event_btnSummaryMouseEntered

    private void btnSummaryMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSummaryMouseExited
        btnSummary.setBackground(new java.awt.Color(26, 33, 55));
        btnSummary.setOpaque(false);
    }//GEN-LAST:event_btnSummaryMouseExited

    private void btnSummaryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSummaryActionPerformed
        employeePanel.setVisible(false);
        sidebarDashboard.setVisible(true);
        sidebarDashboard.repaint();
        sidebarDashboard.revalidate();
    }//GEN-LAST:event_btnSummaryActionPerformed

    private void btnQRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQRActionPerformed
        showPanel(qrPanel);
    }//GEN-LAST:event_btnQRActionPerformed

    private void btnAttendanceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAttendanceActionPerformed
        showPanel(attendancePanel);
    }//GEN-LAST:event_btnAttendanceActionPerformed

    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportsActionPerformed
        showPanel(reportsPanel);
    }//GEN-LAST:event_btnReportsActionPerformed

    private void btnSettingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSettingActionPerformed
        showPanel(settingPanel);
    }//GEN-LAST:event_btnSettingActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(DashboardForm.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {
            new DashboardForm("admin").setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAttendance;
    private javax.swing.JButton btnEmployee;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnQR;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton btnSetting;
    private javax.swing.JButton btnSummary;
    private javax.swing.JPanel jButton;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextPane jTextPane1;
    private javax.swing.JLabel lblAbsent;
    private javax.swing.JLabel lblAbsentValue;
    private javax.swing.JLabel lblAccount;
    private javax.swing.JLabel lblLateArrivals;
    private javax.swing.JLabel lblLateArrivalsValue;
    private javax.swing.JLabel lblOvertime;
    private javax.swing.JLabel lblOvertimeValue;
    private javax.swing.JLabel lblPresent;
    private javax.swing.JLabel lblPresentValue;
    private javax.swing.JLabel lblTotalEmployees;
    private javax.swing.JLabel lblTotalValue;
    private javax.swing.JPanel sidebarDashboard;
    private javax.swing.JPanel sidebarPane;
    // End of variables declaration//GEN-END:variables
}
