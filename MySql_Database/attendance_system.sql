/* ATTENDANCE SYSTEM DATABASE */

-- Tạo và sử dụng db
CREATE DATABASE IF NOT EXISTS attendance_system;
USE attendance_system;

/* ===== PHẦN 1: CÁC BẢNG CHÍNH ===== */

-- Bảng user_details - Thông tin chi tiết nhân viên
CREATE TABLE IF NOT EXISTS user_details (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id VARCHAR(20) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    gender VARCHAR(50) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    contact VARCHAR(20) NOT NULL,
    address VARCHAR(500),
    state VARCHAR(100),
    job_title VARCHAR(100),
    image_name VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Bảng users - Thông tin đăng nhập (login)
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100),
    role VARCHAR(20) NOT NULL,
    employee_id VARCHAR(20) UNIQUE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    status BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (employee_id) REFERENCES user_details(employee_id)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- Bảng user_attendance - Thông tin chấm công
CREATE TABLE IF NOT EXISTS user_attendance (
    user_id VARCHAR(20) NOT NULL,
    date DATE NOT NULL,
    check_in DATETIME,
    check_out DATETIME,
    work_duration VARCHAR(100),
    PRIMARY KEY (user_id, date),
    FOREIGN KEY (user_id) REFERENCES user_details(employee_id)
        ON DELETE CASCADE 
        ON UPDATE CASCADE
);

-- Bảng overtime - Thông tin tăng ca
CREATE TABLE IF NOT EXISTS overtime (
    user_id VARCHAR(20) NOT NULL,
    overtime_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    overtime_duration VARCHAR(100),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, overtime_date),
    FOREIGN KEY (user_id) REFERENCES user_details(employee_id)
        ON DELETE CASCADE 
        ON UPDATE CASCADE
);

/* ===== PHẦN 2: CÁC TRIGGER ===== */

-- Trigger tự động tạo employee_id khi thêm nhân viên mới
DELIMITER $$
CREATE TRIGGER generate_employee_id
    BEFORE INSERT ON user_details
    FOR EACH ROW
BEGIN
    DECLARE next_id INT;
    DECLARE formatted_id VARCHAR(20);
    
    -- Lấy số thứ tự tiếp theo từ employee_id cuối cùng
    SELECT COALESCE(MAX(CAST(SUBSTRING(employee_id, 3) AS UNSIGNED)), 0) + 1 
    INTO next_id 
    FROM user_details 
    WHERE employee_id REGEXP '^NV[0-9]+$';
    
    -- Format thành NV + 3 chữ số tăng dần (001, 002, 003...)
    SET formatted_id = CONCAT('NV', LPAD(next_id, 3, '0'));
    
    -- Gán cho NEW.employee_id
    SET NEW.employee_id = formatted_id;
END$$
DELIMITER ;

-- Trigger tính work_duration khi thêm mới dữ liệu chấm công
DELIMITER $$
CREATE TRIGGER calculate_work_duration_insert
    BEFORE INSERT ON user_attendance
    FOR EACH ROW
BEGIN
    DECLARE hours INT;
    DECLARE minutes INT;
    
    IF NEW.check_in IS NOT NULL AND NEW.check_out IS NOT NULL THEN
        SET hours = FLOOR(TIME_TO_SEC(TIMEDIFF(NEW.check_out, NEW.check_in)) / 3600);
        SET minutes = FLOOR((TIME_TO_SEC(TIMEDIFF(NEW.check_out, NEW.check_in)) % 3600) / 60);
        
        SET NEW.work_duration = CONCAT(hours, ':', LPAD(minutes, 2, '0'));
    END IF;
END$$
DELIMITER ;

-- Trigger tính work_duration khi cập nhật dữ liệu chấm công
DELIMITER $$
CREATE TRIGGER calculate_work_duration_update
    BEFORE UPDATE ON user_attendance
    FOR EACH ROW
BEGIN
    DECLARE hours INT;
    DECLARE minutes INT;
    
    IF NEW.check_in IS NOT NULL AND NEW.check_out IS NOT NULL THEN
        SET hours = FLOOR(TIME_TO_SEC(TIMEDIFF(NEW.check_out, NEW.check_in)) / 3600);
        SET minutes = FLOOR((TIME_TO_SEC(TIMEDIFF(NEW.check_out, NEW.check_in)) % 3600) / 60);
        
        SET NEW.work_duration = CONCAT(hours, ':', LPAD(minutes, 2, '0'));
    END IF;
END$$
DELIMITER ;

-- Trigger tự động cập nhật bảng overtime khi có bản ghi chấm công mới trong user_attendance
DELIMITER $$
CREATE TRIGGER auto_update_overtime
    AFTER INSERT ON user_attendance
    FOR EACH ROW
BEGIN
    DECLARE start_time_val TIME;
    DECLARE end_time_val TIME;
    DECLARE duration VARCHAR(100);
    DECLARE hours INT;
    DECLARE minutes INT;

    -- Kiểm tra nếu check_out sau 18:00
    IF TIME(NEW.check_out) > '18:00' THEN
        -- Đặt start_time là 18:00 cố định
        SET start_time_val = '18:00';
        SET end_time_val = TIME(NEW.check_out);
        
        SET hours = FLOOR(TIME_TO_SEC(TIMEDIFF(end_time_val, start_time_val)) / 3600);
        SET minutes = FLOOR((TIME_TO_SEC(TIMEDIFF(end_time_val, start_time_val)) % 3600) / 60);
        
        SET duration = CONCAT(hours, ':', LPAD(minutes, 2, '0'));

        INSERT INTO overtime (user_id, overtime_date, start_time, end_time, overtime_duration)
        VALUES (NEW.user_id, NEW.date, start_time_val, end_time_val, duration)
        ON DUPLICATE KEY UPDATE
            start_time = start_time_val,
            end_time = end_time_val,
            overtime_duration = duration;
    END IF;
END$$
DELIMITER ;

-- Trigger tự động cập nhật bảng overtime khi cập nhật user_attendance
DELIMITER $$
CREATE TRIGGER auto_update_overtime_on_update
    AFTER UPDATE ON user_attendance
    FOR EACH ROW
BEGIN
    DECLARE start_time_val TIME;
    DECLARE end_time_val TIME;
    DECLARE duration VARCHAR(100);
    DECLARE hours INT;
    DECLARE minutes INT;

    -- Kiểm tra nếu check_out mới sau 18:00
    IF TIME(NEW.check_out) > '18:00' THEN
        -- Đặt start_time là 18:00 cố định
        SET start_time_val = '18:00';
        SET end_time_val = TIME(NEW.check_out);
        
        SET hours = FLOOR(TIME_TO_SEC(TIMEDIFF(end_time_val, start_time_val)) / 3600);
        SET minutes = FLOOR((TIME_TO_SEC(TIMEDIFF(end_time_val, start_time_val)) % 3600) / 60);
        
        SET duration = CONCAT(hours, ':', LPAD(minutes, 2, '0'));

        INSERT INTO overtime (user_id, overtime_date, start_time, end_time, overtime_duration)
        VALUES (NEW.user_id, NEW.date, start_time_val, end_time_val, duration)
        ON DUPLICATE KEY UPDATE
            start_time = start_time_val,
            end_time = end_time_val,
            overtime_duration = duration;
    ELSE
        -- Nếu check_out không còn sau 18:00, xóa bản ghi overtime
        DELETE FROM overtime 
        WHERE user_id = NEW.user_id 
        AND overtime_date = NEW.date;
    END IF;
END$$
DELIMITER ;


/* ===== PHẦN 3: INDEXES ĐỂ TỐI ƯU HIỆU SUẤT ===== */

CREATE INDEX idx_attendance_date ON user_attendance(date);
CREATE INDEX idx_attendance_checkin ON user_attendance(check_in);
CREATE INDEX idx_user_details_name ON user_details(name);
CREATE INDEX idx_overtime_date ON overtime(overtime_date);
CREATE INDEX idx_overtime_user ON overtime(user_id);


/* PHẦN 4: CẬP NHẬT VÀ THÊM DỮ LIỆU MẪU */

-- Cập nhật lại dữ liệu overtime hiện có
SET SQL_SAFE_UPDATES = 0;	-- Tắt chế độ Safe Update Mode

UPDATE overtime o
JOIN user_attendance ua ON o.user_id = ua.user_id AND o.overtime_date = ua.date
SET o.start_time = '18:00',
    o.end_time = TIME(ua.check_out),
    o.overtime_duration = CONCAT(
        FLOOR(TIME_TO_SEC(TIMEDIFF(TIME(ua.check_out), '18:00')) / 3600), 
        ':', 
        LPAD(FLOOR((TIME_TO_SEC(TIMEDIFF(TIME(ua.check_out), '18:00')) % 3600) / 60), 2, '0')
    ) 
WHERE TIME(ua.check_out) > '18:00';

UPDATE user_attendance
SET work_duration = CONCAT(
    FLOOR(TIME_TO_SEC(TIMEDIFF(check_out, check_in)) / 3600), 
    ':', 
    LPAD(FLOOR((TIME_TO_SEC(TIMEDIFF(check_out, check_in)) % 3600) / 60), 2, '0')
)
WHERE check_in IS NOT NULL AND check_out IS NOT NULL;

SET SQL_SAFE_UPDATES = 1;	-- Bật chế độ Safe Update Mode

-- Thêm dữ liệu thông tin chi tiết nhân viên cho user admin để login
INSERT INTO user_details (name, gender, email, contact, address, state, job_title) VALUES
('Administrator', 'Nam', 'admin@gmail.com', '0123456789', 'test', 'test', 'System Admin'),
('Nguyễn Đỗ Anh Đào', 'Nữ', 'punmon9x@gmail.com', '0377773056', 'Hiệp Bình Chánh, Thủ Đức', 'Hồ Chí Minh', 'Developer'),
('Nguyễn Thị Tuyết Nhung', 'Nữ', 'nhungbrownie@gmail.com', '0903852639', 'Buôn Ma Thuột', 'DakLak', 'Graphic Designer'),
('Phạm Thị Ánh Nga', 'Nữ', '24410071@ms.uit.edu.vn', '0909090098', 'Quận 2', 'Hồ Chí Minh', 'Tester');

-- Thêm dữ liệu thông tin tài khoản, mật khẩu,... vai trò cho user admin để login
INSERT INTO users (username, password, full_name, role) VALUES 
('admin', 'admin123', 'Administrator', 'ADMIN'),
('daodo', 'daodo123', 'Nguyễn Đỗ Anh Đào', 'ADMIN'),
('nhungbrownie', 'nhungbrownie', 'Nguyễn Thị Tuyết Nhung', 'ADMIN'),
('anhnga', 'anhnga123', 'Phạm Thị Ánh Nga', 'ADMIN');


/* ===== PHẦN 5: QUERY TRUY VẤN THỐNG KÊ ===== */

-- Tính tổng nhân viên - số nhân viên đi làm - số nhân viên vắng mặt - số nhân viên đi trễ - số nhân viên tăng ca Hiện Tại
SELECT 
    (SELECT COUNT(*) FROM user_details) AS total_employees,
    (SELECT COUNT(*) FROM user_attendance WHERE date = CURDATE()) AS employees_present,
    (SELECT COUNT(*) FROM user_details) - (SELECT COUNT(*) FROM user_attendance WHERE date = CURDATE()) AS employees_absent,
    (SELECT COUNT(*) FROM user_attendance WHERE date = CURDATE() AND TIME(check_in) > '08:30:00') AS employees_late,
    (SELECT COUNT(*) FROM overtime WHERE overtime_date = CURDATE()) AS employees_overtime;
   
/* Tính tổng báo cáo theo tháng */
-- Báo cáo tổng hợp chấm công theo tháng cho từng nhân viên (Trừ các ngày Chủ Nhật)
WITH 
working_days AS (
    WITH RECURSIVE dates(date) AS (
        SELECT DATE(CONCAT(YEAR(CURRENT_DATE()), '-', MONTH(CURRENT_DATE()), '-01'))
        UNION ALL
        SELECT date + INTERVAL 1 DAY 
        FROM dates 
        WHERE MONTH(date + INTERVAL 1 DAY) = MONTH(CURRENT_DATE())
    )
    SELECT date
    FROM dates
    WHERE DAYOFWEEK(date) != 1
),
overtime_data AS (
    -- Tính tổng giờ tăng ca của từng nhân viên
    SELECT 
        user_id,
        SUM(SUBSTRING_INDEX(overtime_duration, ':', 1)) AS overtime_hours,
        SUM(SUBSTRING_INDEX(overtime_duration, ':', -1)) AS overtime_minutes,
        CONCAT(
            SUM(SUBSTRING_INDEX(overtime_duration, ':', 1)), 
            ':', 
            LPAD(SUM(SUBSTRING_INDEX(overtime_duration, ':', -1)) % 60, 2, '0')
        ) AS total_overtime_formatted
    FROM overtime
    WHERE 
        MONTH(overtime_date) = MONTH(CURRENT_DATE()) 
        AND YEAR(overtime_date) = YEAR(CURRENT_DATE())
        AND DAYOFWEEK(overtime_date) != 1
    GROUP BY user_id
),
work_data AS (
    -- Tính tổng giờ làm việc của từng nhân viên
    SELECT 
        user_id,
        SUM(SUBSTRING_INDEX(work_duration, ':', 1)) AS work_hours,
        SUM(SUBSTRING_INDEX(work_duration, ':', -1)) AS work_minutes,
        CONCAT(
            SUM(SUBSTRING_INDEX(work_duration, ':', 1)), 
            ':', 
            LPAD(SUM(SUBSTRING_INDEX(work_duration, ':', -1)) % 60, 2, '0')
        ) AS total_work_formatted,
        COUNT(*) AS days_present,
        SUM(CASE WHEN TIME(check_in) > '08:30:00' THEN 1 ELSE 0 END) AS late_days
    FROM user_attendance
    WHERE 
        MONTH(date) = MONTH(CURRENT_DATE()) 
        AND YEAR(date) = YEAR(CURRENT_DATE())
        AND DAYOFWEEK(date) != 1
    GROUP BY user_id
)
SELECT
    ud.employee_id,
    ud.name,
    COALESCE(wd.days_present, 0) AS days_present,
    (SELECT COUNT(*) FROM working_days) - COALESCE(wd.days_present, 0) AS days_absent,
    COALESCE(wd.late_days, 0) AS late_days,
    COALESCE(wd.total_work_formatted, '0:00') AS total_work_hours,
    COALESCE(od.total_overtime_formatted, '0:00') AS total_overtime
FROM 
    user_details ud
LEFT JOIN work_data wd ON ud.employee_id = wd.user_id
LEFT JOIN overtime_data od ON ud.employee_id = od.user_id
ORDER BY ud.employee_id;