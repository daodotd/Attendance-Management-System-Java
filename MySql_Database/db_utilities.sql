/* THỰC HIỆN CÁC THAO TÁC CHÍNH TRÊN CƠ SỞ DỮ LIỆU */

/* THAO TÁC XEM DỮ LIỆU, CẤU TRÚC VÀ RÀNG BUỘC */
-- Xem bảng
SELECT * FROM users;
SELECT * FROM user_details;
SELECT * FROM user_attendance;
SELECT * FROM overtime;

-- Xem khóa của các bảng
SHOW KEYS FROM users;
SHOW KEYS FROM user_details;
SHOW KEYS FROM user_attendance;
SHOW KEYS FROM overtime;

/* TRUY VẤN THÔNG TIN CÁC RÀNG BUỘC KHÓA NGOẠI */
-- Hiển thị thông tin về các ràng buộc khóa ngoại trong db
SELECT 
    TABLE_NAME, 
    COLUMN_NAME, 
    CONSTRAINT_NAME, 
    REFERENCED_TABLE_NAME, 
    REFERENCED_COLUMN_NAME
FROM 
    INFORMATION_SCHEMA.KEY_COLUMN_USAGE
WHERE 
    TABLE_SCHEMA = 'attendance_system'
    AND REFERENCED_TABLE_NAME IS NOT NULL;


/* THAO TÁC XÓA DỮ LIỆU VÀ CƠ SỞ DỮ LIỆU */
-- Xóa bảng
DROP TABLE overtime;
DROP TABLE user_attendance;
DROP TABLE user_details;
DROP TABLE users;

-- Xóa db
DROP DATABASE attendance_system;