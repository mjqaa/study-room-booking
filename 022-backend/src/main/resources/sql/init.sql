USE study_room;

-- User table
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) UNIQUE NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `real_name` VARCHAR(50) NOT NULL,
    `department` VARCHAR(100),
    `grade` VARCHAR(20),
    `phone` VARCHAR(20),
    `credit_score` INT DEFAULT 100,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0
);

-- Study room table
CREATE TABLE IF NOT EXISTS `study_room` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `room_name` VARCHAR(100) NOT NULL,
    `floor_number` INT NOT NULL,
    `capacity` INT NOT NULL,
    `open_time` TIME NOT NULL,
    `close_time` TIME NOT NULL,
    `description` TEXT,
    `status` TINYINT DEFAULT 1,
    `deleted` TINYINT DEFAULT 0
);

-- Seat table
CREATE TABLE IF NOT EXISTS `seat` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `room_id` BIGINT NOT NULL,
    `seat_number` VARCHAR(20) NOT NULL,
    `seat_type` TINYINT DEFAULT 1,
    `seat_status` TINYINT DEFAULT 1,
    `x_coordinate` DECIMAL(10,2),
    `y_coordinate` DECIMAL(10,2),
    `deleted` TINYINT DEFAULT 0,
    FOREIGN KEY (`room_id`) REFERENCES `study_room`(`id`),
    UNIQUE KEY `uk_room_seat` (`room_id`, `seat_number`)
);

-- Reservation table
CREATE TABLE IF NOT EXISTS `reservation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `seat_id` BIGINT NOT NULL,
    `reservation_time` DATETIME NOT NULL,
    `start_time` DATETIME NOT NULL,
    `end_time` DATETIME NOT NULL,
    `check_in_time` DATETIME,
    `actual_end_time` DATETIME,
    `status` TINYINT DEFAULT 1,
    `qrcode_content` VARCHAR(255),
    `deleted` TINYINT DEFAULT 0,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`seat_id`) REFERENCES `seat`(`id`)
);

-- Credit record table
CREATE TABLE IF NOT EXISTS `credit_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `score_change` INT NOT NULL,
    `change_reason` VARCHAR(100) NOT NULL,
    `related_type` VARCHAR(50),
    `related_id` BIGINT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
);

-- Usage statistics table
CREATE TABLE IF NOT EXISTS `usage_statistics` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `room_id` BIGINT NOT NULL,
    `stat_date` DATE NOT NULL,
    `total_reservations` INT DEFAULT 0,
    `actual_checkins` INT DEFAULT 0,
    `peak_hour` TIME,
    `usage_rate` DECIMAL(5,2) DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    FOREIGN KEY (`room_id`) REFERENCES `study_room`(`id`)
);

-- System config table
CREATE TABLE IF NOT EXISTS `system_config` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `config_key` VARCHAR(100) UNIQUE NOT NULL,
    `config_value` TEXT NOT NULL,
    `description` VARCHAR(255),
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0
);

-- Insert system config
INSERT IGNORE INTO `system_config` (`config_key`, `config_value`, `description`) VALUES
('reservation_max_hours', '4', 'Max reservation hours per time'),
('reservation_max_days', '2', 'Max advance reservation days'),
('check_in_timeout_minutes', '15', 'Check-in timeout minutes'),
('credit_score_initial', '100', 'Initial credit score'),
('credit_score_checkin_reward', '2', 'Check-in reward score'),
('credit_score_no_show_penalty', '5', 'No-show penalty score'),
('credit_score_early_leave_penalty', '2', 'Early leave penalty score'),
('credit_score_limit_restricted', '60', 'Restricted reservation credit score threshold'),
('credit_score_limit_banned', '30', 'Banned reservation credit score threshold');

-- Insert or update study room sample data (Chinese names)
-- 如果自习室记录已存在，更新为中文名称；如果不存在，则插入新记录
INSERT INTO `study_room` (`id`, `room_name`, `floor_number`, `capacity`, `open_time`, `close_time`, `description`, `status`, `deleted`) VALUES
(1, '图书馆一楼阅览室', 1, 80, '08:00:00', '22:00:00', '一楼大型阅览室，座位充足，环境舒适', 1, 0),
(2, '图书馆二楼电子阅览室', 2, 60, '08:00:00', '22:00:00', '配备电源插座的电子阅览室，适合携带笔记本电脑', 1, 0),
(3, '图书馆三楼A区（静音学习区）', 3, 40, '08:00:00', '22:00:00', '静音学习区，禁止交谈，适合深度专注学习', 1, 0),
(4, '图书馆三楼B区（普通学习区）', 3, 40, '08:00:00', '22:00:00', '普通学习区，允许低声讨论', 1, 0),
(5, '图书馆四楼考研专区', 4, 50, '07:00:00', '23:00:00', '考研备考专用区，学习氛围浓厚', 1, 0)
ON DUPLICATE KEY UPDATE
    `room_name` = VALUES(`room_name`),
    `floor_number` = VALUES(`floor_number`),
    `capacity` = VALUES(`capacity`),
    `open_time` = VALUES(`open_time`),
    `close_time` = VALUES(`close_time`),
    `description` = VALUES(`description`),
    `status` = VALUES(`status`);

-- Insert seat sample data
INSERT IGNORE INTO `seat` (`room_id`, `seat_number`, `seat_type`, `seat_status`, `x_coordinate`, `y_coordinate`) VALUES
-- Library 1st Floor
(1, 'A01', 1, 1, 10.5, 15.2),
(1, 'A02', 1, 1, 10.5, 25.4),
(1, 'A03', 2, 1, 10.5, 35.6),
(1, 'A04', 2, 1, 20.8, 15.2),
(1, 'A05', 2, 1, 20.8, 25.4),
(1, 'A06', 1, 1, 20.8, 35.6),
(1, 'B01', 3, 1, 31.1, 15.2),
(1, 'B02', 3, 1, 31.1, 25.4),
(1, 'B03', 3, 1, 31.1, 35.6),
(1, 'B04', 3, 1, 41.4, 15.2),

-- Library 2nd Floor
(2, 'C01', 2, 1, 12.0, 16.0),
(2, 'C02', 2, 1, 12.0, 26.0),
(2, 'C03', 2, 1, 12.0, 36.0),
(2, 'C04', 2, 1, 22.0, 16.0),
(2, 'C05', 2, 1, 22.0, 26.0),
(2, 'C06', 2, 1, 22.0, 36.0),

-- Library 3rd Floor A
(3, 'D01', 3, 1, 11.0, 15.5),
(3, 'D02', 3, 1, 11.0, 25.5),
(3, 'D03', 3, 1, 21.5, 15.5),
(3, 'D04', 3, 1, 21.5, 25.5),

-- Library 3rd Floor B
(4, 'E01', 1, 1, 13.0, 17.0),
(4, 'E02', 1, 1, 13.0, 27.0),
(4, 'E03', 2, 1, 23.0, 17.0),
(4, 'E04', 2, 1, 23.0, 27.0),

-- Library 4th Floor
(5, 'F01', 3, 1, 14.0, 18.0),
(5, 'F02', 3, 1, 14.0, 28.0),
(5, 'F03', 3, 1, 24.0, 18.0),
(5, 'F04', 3, 1, 24.0, 28.0),
(5, 'F05', 2, 1, 34.0, 18.0),
(5, 'F06', 2, 1, 34.0, 28.0);

-- Study duration table
CREATE TABLE IF NOT EXISTS `study_duration` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `reservation_id` BIGINT,
    `start_time` DATETIME NOT NULL,
    `end_time` DATETIME NOT NULL,
    `duration` INT NOT NULL,
    `date` DATETIME NOT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`reservation_id`) REFERENCES `reservation`(`id`)
);

-- Create indexes (already created)

-- Announcement table
CREATE TABLE IF NOT EXISTS `announcement` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `title` VARCHAR(255) NOT NULL,
    `content` TEXT NOT NULL,
    `create_by` BIGINT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `status` INT DEFAULT 1,
    `deleted` INT DEFAULT 0
);

-- Evaluation table
CREATE TABLE IF NOT EXISTS `evaluation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `room_id` BIGINT NOT NULL,
    `score` INT NOT NULL,
    `content` TEXT,
    `status` INT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`room_id`) REFERENCES `study_room`(`id`)
);

-- Feedback table
CREATE TABLE IF NOT EXISTS `feedback` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `room_id` BIGINT NOT NULL,
    `type` VARCHAR(50) NOT NULL,
    `content` TEXT NOT NULL,
    `image_path` VARCHAR(255),
    `status` VARCHAR(20) DEFAULT '待处理',
    `handler_id` BIGINT,
    `handle_result` TEXT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `handle_time` DATETIME,
    `deleted` TINYINT DEFAULT 0,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    FOREIGN KEY (`room_id`) REFERENCES `study_room`(`id`)
);

-- Study group table
CREATE TABLE IF NOT EXISTS `study_group` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `group_name` VARCHAR(100) NOT NULL,
    `description` TEXT,
    `created_by` BIGINT NOT NULL,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    FOREIGN KEY (`created_by`) REFERENCES `user`(`id`)
);

-- Group member table
CREATE TABLE IF NOT EXISTS `group_member` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `group_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `role` TINYINT DEFAULT 2,
    `join_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `status` TINYINT DEFAULT 1,
    `deleted` TINYINT DEFAULT 0,
    FOREIGN KEY (`group_id`) REFERENCES `study_group`(`id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    UNIQUE KEY `uk_group_user` (`group_id`, `user_id`)
);