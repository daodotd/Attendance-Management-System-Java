package main;

import java.awt.EventQueue;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.logging.Level;
import java.util.logging.Logger;

import main.view.frame.LoginForm;
import main.dao.DBConnection;

/**
 * Main class to launch the Attendance Management System application
 * 
 * @author punmo
 */
public class AttendanceManagementSystem {
    
    private static final Logger LOGGER = Logger.getLogger(AttendanceManagementSystem.class.getName());
    
    private static final String APP_TITLE = "Hệ Thống Quản Lý Chấm Công";
    private static final String APP_VERSION = "1.1.5";
    /**
     * Main method - entry point of the application
     * @param args command line arguments
     */
    public static void main(String[] args) {
        setupLookAndFeel();
        
        // Check database connection
        if (!checkDatabaseConnection()) {
            showErrorAndExit("* Không thể kết nối đến cơ sở dữ liệu.\n* Vui lòng kiểm tra:\n  - MySQL Server đã được khởi động\n  - Cơ sở dữ liệu 'attendance_system' đã tồn tại\n  - Thông tin kết nối trong DBConnection.java");
            return;
        }
        
        // Launch the application in the Event Dispatch Thread
        EventQueue.invokeLater(() -> {
            try {
                LoginForm loginForm = new LoginForm();
                loginForm.setTitle("Hệ Thống Quản Lý Chấm Công - Đăng Nhập");
                loginForm.setVisible(true);
                LOGGER.info("Ứng dụng đã khởi chạy thành công");
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Lỗi khởi chạy ứng dụng", e);
                showErrorAndExit("Lỗi khởi chạy ứng dụng: " + e.getMessage());
            }
        });
    }
    
    /**
     * Set up the Look and Feel for the application
     */
    private static void setupLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    LOGGER.info("Đã thiết lập Nimbus Look and Feel");
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException ex) {
            LOGGER.log(Level.WARNING, "Không thể thiết lập Look and Feel, sử dụng mặc định", ex);
        }
    }
    
    /**
     * Check database connection
     * @return true if connection is successful, false otherwise
     */
    private static boolean checkDatabaseConnection() {
        try (Connection conn = DBConnection.getCon()) {
            if (conn != null && !conn.isClosed()) {
                LOGGER.info("Kết nối cơ sở dữ liệu thành công");
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Lỗi kết nối cơ sở dữ liệu", e);
        }
        return false;
    }
    
    /**
     * Display error message and exit the application
     * @param message error message
     */
    private static void showErrorAndExit(String message) {
        JOptionPane.showMessageDialog(
            null, 
            message, 
            "Lỗi Khởi Chạy Ứng Dụng", 
            JOptionPane.ERROR_MESSAGE
        );
        LOGGER.log(Level.SEVERE, "\u1ee8ng d\u1ee5ng tho\u00e1t do l\u1ed7i: {0}", message);
        System.exit(1);
    }
    
    
    /**
     * Get application version
     * @return application version string
     */
    public static String getVersion() {
        return APP_VERSION;
    }
    
    /**
     * Get application title
     * @return application title
     */
    public static String getAppTitle() {
        return APP_TITLE;
    }
}