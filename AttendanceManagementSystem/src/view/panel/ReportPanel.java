package main.view.panel;

import main.dao.DBConnection;
import java.awt.Color;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import main.view.frame.LoginForm;
import java.io.FileOutputStream;
import java.beans.PropertyChangeEvent;
import main.utility.BDUtility;
import main.view.frame.ReportForm;

/**
 * @author pumo
 */
public class ReportPanel extends javax.swing.JPanel {
    
    private final SimpleDateFormat displayDateFormat;
    private final SimpleDateFormat sqlDateFormat;
    
    public ReportPanel(String username) {
        initComponents();
        lblAccount.setText(username);
        setupAllRoundedPanels();
        displayDateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        
        dateChooser.setDateFormatString("dd-MM-yyyy");
        dateChooser.setDate(new Date());
        
        // Add listener for event change date in jDateChooser
        dateChooser.addPropertyChangeListener("date", (PropertyChangeEvent evt) -> {
            if ("date".equals(evt.getPropertyName())) {
                loadReportData();
            }
        });
        
        loadReportData();
    }

    private void loadReportData() {
        DefaultTableModel model = (DefaultTableModel) reportTable.getModel();
        model.setRowCount(0); // Clear existing data
        
        // Determine the selected date from jDateChooser
        Date selectedDate = dateChooser.getDate();
        if (selectedDate == null) {
            return;
        }
        
        String dateFilter = sqlDateFormat.format(selectedDate);

        // Update SQL query - take data from tables and filter date
        String sql = "SELECT ud.employee_id, ud.name, ud.gender, ud.email, ud.contact, ud.job_title, " +
                     "ua.check_in, ua.check_out, ua.work_duration, o.overtime_duration, " +
                     "CASE " +
                     "  WHEN TIME(ua.check_in) > '08:30:00' THEN 'Đi trễ' " +
                     "  WHEN TIME(ua.check_in) <= '08:30:00' THEN 'Đúng giờ' " +
                     "  ELSE 'Vắng mặt' " +
                     "END AS status " +
                     "FROM user_details ud " +
                     "LEFT JOIN user_attendance ua ON ud.employee_id = ua.user_id AND DATE(ua.date) = ? " +
                     "LEFT JOIN overtime o ON ud.employee_id = o.user_id AND o.overtime_date = ? " +
                     "ORDER BY ud.employee_id";

        try (Connection conn = DBConnection.getCon();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
             
            pstmt.setString(1, dateFilter);
            pstmt.setString(2, dateFilter);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                int rowId = 1;
                while (rs.next()) {
                    String employeeId = rs.getString("employee_id");
                    String name = rs.getString("name");
                    String gender = rs.getString("gender");
                    String email = rs.getString("email");
                    String contact = rs.getString("contact");
                    String jobTitle = rs.getString("job_title");
                    
                    String checkIn = rs.getTimestamp("check_in") != null ? 
                                     displayDateFormat.format(rs.getTimestamp("check_in")) : "-";
                    String checkOut = rs.getTimestamp("check_out") != null ? 
                                      displayDateFormat.format(rs.getTimestamp("check_out")) : "-";
                    
                    String workDuration = rs.getString("work_duration") != null ? 
                                         rs.getString("work_duration") : "-";
                    String overtimeDuration = rs.getString("overtime_duration") != null ? 
                                             rs.getString("overtime_duration") : "0:00";
                    
                    String status = rs.getString("status");
                    if (rs.getTimestamp("check_in") == null) {
                        status = "Vắng mặt";
                    }

                    model.addRow(new Object[]{
                        rowId++,
                        name,
                        gender,
                        email,
                        contact,
                        jobTitle,
                        employeeId,
                        checkIn,
                        checkOut,
                        overtimeDuration,
                        workDuration,
                        status
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tải dữ liệu báo cáo: " + ex.getMessage(), 
                "Thông báo lỗi", 
                JOptionPane.ERROR_MESSAGE);
        }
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
        setupRoundedPanel(jPanel1, 40, new Color(240, 240, 240), 3.0f);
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
     * Creates new form EmployeePanel
     */
        /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnExport = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        lblAccount = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        reportTable = new javax.swing.JTable();
        dateChooser = new com.toedter.calendar.JDateChooser();
        btnReport = new javax.swing.JButton();

        setBackground(new java.awt.Color(241, 245, 249));
        setMaximumSize(null);

        btnExport.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        btnExport.setText("Xuất báo cáo");
        btnExport.setMaximumSize(new java.awt.Dimension(115, 30));
        btnExport.setMinimumSize(new java.awt.Dimension(115, 30));
        btnExport.setPreferredSize(new java.awt.Dimension(115, 30));
        btnExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportActionPerformed(evt);
            }
        });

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
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 295, Short.MAX_VALUE)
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

        jLabel6.setFont(new java.awt.Font("SansSerif", 0, 32)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 102, 102));
        jLabel6.setText("Báo Cáo Tổng Hợp");

        reportTable.setFont(new java.awt.Font("SansSerif", 0, 13)); // NOI18N
        reportTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "STT", "Họ Tên", "Giới Tính", "Email", "Liên Hệ", "Chức Vụ", "Mã NV", "Thời Gian Vào", "Thời Gian Ra", "Làm Thêm Giờ", "Tổng Giờ Làm", "Trạng Thái"
            }
        ));
        reportTable.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        reportTable.setMaximumSize(null);
        reportTable.setMinimumSize(null);
        reportTable.setRowHeight(25);
        reportTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                reportTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(reportTable);
        if (reportTable.getColumnModel().getColumnCount() > 0) {
            reportTable.getColumnModel().getColumn(0).setPreferredWidth(40);
            reportTable.getColumnModel().getColumn(1).setPreferredWidth(160);
            reportTable.getColumnModel().getColumn(2).setPreferredWidth(70);
            reportTable.getColumnModel().getColumn(3).setPreferredWidth(170);
            reportTable.getColumnModel().getColumn(4).setPreferredWidth(100);
            reportTable.getColumnModel().getColumn(5).setPreferredWidth(120);
            reportTable.getColumnModel().getColumn(6).setPreferredWidth(80);
            reportTable.getColumnModel().getColumn(7).setPreferredWidth(140);
            reportTable.getColumnModel().getColumn(8).setPreferredWidth(140);
            reportTable.getColumnModel().getColumn(9).setPreferredWidth(100);
            reportTable.getColumnModel().getColumn(10).setPreferredWidth(100);
            reportTable.getColumnModel().getColumn(11).setPreferredWidth(100);
        }
        ((javax.swing.table.DefaultTableCellRenderer) reportTable.getTableHeader().getDefaultRenderer())
        .setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        dateChooser.setPreferredSize(new java.awt.Dimension(150, 25));

        btnReport.setFont(new java.awt.Font("Tahoma", 1, 13)); // NOI18N
        btnReport.setText("Báo cáo tháng");
        btnReport.setMaximumSize(new java.awt.Dimension(115, 30));
        btnReport.setMinimumSize(new java.awt.Dimension(115, 30));
        btnReport.setPreferredSize(new java.awt.Dimension(115, 30));
        btnReport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(259, 259, 259)
                        .addComponent(jLabel6)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addGroup(layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(dateChooser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnReport, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 720, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(dateChooser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnReport, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(21, 21, 21)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 319, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(43, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
        // Diplay Login Form
        LoginForm loginForm = new LoginForm();
        loginForm.setVisible(true);
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
         exportToExcel(); 
    }//GEN-LAST:event_btnExportActionPerformed

    private void reportTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_reportTableMouseClicked

    }//GEN-LAST:event_reportTableMouseClicked

    private void btnReportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportActionPerformed
        BDUtility.openForm(ReportForm.class.getSimpleName(), new ReportForm());
    }//GEN-LAST:event_btnReportActionPerformed

    private void exportToExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu Báo Cáo Excel");
        
        String dateStr = sqlDateFormat.format(dateChooser.getDate());
        fileChooser.setSelectedFile(new java.io.File("Attendance_Report_" + dateStr + ".xlsx"));
        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try {
                // Create a new workbook
                org.apache.poi.xssf.usermodel.XSSFWorkbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
                org.apache.poi.xssf.usermodel.XSSFSheet sheet = workbook.createSheet("Báo Cáo Chấm Công");

                DefaultTableModel model = (DefaultTableModel) reportTable.getModel();

                // Create a font and style for header
                org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerFont.setFontHeightInPoints((short) 13);
                headerFont.setFontName("Times New Roman");

                org.apache.poi.ss.usermodel.CellStyle headerStyle = workbook.createCellStyle();
                headerStyle.setFont(headerFont);
                headerStyle.setFillForegroundColor(org.apache.poi.ss.usermodel.IndexedColors.LIGHT_YELLOW.getIndex());
                headerStyle.setFillPattern(org.apache.poi.ss.usermodel.FillPatternType.SOLID_FOREGROUND);
                headerStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
                headerStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
                headerStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
                headerStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);
                headerStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);

                // Create style for data
                org.apache.poi.ss.usermodel.Font dataFont = workbook.createFont();
                dataFont.setFontName("Times New Roman");
                dataFont.setFontHeightInPoints((short) 13);

                org.apache.poi.ss.usermodel.CellStyle dataStyle = workbook.createCellStyle();
                dataStyle.setFont(dataFont);
                dataStyle.setBorderBottom(org.apache.poi.ss.usermodel.BorderStyle.THIN);
                dataStyle.setBorderTop(org.apache.poi.ss.usermodel.BorderStyle.THIN);
                dataStyle.setBorderLeft(org.apache.poi.ss.usermodel.BorderStyle.THIN);
                dataStyle.setBorderRight(org.apache.poi.ss.usermodel.BorderStyle.THIN);

                // Add title + report date
                org.apache.poi.ss.usermodel.Row titleRow = sheet.createRow(0);
                org.apache.poi.ss.usermodel.Cell titleCell = titleRow.createCell(0);
                titleCell.setCellValue("BÁO CÁO CHẤM CÔNG NGÀY: " + dateStr);
                
                org.apache.poi.ss.usermodel.CellStyle titleStyle = workbook.createCellStyle();
                org.apache.poi.ss.usermodel.Font titleFont = workbook.createFont();
                titleFont.setBold(true);
                titleFont.setFontHeightInPoints((short) 16);
                titleFont.setFontName("Times New Roman");
                titleStyle.setFont(titleFont);
                titleCell.setCellStyle(titleStyle);
                
                titleStyle.setAlignment(org.apache.poi.ss.usermodel.HorizontalAlignment.CENTER);
                titleStyle.setVerticalAlignment(org.apache.poi.ss.usermodel.VerticalAlignment.CENTER);
                // Gộp các ô cho tiêu đề
                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, model.getColumnCount() - 1));

                // Create header row
                org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(2);

                // Write title column
                for (int i = 0; i < model.getColumnCount(); i++) {
                    org.apache.poi.ss.usermodel.Cell cell = headerRow.createCell(i);
                    cell.setCellValue(model.getColumnName(i));
                    cell.setCellStyle(headerStyle);
                }

                // Create data
                for (int i = 0; i < model.getRowCount(); i++) {
                    org.apache.poi.ss.usermodel.Row row = sheet.createRow(i + 3); // +3 vì có 2 hàng tiêu đề và 1 hàng header

                    for (int j = 0; j < model.getColumnCount(); j++) {
                        org.apache.poi.ss.usermodel.Cell cell = row.createCell(j);
                        Object value = model.getValueAt(i, j);

                        if (value != null) {
                            cell.setCellValue(value.toString());
                        } else {
                            cell.setCellValue("");
                        }
                        cell.setCellStyle(dataStyle);
                    }
                }

                for (int i = 0; i < model.getColumnCount(); i++) {
                    sheet.autoSizeColumn(i);
                }

                try (FileOutputStream outputStream = new FileOutputStream(fileChooser.getSelectedFile())) {
                    workbook.write(outputStream);
                }
                workbook.close();

                JOptionPane.showMessageDialog(this, 
                    "Xuất báo cáo Excel thành công!", 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);

                int openFile = JOptionPane.showConfirmDialog(this,
                    "Bạn có muốn mở file vừa xuất không?",
                    "Mở file",
                    JOptionPane.YES_NO_OPTION);

                if (openFile == JOptionPane.YES_OPTION) {
                    try {
                        java.awt.Desktop.getDesktop().open(fileChooser.getSelectedFile());
                    } catch (IOException ex) {
                        JOptionPane.showMessageDialog(this,
                            "Không thể mở file: " + ex.getMessage(),
                            "Thông báo lỗi",
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, 
                    "Lỗi khi xuất báo cáo Excel: " + ex.getMessage(), 
                    "Thông báo lỗi", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnReport;
    private com.toedter.calendar.JDateChooser dateChooser;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAccount;
    private javax.swing.JTable reportTable;
    // End of variables declaration//GEN-END:variables
}
