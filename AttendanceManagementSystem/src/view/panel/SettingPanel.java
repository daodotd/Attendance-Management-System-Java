package main.view.panel;

import main.view.frame.LoginForm;
import java.awt.*;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import main.dao.UserDAO;
import model.User;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import main.dao.DBConnection;

public class SettingPanel extends javax.swing.JPanel {
    
    private final UserDAO userDAO = new UserDAO();
    private final String currentUsername;
    private User currentUser;
    private Map<String, String> employeeMap = new HashMap<>();
    
    public SettingPanel(String username) {
        this.currentUsername = username;
        initComponents();
        lblAccount.setText(username);
        setupAllRoundedPanels();
        setupComboBoxes();
        initializeComponents();
        loadUserData();
        updateRoleBasedAccess();
    }

    private void initializeComponents() {
        // Initialize role combo box
        cboRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "ADMIN", "MANAGER", "USER" }));
        
        // Get current user details
        currentUser = getCurrentUser();
        if (currentUser != null) {
            lblAccount.setText(currentUser.getUsername() + " (" + currentUser.getRole() + ")");
        }
    }

    private void setupComboBoxes() {
        cboName.setEditable(true);
        cboEmployeeId.setEditable(true);
        
        // Load employee data
        loadEmployeeData();
        
        setupComboListeners();
    }
    
    private void loadEmployeeData() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DBConnection.getCon();
            String query = "SELECT name, employee_id FROM user_details ORDER BY name";
            pstmt = conn.prepareStatement(query);
            rs = pstmt.executeQuery();
            
            ArrayList<String> names = new ArrayList<>();
            ArrayList<String> ids = new ArrayList<>();
            employeeMap.clear();
            
            while (rs.next()) {
                String name = rs.getString("name");
                String employeeId = rs.getString("employee_id");
                
                names.add(name);
                ids.add(employeeId);
                
                // Store mappings
                employeeMap.put(name, employeeId);
                employeeMap.put(employeeId, name);
            }
            
            // Set models for combo boxes
            cboName.setModel(new DefaultComboBoxModel<>(names.toArray(new String[0])));
            cboEmployeeId.setModel(new DefaultComboBoxModel<>(ids.toArray(new String[0])));
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Lỗi khi tải dữ liệu nhân viên: " + ex.getMessage(), 
                "Thông báo lỗi", 
                JOptionPane.ERROR_MESSAGE);
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                System.out.println("Lỗi khi đóng kết nối: " + ex.getMessage());
            }
        }
    }
    
    private void setupComboListeners() {
        // Get editor component for each combo box
        JTextField nameEditor = (JTextField) cboName.getEditor().getEditorComponent();
        JTextField idEditor = (JTextField) cboEmployeeId.getEditor().getEditorComponent();
        
        // Flag to prevent infinite update loops
        final boolean[] updating = {false};
        
        // Add listener for name combo box
        nameEditor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateEmployeeId();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                updateEmployeeId();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                updateEmployeeId();
            }
            
            private void updateEmployeeId() {
                if (!updating[0]) {
                    updating[0] = true;
                    String selectedName = nameEditor.getText();
                    String employeeId = employeeMap.get(selectedName);
                    
                    if (employeeId != null) {
                        cboEmployeeId.setSelectedItem(employeeId);
                    } else {
                        // Clear employee ID if name not found
                        cboEmployeeId.setSelectedItem("");
                    }
                    updating[0] = false;
                }
            }
        });
        
        // Add listener for employee ID combo box
        idEditor.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateName();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                updateName();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                updateName();
            }
            
            private void updateName() {
                if (!updating[0]) {
                    updating[0] = true;
                    String selectedId = idEditor.getText();
                    String name = employeeMap.get(selectedId);
                    
                    if (name != null) {
                        cboName.setSelectedItem(name);
                    } else {
                        // Clear name if ID not found
                        cboName.setSelectedItem("");
                    }
                    updating[0] = false;
                }
            }
        });
        
        // Add listeners for selection changes
        cboName.addActionListener(e -> {
            if (!updating[0] && cboName.getSelectedItem() != null) {
                updating[0] = true;
                String selectedName = cboName.getSelectedItem().toString();
                String employeeId = employeeMap.get(selectedName);
                
                if (employeeId != null) {
                    cboEmployeeId.setSelectedItem(employeeId);
                }
                updating[0] = false;
            }
        });
        
        cboEmployeeId.addActionListener(e -> {
            if (!updating[0] && cboEmployeeId.getSelectedItem() != null) {
                updating[0] = true;
                String selectedId = cboEmployeeId.getSelectedItem().toString();
                String name = employeeMap.get(selectedId);
                
                if (name != null) {
                    cboName.setSelectedItem(name);
                }
                updating[0] = false;
            }
        });
    }

    private User getCurrentUser() {
        // Fetch user details based on username
        List<User> users = userDAO.getAllUsers();
        for (User user : users) {
            if (user.getUsername().equals(currentUsername)) {
                return user;
            }
        }
        return null;
    }

    private void updateRoleBasedAccess() {
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) {
            txtAccount.setEnabled(false);
            cboName.setEnabled(false);
            cboEmployeeId.setEnabled(false);
            cboRole.setEnabled(false);
            passwordField.setEnabled(false);
            btnRegister.setEnabled(false);
        } else {
            txtAccount.setEnabled(true);
            cboName.setEnabled(true);
            cboEmployeeId.setEnabled(true);
            cboRole.setEnabled(true);
            passwordField.setEnabled(true);
            btnRegister.setEnabled(true);
        }
    }

    private void loadUserData() {
        List<User> users = userDAO.getAllUsers();
        DefaultTableModel model = (DefaultTableModel) userTable.getModel();
        model.setRowCount(0); // Clear existing data

        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");

        for (User user : users) {
            String formattedCreatedAt = user.getCreatedAt() != null ? 
                dateFormat.format(user.getCreatedAt()) : "";

            String formattedLastLogin = user.getLastLogin() != null ? 
                dateFormat.format(user.getLastLogin()) : "";

            model.addRow(new Object[]{
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getRole(),
                formattedCreatedAt,
                formattedLastLogin      // Add last_login to the table
            });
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

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        lblAccount = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        RegistrationUserPanel = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        cboRole = new javax.swing.JComboBox<>();
        btnRegister = new javax.swing.JButton();
        txtAccount = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        passwordField = new javax.swing.JPasswordField();
        cboName = new javax.swing.JComboBox<>();
        cboEmployeeId = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        ChangeUserPanel = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        txtName = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        btnSave = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        passwordFieldOld = new javax.swing.JPasswordField();
        passwordFieldNew = new javax.swing.JPasswordField();
        passwordFieldConfirm = new javax.swing.JPasswordField();
        btnDel = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        userTable = new javax.swing.JTable();

        setBackground(new java.awt.Color(241, 245, 249));
        setMaximumSize(new java.awt.Dimension(793, 548));
        setMinimumSize(new java.awt.Dimension(793, 548));
        setPreferredSize(new java.awt.Dimension(793, 548));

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

        jLabel6.setFont(new java.awt.Font("SansSerif", 0, 32)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(102, 102, 102));
        jLabel6.setText("Cài Đặt Tài Khoản");

        RegistrationUserPanel.setMaximumSize(new java.awt.Dimension(330, 300));
        RegistrationUserPanel.setMinimumSize(new java.awt.Dimension(330, 300));
        RegistrationUserPanel.setOpaque(false);
        RegistrationUserPanel.setPreferredSize(new java.awt.Dimension(330, 300));

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel8.setText("Vai Trò");

        cboRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboRole.setMaximumSize(new java.awt.Dimension(200, 30));
        cboRole.setMinimumSize(new java.awt.Dimension(200, 30));
        cboRole.setPreferredSize(new java.awt.Dimension(200, 30));
        cboRole.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboRoleActionPerformed(evt);
            }
        });

        btnRegister.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnRegister.setText("Đăng Ký");
        btnRegister.setMaximumSize(new java.awt.Dimension(100, 30));
        btnRegister.setMinimumSize(new java.awt.Dimension(100, 30));
        btnRegister.setPreferredSize(new java.awt.Dimension(100, 30));
        btnRegister.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegisterActionPerformed(evt);
            }
        });

        txtAccount.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtAccount.setMaximumSize(new java.awt.Dimension(200, 30));
        txtAccount.setMinimumSize(new java.awt.Dimension(200, 30));
        txtAccount.setPreferredSize(new java.awt.Dimension(200, 30));
        txtAccount.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtAccountActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel4.setText("Tài Khoản");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel3.setText("Họ tên");

        jLabel10.setFont(new java.awt.Font("SansSerif", 0, 24)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(102, 102, 102));
        jLabel10.setText("Tạo Tài Khoản Mới");

        jLabel13.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel13.setText("Mật Khẩu");

        passwordField.setMaximumSize(new java.awt.Dimension(200, 30));
        passwordField.setMinimumSize(new java.awt.Dimension(200, 30));
        passwordField.setPreferredSize(new java.awt.Dimension(200, 30));
        passwordField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                passwordFieldActionPerformed(evt);
            }
        });

        cboName.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboName.setMaximumSize(new java.awt.Dimension(200, 30));
        cboName.setMinimumSize(new java.awt.Dimension(200, 30));
        cboName.setPreferredSize(new java.awt.Dimension(200, 30));
        cboName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboNameActionPerformed(evt);
            }
        });

        cboEmployeeId.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboEmployeeId.setMaximumSize(new java.awt.Dimension(200, 30));
        cboEmployeeId.setMinimumSize(new java.awt.Dimension(200, 30));
        cboEmployeeId.setPreferredSize(new java.awt.Dimension(200, 30));
        cboEmployeeId.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cboEmployeeIdActionPerformed(evt);
            }
        });

        jLabel14.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel14.setText("Mã NV");

        javax.swing.GroupLayout RegistrationUserPanelLayout = new javax.swing.GroupLayout(RegistrationUserPanel);
        RegistrationUserPanel.setLayout(RegistrationUserPanelLayout);
        RegistrationUserPanelLayout.setHorizontalGroup(
            RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(RegistrationUserPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, RegistrationUserPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel10)
                        .addGap(60, 60, 60))
                    .addGroup(RegistrationUserPanelLayout.createSequentialGroup()
                        .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(RegistrationUserPanelLayout.createSequentialGroup()
                                .addComponent(jLabel14)
                                .addGap(43, 43, 43)
                                .addComponent(cboEmployeeId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(RegistrationUserPanelLayout.createSequentialGroup()
                                    .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel8)
                                        .addComponent(jLabel3))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(cboRole, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(cboName, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, RegistrationUserPanelLayout.createSequentialGroup()
                                    .addComponent(jLabel13)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(passwordField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, RegistrationUserPanelLayout.createSequentialGroup()
                                    .addComponent(jLabel4)
                                    .addGap(18, 18, 18)
                                    .addComponent(txtAccount, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                        .addContainerGap(33, Short.MAX_VALUE))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, RegistrationUserPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(78, 78, 78))
        );
        RegistrationUserPanelLayout.setVerticalGroup(
            RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(RegistrationUserPanelLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtAccount, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(18, 18, 18)
                .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel13)
                    .addComponent(passwordField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboEmployeeId, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel14))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addGroup(RegistrationUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cboRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        ChangeUserPanel.setMaximumSize(new java.awt.Dimension(330, 300));
        ChangeUserPanel.setMinimumSize(new java.awt.Dimension(330, 300));
        ChangeUserPanel.setOpaque(false);
        ChangeUserPanel.setPreferredSize(new java.awt.Dimension(330, 300));

        jLabel11.setFont(new java.awt.Font("SansSerif", 0, 24)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(102, 102, 102));
        jLabel11.setText("Thay Đổi Thông Tin");

        txtName.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtName.setMaximumSize(new java.awt.Dimension(200, 30));
        txtName.setMinimumSize(new java.awt.Dimension(200, 30));
        txtName.setPreferredSize(new java.awt.Dimension(200, 30));
        txtName.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNameActionPerformed(evt);
            }
        });

        jLabel12.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel12.setText("Họ Tên");

        btnSave.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnSave.setText("Lưu");
        btnSave.setMaximumSize(new java.awt.Dimension(100, 30));
        btnSave.setMinimumSize(new java.awt.Dimension(100, 30));
        btnSave.setPreferredSize(new java.awt.Dimension(100, 30));
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel5.setText("Mật Khẩu mới");

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel7.setText("Mật Khẩu cũ");

        jLabel9.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel9.setText("Nhập lại");

        passwordFieldOld.setMaximumSize(new java.awt.Dimension(200, 30));
        passwordFieldOld.setMinimumSize(new java.awt.Dimension(200, 30));
        passwordFieldOld.setPreferredSize(new java.awt.Dimension(200, 30));
        passwordFieldOld.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                passwordFieldOldActionPerformed(evt);
            }
        });

        passwordFieldNew.setMaximumSize(new java.awt.Dimension(200, 30));
        passwordFieldNew.setMinimumSize(new java.awt.Dimension(200, 30));
        passwordFieldNew.setPreferredSize(new java.awt.Dimension(200, 30));
        passwordFieldNew.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                passwordFieldNewActionPerformed(evt);
            }
        });

        passwordFieldConfirm.setMaximumSize(new java.awt.Dimension(200, 30));
        passwordFieldConfirm.setMinimumSize(new java.awt.Dimension(200, 30));
        passwordFieldConfirm.setPreferredSize(new java.awt.Dimension(200, 30));
        passwordFieldConfirm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                passwordFieldConfirmActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout ChangeUserPanelLayout = new javax.swing.GroupLayout(ChangeUserPanel);
        ChangeUserPanel.setLayout(ChangeUserPanelLayout);
        ChangeUserPanelLayout.setHorizontalGroup(
            ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ChangeUserPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ChangeUserPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jLabel11)
                        .addGap(56, 56, 56))
                    .addGroup(ChangeUserPanelLayout.createSequentialGroup()
                        .addGroup(ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel12)
                            .addComponent(jLabel7)
                            .addComponent(jLabel5)
                            .addComponent(jLabel9))
                        .addGap(15, 15, 15)
                        .addGroup(ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtName, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(passwordFieldOld, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(passwordFieldNew, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(passwordFieldConfirm, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap(9, Short.MAX_VALUE))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, ChangeUserPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(55, 55, 55))
        );
        ChangeUserPanelLayout.setVerticalGroup(
            ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ChangeUserPanelLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jLabel11)
                .addGap(10, 10, 10)
                .addGroup(ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12))
                .addGap(18, 18, 18)
                .addGroup(ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(passwordFieldOld, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(passwordFieldNew, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(ChangeUserPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(passwordFieldConfirm, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30))
        );

        btnDel.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        btnDel.setText("Xóa");
        btnDel.setMaximumSize(new java.awt.Dimension(100, 30));
        btnDel.setMinimumSize(new java.awt.Dimension(100, 30));
        btnDel.setPreferredSize(new java.awt.Dimension(100, 30));
        btnDel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelActionPerformed(evt);
            }
        });

        userTable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tài Khoản", "Họ Tên", "Vai Trò", "Ngày Tạo", "Đăng Nhập cuối"
            }
        ));
        userTable.setRowHeight(25);
        jScrollPane1.setViewportView(userTable);
        if (userTable.getColumnModel().getColumnCount() > 0) {
            userTable.getColumnModel().getColumn(0).setPreferredWidth(40);
            userTable.getColumnModel().getColumn(1).setPreferredWidth(90);
            userTable.getColumnModel().getColumn(2).setPreferredWidth(150);
            userTable.getColumnModel().getColumn(3).setPreferredWidth(95);
            userTable.getColumnModel().getColumn(4).setPreferredWidth(110);
            userTable.getColumnModel().getColumn(5).setPreferredWidth(110);
        }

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
                        .addGap(270, 270, 270)
                        .addComponent(jLabel6)
                        .addGap(264, 264, 264))))
            .addGroup(layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(RegistrationUserPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(ChangeUserPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(35, 35, 35))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 595, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnDel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(49, 49, 49))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel6)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(9, 9, 9)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(RegistrationUserPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(ChangeUserPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addComponent(btnDel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(13, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.dispose();
        }
        // Display Login Form
        LoginForm loginForm = new LoginForm();
        loginForm.setVisible(true);
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void txtAccountActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtAccountActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtAccountActionPerformed

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegisterActionPerformed
        String username = txtAccount.getText().trim();
        String password = new String(passwordField.getPassword());
        
        // Get the full name from the combo box
        String fullName = cboName.getSelectedItem() != null ? cboName.getSelectedItem().toString().trim() : "";
        
        String role = cboRole.getSelectedItem().toString();
        
        // Input validation
        if (username.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng điền đầy đủ thông tin!", 
                "Cảnh báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Check if username exists
        if (userDAO.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, 
                "Tên tài khoản đã tồn tại!", 
                "Cảnh báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Create new user with the entered password
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(password);      // Use the password from the password field
        newUser.setFullName(fullName);
        newUser.setRole(role);
        newUser.setStatus(true);
        
        if (userDAO.addUser(newUser)) {
            JOptionPane.showMessageDialog(this, 
                "Tạo tài khoản thành công!", 
                "Thông báo", 
                JOptionPane.INFORMATION_MESSAGE);
            loadUserData();     // Refresh table
            txtAccount.setText("");
            passwordField.setText("");
            // Reset combo boxes
            if (cboName.getItemCount() > 0) cboName.setSelectedIndex(0);
            if (cboEmployeeId.getItemCount() > 0) cboEmployeeId.setSelectedIndex(0);
            cboRole.setSelectedIndex(0);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Tạo tài khoản thất bại!", 
                "Thông báo lỗi", 
                JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnRegisterActionPerformed
   
    private void txtNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNameActionPerformed

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        String fullName = txtName.getText().trim();
        // Take password from JPasswordField
        String oldPassword = new String(passwordFieldOld.getPassword());
        String newPassword = new String(passwordFieldNew.getPassword());
        String confirmPassword = new String(passwordFieldConfirm.getPassword());
        
        if (!fullName.isEmpty() && oldPassword.isEmpty() && newPassword.isEmpty() && confirmPassword.isEmpty()) {
            if (currentUser != null) {
                currentUser.setFullName(fullName);
                if (userDAO.updateUser(currentUser)) {
                    JOptionPane.showMessageDialog(this, 
                        "Cập nhật họ tên thành công!", 
                        "Thông báo", 
                        JOptionPane.INFORMATION_MESSAGE);
                    txtName.setText("");
                    loadUserData();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Cập nhật họ tên thất bại!", 
                        "Thông báo lỗi", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
            return;
        }
        
        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng nhập đầy đủ thông tin mật khẩu!", 
                "Cảnh báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Comfirm Old Password
        User authenticatedUser = userDAO.authenticate(currentUsername, oldPassword);
        if (authenticatedUser == null) {
            JOptionPane.showMessageDialog(this, 
                "Mật khẩu cũ không đúng!", 
                "Thông báo lỗi", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
            
        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, 
                "Mật khẩu mới và xác nhận mật khẩu không khớp!", 
                "Thông báo lỗi", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Update user information
        if (currentUser != null) {
            if (!fullName.isEmpty()) {
                currentUser.setFullName(fullName);
            }
            currentUser.setPassword(newPassword);
            
            if (userDAO.updateUser(currentUser)) {
                JOptionPane.showMessageDialog(this, 
                    "Cập nhật thông tin thành công!", 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
                // Clear fields
                txtName.setText("");
                passwordFieldOld.setText("");
                passwordFieldNew.setText("");
                passwordFieldConfirm.setText("");
                loadUserData();     // Refresh table
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Cập nhật thông tin thất bại!", 
                    "Thông báo lỗi", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnSaveActionPerformed

    private void btnDelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelActionPerformed
        // Check if current user is admin
        if (currentUser == null || !currentUser.getRole().equals("ADMIN")) {
            JOptionPane.showMessageDialog(this, 
                "Bạn không có quyền để thực hiện hành động này!", 
                "Cảnh báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get selected row from userTable
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng chọn một tài khoản để xóa!", 
                "Cảnh báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get user ID from selected row
        int userId = (int) userTable.getValueAt(selectedRow, 0);
        String username = (String) userTable.getValueAt(selectedRow, 1);

        // Prevent admin from deleting their own account
        if (username.equals(currentUsername)) {
            JOptionPane.showMessageDialog(this, 
                "Không thể xóa tài khoản của chính bạn!", 
                "Cảnh báo", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirm deletion
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Bạn có chắc muốn xóa tài khoản " + username + "?", 
            "Xác nhận xóa", 
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Delete user from database
            if (userDAO.deleteUser(userId)) {
                JOptionPane.showMessageDialog(this, 
                    "Xóa tài khoản thành công!", 
                    "Thông báo", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadUserData();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Xóa tài khoản thất bại!", 
                    "Thông báo lỗi", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnDelActionPerformed

    private void passwordFieldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passwordFieldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_passwordFieldActionPerformed

    private void passwordFieldOldActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passwordFieldOldActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_passwordFieldOldActionPerformed

    private void passwordFieldNewActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passwordFieldNewActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_passwordFieldNewActionPerformed

    private void passwordFieldConfirmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_passwordFieldConfirmActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_passwordFieldConfirmActionPerformed

    private void userTableMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userTableMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_userTableMouseClicked

    private void cboNameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboRole1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboRole1ActionPerformed

    private void cboEmployeeIdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboRole2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboRole2ActionPerformed

//GEN-FIRST:event_cboNameActionPerformed
//GEN-LAST:event_cboNameActionPerformed

//GEN-FIRST:event_cboEmployeeIdActionPerformed
 
//GEN-LAST:event_cboEmployeeIdActionPerformed

    private void cboRoleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboRoleActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboRoleActionPerformed
    
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel ChangeUserPanel;
    private javax.swing.JPanel RegistrationUserPanel;
    private javax.swing.JButton btnDel;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnRegister;
    private javax.swing.JButton btnSave;
    private javax.swing.JComboBox<String> cboEmployeeId;
    private javax.swing.JComboBox<String> cboName;
    private javax.swing.JComboBox<String> cboRole;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAccount;
    private javax.swing.JPasswordField passwordField;
    private javax.swing.JPasswordField passwordFieldConfirm;
    private javax.swing.JPasswordField passwordFieldNew;
    private javax.swing.JPasswordField passwordFieldOld;
    private javax.swing.JTextField txtAccount;
    private javax.swing.JTextField txtName;
    private javax.swing.JTable userTable;
    // End of variables declaration//GEN-END:variables
}
