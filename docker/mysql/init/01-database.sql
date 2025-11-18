-- 初始化数据库脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS speromind_dev CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS speromind_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS speromind CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE speromind_dev;

-- 创建用户并授权
CREATE USER IF NOT EXISTS 'speromind'@'%' IDENTIFIED BY 'speromind123';
GRANT ALL PRIVILEGES ON speromind_dev.* TO 'speromind'@'%';
GRANT ALL PRIVILEGES ON speromind_test.* TO 'speromind'@'%';
GRANT ALL PRIVILEGES ON speromind.* TO 'speromind'@'%';

FLUSH PRIVILEGES;
