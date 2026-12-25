-- =====================================================
--  二手交易平台 · 数据库初始化脚本
--  数据库: MySQL 5.7 / 8.0
--  字符集: utf8mb4
--  表数量: 10
-- =====================================================

CREATE DATABASE IF NOT EXISTS `secondhand`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE `secondhand`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- -----------------------------------------------------
-- 1. sys_user  系统-用户
-- -----------------------------------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
                            `id`              BIGINT       NOT NULL AUTO_INCREMENT,
                            `username`        VARCHAR(50)  NOT NULL                COMMENT '登录账号',
                            `password`        VARCHAR(100) NOT NULL                COMMENT 'BCrypt 加密',
                            `nickname`        VARCHAR(50)  DEFAULT NULL            COMMENT '昵称',
                            `avatar`          VARCHAR(255) DEFAULT NULL            COMMENT '头像URL',
                            `phone`           VARCHAR(20)  DEFAULT NULL            COMMENT '手机号',
                            `email`           VARCHAR(100) DEFAULT NULL            COMMENT '邮箱',
                            `gender`          TINYINT      DEFAULT 0               COMMENT '0未知 1男 2女',
                            `status`          TINYINT      DEFAULT 0               COMMENT '0正常 1禁用',
                            `del_flag`        TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除标记：0存在，1删除',
                            `last_login_time` DATETIME     DEFAULT NULL            COMMENT '最近登录',
                            `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP,
                            `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            PRIMARY KEY (`id`),
                            UNIQUE KEY `uk_username` (`username`),
                            KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统-用户';


-- -----------------------------------------------------
-- 2. sys_admin  系统-管理员
-- -----------------------------------------------------
DROP TABLE IF EXISTS `sys_admin`;
CREATE TABLE `sys_admin` (
                             `id`              BIGINT       NOT NULL AUTO_INCREMENT,
                             `username`        VARCHAR(50)  NOT NULL,
                             `password`        VARCHAR(100) NOT NULL,
                             `nickname`        VARCHAR(50)  DEFAULT NULL,
                             `avatar`          VARCHAR(255) DEFAULT NULL,
                             `role`            VARCHAR(20)  DEFAULT 'admin'         COMMENT 'super_admin / admin',
                             `status`          TINYINT      DEFAULT 0               COMMENT '0正常 1禁用',
                             `del_flag`        TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除标记：0存在，1删除',
                             `last_login_time` DATETIME     DEFAULT NULL,
                             `create_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP,
                             `update_time`     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             PRIMARY KEY (`id`),
                             UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统-管理员';


-- -----------------------------------------------------
-- 3. type  分类
-- -----------------------------------------------------
DROP TABLE IF EXISTS `type`;
CREATE TABLE `type` (
                        `id`          BIGINT       NOT NULL AUTO_INCREMENT,
                        `name`        VARCHAR(50)  NOT NULL,
                        `icon`        VARCHAR(255) DEFAULT NULL,
                        `sort`        INT          DEFAULT 0                   COMMENT '排序,升序',
                        `status`      TINYINT      DEFAULT 0                   COMMENT '0显示 1隐藏',
                        `del_flag`    TINYINT      DEFAULT 0                   COMMENT '逻辑删除标记：0存在，1删除',
                        `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP,
                        `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (`id`),
                        KEY `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类';


-- -----------------------------------------------------
-- 4. goods  闲置商品
-- -----------------------------------------------------
DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods` (
                         `id`              BIGINT        NOT NULL AUTO_INCREMENT,
                         `user_id`         BIGINT        NOT NULL                COMMENT '发布者',
                         `type_id`         BIGINT        NOT NULL                COMMENT '分类',
                         `title`           VARCHAR(100)  NOT NULL,
                         `description`     TEXT          DEFAULT NULL,
                         `price`           DECIMAL(10,2) NOT NULL,
                         `original_price`  DECIMAL(10,2) DEFAULT NULL,
                         `images`          JSON          DEFAULT NULL            COMMENT '图片URL数组',
                         `condition_level` TINYINT       DEFAULT 2               COMMENT '1全新 2九成新 3八成新 4其他',
                         `status`          TINYINT       DEFAULT 0               COMMENT '0在售 1已售出 2已下架',
                         `off_shelf_source`TINYINT       DEFAULT 0               COMMENT '0无下架 1用户下架 2管理员下架',
                         `del_flag`        TINYINT       DEFAULT 0               COMMENT '0正常 1已删除',
                         `view_count`      INT           DEFAULT 0,
                         `want_count`      INT           DEFAULT 0,
                         `province`        VARCHAR(50)   DEFAULT NULL,
                         `city`            VARCHAR(50)   DEFAULT NULL,
                         `district`        VARCHAR(50)   DEFAULT NULL,
                         `create_time`     DATETIME      DEFAULT CURRENT_TIMESTAMP,
                         PRIMARY KEY (`id`),
                         KEY `idx_user` (`user_id`),
                         KEY `idx_type` (`type_id`),
                         KEY `idx_status` (`status`),
                         KEY `idx_create` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='闲置商品';


-- -----------------------------------------------------
-- 5. address  收货地址
-- -----------------------------------------------------
DROP TABLE IF EXISTS `address`;
CREATE TABLE `address` (
                           `id`             BIGINT       NOT NULL AUTO_INCREMENT,
                           `user_id`        BIGINT       NOT NULL,
                           `receiver_name`  VARCHAR(50)  NOT NULL,
                           `receiver_phone` VARCHAR(20)  NOT NULL,
                           `province`       VARCHAR(50)  DEFAULT NULL,
                           `city`           VARCHAR(50)  DEFAULT NULL,
                           `district`       VARCHAR(50)  DEFAULT NULL,
                           `detail_address` VARCHAR(255) DEFAULT NULL,
                           `is_default`     TINYINT      DEFAULT 0                 COMMENT '0否 1是',
                           `del_flag`       TINYINT      NOT NULL DEFAULT 0        COMMENT '逻辑删除：0未删除 1已删除',
                           `create_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP,
                           `update_time`    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           PRIMARY KEY (`id`),
                           KEY `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址';


-- -----------------------------------------------------
-- 6. orders  商品订单
-- -----------------------------------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
                          `id`               BIGINT        NOT NULL AUTO_INCREMENT,
                          `order_no`         VARCHAR(32)   NOT NULL              COMMENT '订单号',
                          `goods_id`         BIGINT        NOT NULL,
                          `goods_title`      VARCHAR(100)  DEFAULT NULL          COMMENT '商品快照',
                          `goods_image`      VARCHAR(255)  DEFAULT NULL          COMMENT '商品主图快照',
                          `buyer_id`         BIGINT        NOT NULL,
                          `seller_id`        BIGINT        NOT NULL,
                          `address_id`       BIGINT        DEFAULT NULL,
                          `address_snapshot` VARCHAR(1000)  DEFAULT NULL          COMMENT '收货地址JSON快照',
                          `price`            DECIMAL(10,2) NOT NULL,
                          `status`           TINYINT       DEFAULT 0             COMMENT '0待付款 1待发货 2待收货 3已完成 4已取消',
                          `remark`           VARCHAR(255)  DEFAULT NULL,
                          `pay_time`         DATETIME      DEFAULT NULL,
                          `ship_time`        DATETIME      DEFAULT NULL,
                          `finish_time`      DATETIME      DEFAULT NULL,
                          `cancel_time`      DATETIME      DEFAULT NULL,
                          `create_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP,
                          `update_time`      DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          PRIMARY KEY (`id`),
                          UNIQUE KEY `uk_order_no` (`order_no`),
                          KEY `idx_buyer`  (`buyer_id`),
                          KEY `idx_seller` (`seller_id`),
                          KEY `idx_goods`  (`goods_id`),
                          KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品订单';


-- -----------------------------------------------------
-- 7. collect  收藏
-- -----------------------------------------------------
DROP TABLE IF EXISTS `collect`;
CREATE TABLE `collect` (
                           `id`          BIGINT   NOT NULL AUTO_INCREMENT,
                           `user_id`     BIGINT   NOT NULL,
                           `goods_id`    BIGINT   NOT NULL,
                           `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
                           PRIMARY KEY (`id`),
                           UNIQUE KEY `uk_user_goods` (`user_id`, `goods_id`),
                           KEY `idx_goods` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏';


-- -----------------------------------------------------
-- 8. chat  聊天消息
-- -----------------------------------------------------
DROP TABLE IF EXISTS `chat`;
CREATE TABLE `chat` (
                        `id`          BIGINT   NOT NULL AUTO_INCREMENT,
                        `sender_id`   BIGINT   NOT NULL,
                        `receiver_id` BIGINT   NOT NULL,
                        `goods_id`    BIGINT   DEFAULT NULL,
                        `content`     TEXT     NOT NULL,
                        `msg_type`    TINYINT  DEFAULT 0                       COMMENT '0文本 1图片',
                        `is_read`     TINYINT  DEFAULT 0                       COMMENT '0未读 1已读',
                        `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
                        PRIMARY KEY (`id`),
                        KEY `idx_sender`   (`sender_id`),
                        KEY `idx_receiver` (`receiver_id`),
                        KEY `idx_create`   (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息';


-- -----------------------------------------------------
-- 9. notice  公告
-- -----------------------------------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
                          `id`           BIGINT       NOT NULL AUTO_INCREMENT,
                          `title`        VARCHAR(100) NOT NULL,
                          `content`      TEXT         DEFAULT NULL,
                          `is_top`       TINYINT      DEFAULT 0                   COMMENT '0否 1置顶',
                          `status`       TINYINT      DEFAULT 0                   COMMENT '0草稿 1已发布',
                          `create_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP,
                          `update_time`  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          PRIMARY KEY (`id`),
                          KEY `idx_status_top` (`status`, `is_top`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告';


-- -----------------------------------------------------
-- 10. banner  轮播图
-- -----------------------------------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
                          `id`          BIGINT       NOT NULL AUTO_INCREMENT,
                          `name`       VARCHAR(255) DEFAULT NULL,
                          `image`       VARCHAR(255) DEFAULT NULL,
                          PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图';


SET FOREIGN_KEY_CHECKS = 1;


-- =====================================================
--  初始数据
-- =====================================================

-- 商品分类示例
INSERT INTO `type` (`name`, `sort`) VALUES
                                        ('教材书籍', 1),
                                        ('数码电子', 2),
                                        ('生活用品', 3),
                                        ('服饰鞋包', 4),
                                        ('美妆护肤', 5),
                                        ('运动户外', 6),
                                        ('其他',     99);
