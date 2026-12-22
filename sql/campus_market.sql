-- 校园集市 campus-market 数据库初始化脚本
-- 兼容 MySQL 5.7 / 8.0，字符集 utf8mb4
-- 说明：应用首次启动后 DataInitializer 会自动补全 18 件商品与 3 条订单种子数据

CREATE DATABASE IF NOT EXISTS campus_market
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE campus_market;

DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS items;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(30) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  password VARCHAR(100) NOT NULL COMMENT 'BCrypt 密文',
  role VARCHAR(20) NOT NULL DEFAULT 'STUDENT',
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  create_time DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE categories (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  sort_no INT DEFAULT 0,
  create_time DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE items (
  id BIGINT NOT NULL AUTO_INCREMENT,
  title VARCHAR(100) NOT NULL,
  description VARCHAR(500) DEFAULT NULL,
  price DECIMAL(10,2) NOT NULL,
  item_condition VARCHAR(20) DEFAULT NULL COMMENT '成色，避免保留字 condition',
  image_url VARCHAR(255) DEFAULT NULL,
  seller_id BIGINT NOT NULL,
  seller_name VARCHAR(50) DEFAULT NULL,
  category_id BIGINT DEFAULT NULL,
  category_name VARCHAR(50) DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ON_SALE',
  create_time DATETIME DEFAULT NULL,
  update_time DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_items_seller (seller_id),
  KEY idx_items_category (category_id),
  KEY idx_items_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE orders (
  id BIGINT NOT NULL AUTO_INCREMENT,
  item_id BIGINT NOT NULL,
  item_title VARCHAR(100) DEFAULT NULL,
  buyer_id BIGINT NOT NULL,
  buyer_name VARCHAR(50) DEFAULT NULL,
  seller_id BIGINT NOT NULL,
  price DECIMAL(10,2) DEFAULT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  create_time DATETIME DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_orders_buyer (buyer_id),
  KEY idx_orders_seller (seller_id),
  KEY idx_orders_item (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 第二轮优化新增 4 张表（JPA ddl-auto: update 也会自动创建，此处保持一致便于手工建库）

CREATE TABLE favorites (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  create_time DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_favorites_user_item (user_id, item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE item_comments (
  id BIGINT NOT NULL AUTO_INCREMENT,
  item_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  username VARCHAR(50) DEFAULT NULL,
  nickname VARCHAR(50) DEFAULT NULL,
  content VARCHAR(500) NOT NULL,
  create_time DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_comments_item (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE notifications (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  type VARCHAR(20) DEFAULT NULL,
  title VARCHAR(100) NOT NULL,
  content VARCHAR(500) DEFAULT NULL,
  read_flag BIT(1) NOT NULL DEFAULT b'0',
  create_time DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_notifications_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE operation_logs (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) DEFAULT NULL,
  module VARCHAR(50) DEFAULT NULL,
  action VARCHAR(50) DEFAULT NULL,
  detail VARCHAR(500) DEFAULT NULL,
  ip VARCHAR(64) DEFAULT NULL,
  cost_ms BIGINT DEFAULT NULL,
  success BIT(1) NOT NULL DEFAULT b'1',
  create_time DATETIME(6) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_logs_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- 基础种子数据：所有演示账号密码均为 Test@1234
-- BCrypt 哈希：Test@1234
INSERT INTO users (id, username, nickname, password, role, status, create_time) VALUES
 (1, 'admin01', '管理员', '$2b$12$2aeJLC.aTYLrT1m8vwHIL.YDl5cdGnam/5P3rCAQhmD9O53jgSrsu', 'ADMIN', 'ACTIVE', NOW()),
 (2, 'root01', '超级管理员', '$2b$12$2aeJLC.aTYLrT1m8vwHIL.YDl5cdGnam/5P3rCAQhmD9O53jgSrsu', 'ADMIN', 'ACTIVE', NOW()),
 (3, '2024001', '李娜', '$2b$12$2aeJLC.aTYLrT1m8vwHIL.YDl5cdGnam/5P3rCAQhmD9O53jgSrsu', 'STUDENT', 'ACTIVE', NOW()),
 (4, '2024002', '王强', '$2b$12$2aeJLC.aTYLrT1m8vwHIL.YDl5cdGnam/5P3rCAQhmD9O53jgSrsu', 'STUDENT', 'ACTIVE', NOW());

INSERT INTO categories (id, name, sort_no, create_time) VALUES
 (1, '教材书籍', 1, NOW()),
 (2, '数码外设', 2, NOW()),
 (3, '代步工具', 3, NOW()),
 (4, '宿舍生活', 4, NOW()),
 (5, '文体娱乐', 5, NOW());

INSERT INTO items (id, title, description, price, item_condition, image_url, seller_id, seller_name, category_id, category_name, status, create_time, update_time) VALUES
 (1, 'Java 程序设计教材（第3版）', '教材笔记齐全，无破损，适合计算机专业大一新生', 35.00, '九成新', '', 3, '2024001', 1, '教材书籍', 'PENDING', NOW(), NOW()),
 (2, '机械键盘 Cherry 红轴', '自用半年，手感极佳，附原包装盒', 180.00, '九成新', '', 4, '2024002', 2, '数码外设', 'ON_SALE', NOW(), NOW()),
 (3, '宿舍小书桌', '实木桌面，可折叠', 60.00, '八成新', '', 3, '2024001', 4, '宿舍生活', 'ON_SALE', NOW(), NOW());

INSERT INTO orders (id, item_id, item_title, buyer_id, buyer_name, seller_id, price, status, create_time) VALUES
 (1, 2, '机械键盘 Cherry 红轴', 3, '2024001', 4, 180.00, 'DONE', NOW());

ALTER TABLE items AUTO_INCREMENT = 100;
ALTER TABLE orders AUTO_INCREMENT = 100;
