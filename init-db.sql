-- =====================================================================
-- SPACE CODER - COMPLETE MICROSERVICES DATABASE INITIALIZATION SCRIPT
-- =====================================================================

-- =====================================================================
-- 1. AUTH SERVICE DATABASE (spacecoder_auth_db)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS `spacecoder_auth_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `spacecoder_auth_db`;

CREATE TABLE IF NOT EXISTS `roles` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `first_name` VARCHAR(50) NOT NULL,
    `last_name` VARCHAR(50) NOT NULL,
    `enabled` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `user_roles` (
    `user_id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL,
    PRIMARY KEY (`user_id`, `role_id`),
    CONSTRAINT `fk_user_roles_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_user_roles_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `refresh_tokens` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT NOT NULL,
    `token` VARCHAR(255) NOT NULL UNIQUE,
    `expiry_date` TIMESTAMP NOT NULL,
    `revoked` BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT `fk_refresh_tokens_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Seed Default Roles
INSERT INTO `roles` (`name`) VALUES ('ROLE_ADMIN') ON DUPLICATE KEY UPDATE `name`=`name`;
INSERT INTO `roles` (`name`) VALUES ('ROLE_ORGANIZER') ON DUPLICATE KEY UPDATE `name`=`name`;
INSERT INTO `roles` (`name`) VALUES ('ROLE_PARTICIPANT') ON DUPLICATE KEY UPDATE `name`=`name`;

-- Seed Default Admin User (Password: Admin@123 -> BCrypt: $2a$10$w4rU... or hashed in app)
-- Username: admin, Email: admin@spacecoder.com
INSERT INTO `users` (`id`, `username`, `email`, `password`, `first_name`, `last_name`, `enabled`)
VALUES (1, 'admin', 'admin@spacecoder.com', '$2a$10$7Z8KqD43f3F/w4tqIuWZZ.qXfV0PqR0O8e2j4W0m4V9f2.k5g9P3W', 'Space', 'Admin', TRUE)
ON DUPLICATE KEY UPDATE `id`=`id`;

INSERT INTO `user_roles` (`user_id`, `role_id`) VALUES (1, 1) ON DUPLICATE KEY UPDATE `user_id`=`user_id`;

-- =====================================================================
-- 2. CODING SERVICE DATABASE (spacecoder_coding_db)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS `spacecoder_coding_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `spacecoder_coding_db`;

CREATE TABLE IF NOT EXISTS `problems` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(255) NOT NULL,
    `slug` VARCHAR(255) NOT NULL UNIQUE,
    `description` TEXT NOT NULL,
    `difficulty` VARCHAR(20) NOT NULL,
    `time_limit_ms` INT NOT NULL DEFAULT 1000,
    `memory_limit_kb` INT NOT NULL DEFAULT 256000,
    `constraints` TEXT,
    `input_format` TEXT,
    `output_format` TEXT,
    `created_by` BIGINT NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `test_cases` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `problem_id` BIGINT NOT NULL,
    `input_data` TEXT NOT NULL,
    `expected_output` TEXT NOT NULL,
    `is_sample` BOOLEAN NOT NULL DEFAULT FALSE,
    `explanation` TEXT,
    CONSTRAINT `fk_test_cases_problem` FOREIGN KEY (`problem_id`) REFERENCES `problems` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `submissions` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `problem_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `language_id` INT NOT NULL,
    `language_name` VARCHAR(50) NOT NULL,
    `source_code` LONGTEXT NOT NULL,
    `status` VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    `score` DOUBLE NOT NULL DEFAULT 0.0,
    `execution_time_ms` INT DEFAULT 0,
    `memory_kb` INT DEFAULT 0,
    `submitted_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_submissions_problem` FOREIGN KEY (`problem_id`) REFERENCES `problems` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `submission_results` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `submission_id` BIGINT NOT NULL,
    `test_case_id` BIGINT NOT NULL,
    `status` VARCHAR(50) NOT NULL,
    `actual_output` TEXT,
    `execution_time_ms` INT DEFAULT 0,
    `memory_kb` INT DEFAULT 0,
    CONSTRAINT `fk_results_submission` FOREIGN KEY (`submission_id`) REFERENCES `submissions` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_results_testcase` FOREIGN KEY (`test_case_id`) REFERENCES `test_cases` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Seed Sample Problems
INSERT INTO `problems` (`id`, `title`, `slug`, `description`, `difficulty`, `time_limit_ms`, `memory_limit_kb`, `constraints`, `input_format`, `output_format`, `created_by`)
VALUES 
(1, 'Two Sum', 'two-sum', 'Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target. You may assume each input would have exactly one solution.', 'EASY', 1000, 256000, '2 <= nums.length <= 10^4, -10^9 <= nums[i] <= 10^9', 'First line contains n and target. Second line contains n integers.', 'Output the two 0-based indices separated by a space.', 1),
(2, 'Reverse String', 'reverse-string', 'Write a function that reverses a string given as input.', 'EASY', 1000, 256000, '1 <= s.length <= 10^5', 'A single line containing the string.', 'The reversed string.', 1)
ON DUPLICATE KEY UPDATE `id`=`id`;

INSERT INTO `test_cases` (`id`, `problem_id`, `input_data`, `expected_output`, `is_sample`, `explanation`)
VALUES
(1, 1, '4 9\n2 7 11 15', '0 1', TRUE, 'nums[0] + nums[1] == 9, so return [0, 1].'),
(2, 1, '3 6\n3 2 4', '1 2', FALSE, 'nums[1] + nums[2] == 6.'),
(3, 2, 'hello', 'olleh', TRUE, 'Reversed order of hello is olleh.'),
(4, 2, 'spacecoder', 'redocecaps', FALSE, 'Reversed order of spacecoder.')
ON DUPLICATE KEY UPDATE `id`=`id`;

-- =====================================================================
-- 3. HACKATHON SERVICE DATABASE (spacecoder_hackathon_db)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS `spacecoder_hackathon_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `spacecoder_hackathon_db`;

CREATE TABLE IF NOT EXISTS `hackathons` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `title` VARCHAR(255) NOT NULL,
    `description` TEXT NOT NULL,
    `banner_url` VARCHAR(500),
    `start_time` TIMESTAMP NOT NULL,
    `end_time` TIMESTAMP NOT NULL,
    `registration_deadline` TIMESTAMP NOT NULL,
    `status` VARCHAR(50) NOT NULL DEFAULT 'UPCOMING',
    `is_team_based` BOOLEAN NOT NULL DEFAULT FALSE,
    `max_team_size` INT NOT NULL DEFAULT 4,
    `created_by` BIGINT NOT NULL,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `teams` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `hackathon_id` BIGINT NOT NULL,
    `name` VARCHAR(100) NOT NULL,
    `team_leader_id` BIGINT NOT NULL,
    `invite_code` VARCHAR(20) NOT NULL UNIQUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_teams_hackathon` FOREIGN KEY (`hackathon_id`) REFERENCES `hackathons` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `team_members` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `team_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `joined_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_members_team` FOREIGN KEY (`team_id`) REFERENCES `teams` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `registrations` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `hackathon_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `team_id` BIGINT,
    `registered_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT `fk_regs_hackathon` FOREIGN KEY (`hackathon_id`) REFERENCES `hackathons` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `hackathon_problems` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `hackathon_id` BIGINT NOT NULL,
    `problem_id` BIGINT NOT NULL,
    `points` INT NOT NULL DEFAULT 100,
    CONSTRAINT `fk_hp_hackathon` FOREIGN KEY (`hackathon_id`) REFERENCES `hackathons` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- 4. LEADERBOARD SERVICE DATABASE (spacecoder_leaderboard_db)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS `spacecoder_leaderboard_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `spacecoder_leaderboard_db`;

CREATE TABLE IF NOT EXISTS `leaderboards` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `hackathon_id` BIGINT NOT NULL UNIQUE,
    `title` VARCHAR(255) NOT NULL,
    `is_finalized` BOOLEAN NOT NULL DEFAULT FALSE,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `leaderboard_entries` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `leaderboard_id` BIGINT NOT NULL,
    `participant_id` BIGINT NOT NULL,
    `participant_name` VARCHAR(100) NOT NULL,
    `is_team` BOOLEAN NOT NULL DEFAULT FALSE,
    `total_score` DOUBLE NOT NULL DEFAULT 0.0,
    `problems_solved` INT NOT NULL DEFAULT 0,
    `total_time_spent_seconds` BIGINT NOT NULL DEFAULT 0,
    `rank_position` INT NOT NULL DEFAULT 0,
    CONSTRAINT `fk_le_leaderboard` FOREIGN KEY (`leaderboard_id`) REFERENCES `leaderboards` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `scores` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `hackathon_id` BIGINT NOT NULL,
    `participant_id` BIGINT NOT NULL,
    `problem_id` BIGINT NOT NULL,
    `score` DOUBLE NOT NULL DEFAULT 0.0,
    `solved_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================================
-- 5. CERTIFICATE SERVICE DATABASE (spacecoder_certificate_db)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS `spacecoder_certificate_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `spacecoder_certificate_db`;

CREATE TABLE IF NOT EXISTS `certificates` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `certificate_code` VARCHAR(64) NOT NULL UNIQUE,
    `hackathon_id` BIGINT NOT NULL,
    `hackathon_title` VARCHAR(255) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `recipient_name` VARCHAR(150) NOT NULL,
    `certificate_type` VARCHAR(50) NOT NULL,
    `rank_achieved` INT DEFAULT NULL,
    `issue_date` DATE NOT NULL,
    `is_revoked` BOOLEAN NOT NULL DEFAULT FALSE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS `certificate_verification_records` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `certificate_code` VARCHAR(64) NOT NULL,
    `verified_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `ip_address` VARCHAR(50)
) ENGINE=InnoDB;
