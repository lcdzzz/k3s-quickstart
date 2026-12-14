-- k3s-shop 数据库初始化脚本（可重复执行，仅作用于 k3s_shop 库）

CREATE DATABASE IF NOT EXISTS `k3s_shop`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `k3s_shop`;

CREATE TABLE IF NOT EXISTS `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(64) NOT NULL COMMENT '登录用户名',
  `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
  `nickname` VARCHAR(64) NOT NULL COMMENT '显示昵称',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

CREATE TABLE IF NOT EXISTS `product` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `name` VARCHAR(128) NOT NULL COMMENT '商品名称',
  `price` DECIMAL(10, 2) NOT NULL COMMENT '商品单价（元）',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  `description` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '商品描述',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- 初始化测试账号：admin / admin123（BCrypt cost=10）
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`) VALUES
  (1, 'admin', '$2a$10$btmMeoD.b8Zyue53kN9LyuFPAvWXpluaFEmsLFeKCMfrmnZXGHela', '管理员')
ON DUPLICATE KEY UPDATE
  `password` = VALUES(`password`),
  `nickname` = VALUES(`nickname`);

-- 初始化 5 条商品数据
INSERT INTO `product` (`id`, `name`, `price`, `stock`, `description`) VALUES
  (1, 'MacBook Air M3 13英寸', 8999.00, 15, 'Apple M3 芯片，16GB 统一内存，轻薄长续航开发本'),
  (2, 'HHKB Professional Hybrid 静电容键盘', 2199.00, 28, '60% 紧凑配列，蓝牙双模，程序员经典静电容手感'),
  (3, 'Sony WH-1000XM5 降噪耳机', 2499.00, 42, '多麦克风自适应主动降噪，支持多设备无缝切换'),
  (4, 'Dell UltraSharp 27寸 4K 显示器', 3999.00, 19, 'IPS Black 面板，Type-C 90W 反向供电一线连'),
  (5, '树莓派 5 8GB 开发板套装', 799.00, 64, '四核 ARM Cortex-A76，轻量级 k3s 边缘集群实验利器')
ON DUPLICATE KEY UPDATE
  `name` = VALUES(`name`),
  `price` = VALUES(`price`),
  `stock` = VALUES(`stock`),
  `description` = VALUES(`description`);
