-- =====================================================================
--  校园失物招领平台 —— 数据库建表脚本
--  MySQL 8.0+，字符集 utf8mb4
--  执行方式：mysql -u root -p < schema.sql
-- =====================================================================

DROP DATABASE IF EXISTS campus_lost_found;
CREATE DATABASE campus_lost_found
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;
USE campus_lost_found;

-- ---------------------------------------------------------------------
-- 1. 用户表
-- ---------------------------------------------------------------------
CREATE TABLE t_user
(
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username   VARCHAR(40)  NOT NULL COMMENT '登录账号',
    password   VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    real_name  VARCHAR(40)  NOT NULL COMMENT '真实姓名',
    phone      VARCHAR(30)  DEFAULT NULL COMMENT '联系电话',
    role       VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色 USER/ADMIN',
    created_at DATETIME(6)  NOT NULL COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '平台用户';

-- ---------------------------------------------------------------------
-- 2. 物品分类表
-- ---------------------------------------------------------------------
CREATE TABLE t_category
(
    id         BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    name       VARCHAR(40) NOT NULL COMMENT '分类名称',
    icon       VARCHAR(16) DEFAULT NULL COMMENT '图标 emoji',
    sort_order INT         NOT NULL DEFAULT 0 COMMENT '排序号',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '物品分类';

-- ---------------------------------------------------------------------
-- 3. 失物招领信息表（核心业务表）
-- ---------------------------------------------------------------------
CREATE TABLE t_item
(
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键',
    title         VARCHAR(80)   NOT NULL COMMENT '标题',
    item_type     VARCHAR(16)   NOT NULL COMMENT '类型 LOST 寻物启事 / FOUND 失物招领',
    category_id   BIGINT        NOT NULL COMMENT '分类 id',
    happen_time   DATETIME(6)   NOT NULL COMMENT '丢失/拾取时间',
    location      VARCHAR(120)  NOT NULL COMMENT '丢失/拾取地点',
    description   VARCHAR(1000) DEFAULT NULL COMMENT '物品描述',
    contact_name  VARCHAR(40)   DEFAULT NULL COMMENT '联系人',
    contact_phone VARCHAR(30)   DEFAULT NULL COMMENT '联系电话',
    status        VARCHAR(16)   NOT NULL DEFAULT 'PUBLISHED' COMMENT '状态 PUBLISHED/CLAIMED/CLOSED',
    publisher_id  BIGINT        NOT NULL COMMENT '发布者 id',
    created_at    DATETIME(6)   NOT NULL COMMENT '发布时间',
    updated_at    DATETIME(6)   NOT NULL COMMENT '最后修改时间',
    PRIMARY KEY (id),
    KEY idx_item_type (item_type),
    KEY idx_item_status (status),
    KEY idx_item_category (category_id),
    KEY idx_item_publisher (publisher_id),
    KEY idx_item_created (created_at),
    CONSTRAINT fk_item_category FOREIGN KEY (category_id) REFERENCES t_category (id),
    CONSTRAINT fk_item_publisher FOREIGN KEY (publisher_id) REFERENCES t_user (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '失物招领信息';

-- ---------------------------------------------------------------------
-- 4. 认领申请表（拓展功能：认领流程）
-- ---------------------------------------------------------------------
CREATE TABLE t_claim
(
    id            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    item_id       BIGINT      NOT NULL COMMENT '信息 id',
    applicant_id  BIGINT      NOT NULL COMMENT '申请人 id',
    message       VARCHAR(300) NOT NULL COMMENT '认领说明',
    status        VARCHAR(16) NOT NULL DEFAULT 'PENDING' COMMENT '状态 PENDING/APPROVED/REJECTED',
    created_at    DATETIME(6) NOT NULL COMMENT '提交时间',
    handled_at    DATETIME(6) DEFAULT NULL COMMENT '处理时间',
    PRIMARY KEY (id),
    KEY idx_claim_item (item_id),
    KEY idx_claim_applicant (applicant_id),
    KEY idx_claim_status (status),
    CONSTRAINT fk_claim_item FOREIGN KEY (item_id) REFERENCES t_item (id),
    CONSTRAINT fk_claim_applicant FOREIGN KEY (applicant_id) REFERENCES t_user (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT '认领申请';
