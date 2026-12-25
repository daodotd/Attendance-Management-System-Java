package main.view.panel;

import main.dao.DBConnection;
import main.view.frame.EditUserForm;
import main.view.frame.LoginForm;
import main.view.frame.UserRegistrationForm;
import main.view.frame.ViewUserForm;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import javax.swing.table.DefaultTableModel;
import main.utility.BDUtility;

public class EmployeePanel extends javax.swing.JPanel {
    
    private static EmployeePanel instance;
    public EmployeePanel(String username) {
        initComponents();
        lblAccount.setText(username);
        setupAllRoundedPanels();
        loadRegistrationTable();
        loadUpdateTable();
        instance = this;    // Save instance
    }
    
    // Getter cho instance
    public static EmployeePanel getInstance() {
        return instance;
    }
    
    public void loadRegistrationTable() {
        try {
            Connection con = DBConnection.getCon();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT name, created_at FROM user_details ORDER BY created_at DESC");
            
            DefaultTableModel model = (DefaultTableModel) registrationTable.getModel();
            model.setRowCount(0);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            while (rs.next()) {
                String name = rs.getString("name");
                java.sql.Timestamp regTime = rs.getTimestamp("created_at");
                String formattedTime = regTime != null ? sdf.format(regTime) : "";
                model.addRow(new Object[]{name, formattedTime});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu: " + ex.getMessage(), "Thông báo lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadUpdateTable() {
        try {
            Connection con = DBConnection.getCon();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT name, updated_at FROM user_details WHERE updated_at IS NOT NULL ORDER BY updated_at DESC");
            
            DefaultTableModel model = (DefaultTableModel) updateTable.getModel();
            model.setRowCount(0);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
            while (rs.next()) {
                String name = rs.getString("name");
                java.sql.Timestamp updateTime = rs.getTimestamp("updated_at");
                String formattedTime = updateTime != null ? sdf.format(updateTime) : "";
                model.addRow(new Object[]{name, formattedTime});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi khi tải dữ liệu: " + ex.getMessage(), "Thông báo lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshTables() {
        loadRegistrationTable();
        loadUpdateTable();
    }

    public void onRegistrationSuccess() {
        refreshTables();
    }

    public void onUpdateSuccess() {
        refreshTables();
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

        jScrollPane1 = new javax.swing.JScrollPane();
        registrationTable = new javax.swing.JTable();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        lblAccount = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        btnUserRegistration = new javax.swing.JButton();
        btnViewUser = new javax.swing.JButton();
        btnEditUser = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        updateTable = new javax.swing.JTable();

        setBackground(new java.awt.Color(241, 245, 249));
        setMaximumSize(new java.awt.Dimension(793, 548));
        setMinimumSize(new java.awt.Dimension(793, 548));
        setPreferredSize(new java.awt.Dimension(793, 548));

        registrationTable.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        registrationTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Đăng Ký Mới", "Thời Gian Đăng Ký"
            }
        ));
        registrationTable.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        registrationTable.setMaximumSize(null);
        registrationTable.setMinimumSize(null);
        registrationTable.setPreferredSize(new java.awt.Dimension(350, 550));
        registrationTable.setRowHeight(25);
        registrationTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                registrationTableMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(registrationTable);
        if (registrationTable.getColumnModel().getColumnCount() > 0) {
            registrationTable.getColumnModel().getColumn(0).setPreferredWidth(200);
            registrationTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        }
        ((javax.swing.table.DefaultTableCellRenderer) registrationTable.getTableHeader().getDefaultRenderer())
        .setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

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
        jLabel6.setText("Quản Lý Thông Tin Nhân Viên");

        btnUserRegistration.setBackground(new java.awt.Color(30, 41, 59));
        btnUserRegistration.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnUserRegistration.setForeground(new java.awt.Color(255, 255, 255));
        btnUserRegistration.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/user.png"))); // NOI18N
        btnUserRegistration.setText("Đăng Ký");
        btnUserRegistration.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 18, 1, 1));
        btnUserRegistration.setFocusPainted(false);
        btnUserRegistration.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnUserRegistration.setIconTextGap(17);
        btnUserRegistration.setMaximumSize(new java.awt.Dimension(200, 40));
        btnUserRegistration.setMinimumSize(new java.awt.Dimension(200, 40));
        btnUserRegistration.setPreferredSize(new java.awt.Dimension(200, 40));
        btnUserRegistration.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnUserRegistrationMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnUserRegistrationMouseExited(evt);
            }
        });
        btnUserRegistration.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnUserRegistrationActionPerformed(evt);
            }
        });

        btnViewUser.setBackground(new java.awt.Color(30, 41, 59));
        btnViewUser.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnViewUser.setForeground(new java.awt.Color(255, 255, 255));
        btnViewUser.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/viewuser.png"))); // NOI18N
        btnViewUser.setText("Xem Danh Sách");
        btnViewUser.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 18, 1, 1));
        btnViewUser.setFocusPainted(false);
        btnViewUser.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnViewUser.setIconTextGap(17);
        btnViewUser.setMaximumSize(new java.awt.Dimension(200, 40));
        btnViewUser.setMinimumSize(new java.awt.Dimension(200, 40));
        btnViewUser.setPreferredSize(new java.awt.Dimension(200, 40));
        btnViewUser.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnViewUserMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnViewUserMouseExited(evt);
            }
        });
        btnViewUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewUserActionPerformed(evt);
            }
        });

        btnEditUser.setBackground(new java.awt.Color(30, 41, 59));
        btnEditUser.setFont(new java.awt.Font("SansSerif", 0, 16)); // NOI18N
        btnEditUser.setForeground(new java.awt.Color(255, 255, 255));
        btnEditUser.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/images/edit.png"))); // NOI18N
        btnEditUser.setText("Chỉnh Sửa");
        btnEditUser.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 18, 1, 1));
        btnEditUser.setFocusPainted(false);
        btnEditUser.setHorizontalAlignment(javax.swing.SwingConstants.LEADING);
        btnEditUser.setIconTextGap(17);
        btnEditUser.setMaximumSize(new java.awt.Dimension(200, 40));
        btnEditUser.setMinimumSize(new java.awt.Dimension(200, 40));
        btnEditUser.setPreferredSize(new java.awt.Dimension(200, 40));
        btnEditUser.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnEditUserMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnEditUserMouseExited(evt);
            }
        });
        btnEditUser.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditUserActionPerformed(evt);
            }
        });

        updateTable.setFont(new java.awt.Font("SansSerif", 0, 14)); // NOI18N
        updateTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cập Nhật Mới", "Thời Gian Cập Nhật"
            }
        ));
        updateTable.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        updateTable.setMaximumSize(null);
        updateTable.setMinimumSize(null);
        updateTable.setPreferredSize(new java.awt.Dimension(350, 550));
        updateTable.setRowHeight(25);
        updateTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                updateTableMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(updateTable);
        if (updateTable.getColumnModel().getColumnCount() > 0) {
            updateTable.getColumnModel().getColumn(0).setPreferredWidth(200);
            updateTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        }
        ((javax.swing.table.DefaultTableCellRenderer) updateTable.getTableHeader().getDefaultRenderer())
        .setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel6)
                        .addGap(174, 174, 174))))
            .addGroup(layout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 350, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnUserRegistration, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(52, 52, 52)
                        .addComponent(btnViewUser, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                        .addComponent(btnEditUser, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(44, 44, 44))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel6)
                .addGap(35, 35, 35)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUserRegistration, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnViewUser, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEditUser, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(51, 51, 51)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(55, Short.MAX_VALUE))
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

    private void btnUserRegistrationMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUserRegistrationMouseEntered

    }//GEN-LAST:event_btnUserRegistrationMouseEntered

    private void btnUserRegistrationMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnUserRegistrationMouseExited

    }//GEN-LAST:event_btnUserRegistrationMouseExited

    private void btnUserRegistrationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUserRegistrationActionPerformed
        UserRegistrationForm form = new UserRegistrationForm();
        BDUtility.openForm(UserRegistrationForm.class.getSimpleName(), form);
    }//GEN-LAST:event_btnUserRegistrationActionPerformed

    private void btnViewUserMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnViewUserMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_btnViewUserMouseEntered

    private void btnViewUserMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnViewUserMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_btnViewUserMouseExited

    private void btnViewUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewUserActionPerformed
        BDUtility.openForm(ViewUserForm.class.getSimpleName(), new ViewUserForm());
    }//GEN-LAST:event_btnViewUserActionPerformed

    private void btnEditUserMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnEditUserMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditUserMouseEntered

    private void btnEditUserMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnEditUserMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEditUserMouseExited

    private void btnEditUserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditUserActionPerformed
        BDUtility.openForm(EditUserForm.class.getSimpleName(), new EditUserForm());
    }//GEN-LAST:event_btnEditUserActionPerformed

    private void registrationTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_registrationTableMouseClicked

    }//GEN-LAST:event_registrationTableMouseClicked

    private void updateTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_updateTableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_updateTableMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditUser;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnUserRegistration;
    private javax.swing.JButton btnViewUser;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblAccount;
    private javax.swing.JTable registrationTable;
    private javax.swing.JTable updateTable;
    // End of variables declaration//GEN-END:variables
}
