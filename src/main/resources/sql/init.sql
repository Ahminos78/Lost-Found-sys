
CREATE DATABASE IF NOT EXISTS lost_found_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE lost_found_db;

-- 1. 系统用户表 (sys_user)
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '用户主键ID',
    `username`    VARCHAR(50)  NOT NULL                 COMMENT '登录用户名',
    `password`    VARCHAR(255) NOT NULL                 COMMENT 'BCrypt加密密码',
    `nickname`    VARCHAR(50)  DEFAULT NULL             COMMENT '昵称/真实姓名',
    `mobile`      VARCHAR(20)  DEFAULT NULL             COMMENT '手机号码',
    `email`       VARCHAR(100) DEFAULT NULL             COMMENT '电子邮箱',
    `student_no`  VARCHAR(20)  DEFAULT NULL             COMMENT '学号或工号',
    `academy`     VARCHAR(100) DEFAULT NULL             COMMENT '学院/部门',
    `avatar_url`  VARCHAR(500) DEFAULT NULL             COMMENT '头像URL',
    `role_type`   VARCHAR(20)  NOT NULL DEFAULT 'USER'  COMMENT '角色：USER普通用户 ADMIN管理员',
    `is_active`   TINYINT      NOT NULL DEFAULT 1       COMMENT '状态：1启用 0禁用',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `ix_user_username` (`username`),
    KEY `ix_user_role_type` (`role_type`),
    KEY `ix_user_academy` (`academy`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统用户表';

-- =============================================
-- 2. 物品分类表 (goods_category)
CREATE TABLE IF NOT EXISTS `goods_category` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '分类主键ID',
    `category_name` VARCHAR(50)  NOT NULL                 COMMENT '分类名称',
    `description`   VARCHAR(255) DEFAULT NULL             COMMENT '分类描述说明',
    `sort_value`    INT          NOT NULL DEFAULT 0       COMMENT '排序值（升序）',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `ix_category_name` (`category_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='物品分类表';

-- =============================================
-- 3. 失物/拾物信息表 (lost_article)
CREATE TABLE IF NOT EXISTS `lost_article` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '物品主键ID',
    `article_type`   VARCHAR(10)  NOT NULL                 COMMENT '类型：LOST寻物 FOUND拾物',
    `title`          VARCHAR(200) NOT NULL                 COMMENT '物品标题',
    `description`    TEXT                                  COMMENT '物品详细描述',
    `category_id`    BIGINT       DEFAULT NULL             COMMENT '所属分类ID',
    `picture_urls`   VARCHAR(2000) DEFAULT NULL            COMMENT '图片URL列表（JSON数组）',
    `location_info`  VARCHAR(255) DEFAULT NULL             COMMENT '丢失/拾到地点',
    `happened_at`    DATETIME     DEFAULT NULL             COMMENT '事发时间',
    `contact_person` VARCHAR(50)  DEFAULT NULL             COMMENT '联系人姓名',
    `contact_tel`    VARCHAR(20)  DEFAULT NULL             COMMENT '联系电话',
    `contact_qq`     VARCHAR(20)  DEFAULT NULL             COMMENT '联系QQ',
    `contact_wx`     VARCHAR(50)  DEFAULT NULL             COMMENT '联系微信',
    `article_state`  VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING待认领 CLAIMED已认领 EXPIRED已过期',
    `publisher_id`   BIGINT       NOT NULL                 COMMENT '发布者用户ID',
    `claimant_id`    BIGINT       DEFAULT NULL             COMMENT '最终认领者用户ID',
    `expiry_time`    DATETIME     DEFAULT NULL             COMMENT '过期失效时间',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `ix_article_type_state` (`article_type`, `article_state`),
    KEY `ix_article_publisher` (`publisher_id`),
    KEY `ix_article_category` (`category_id`),
    KEY `ix_article_expiry` (`expiry_time`),
    FULLTEXT KEY `ft_article_title_desc` (`title`, `description`),
    CONSTRAINT `fk_article_publisher` FOREIGN KEY (`publisher_id`) REFERENCES `sys_user`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_article_claimant` FOREIGN KEY (`claimant_id`) REFERENCES `sys_user`(`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_article_category` FOREIGN KEY (`category_id`) REFERENCES `goods_category`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='失物拾物信息表';

-- =============================================
-- 4. 认领申请表 (claim_application)
CREATE TABLE IF NOT EXISTS `claim_application` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '申请主键ID',
    `article_id`    BIGINT       NOT NULL                 COMMENT '关联物品ID',
    `applicant_id`  BIGINT       NOT NULL                 COMMENT '认领申请人ID',
    `claim_reason`  TEXT                                  COMMENT '认领理由/物品特征描述',
    `proof_material` VARCHAR(2000) DEFAULT NULL           COMMENT '证明材料图片URL',
    `apply_state`   VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING审核中 APPROVED已批准 REJECTED已驳回',
    `review_comment` VARCHAR(500) DEFAULT NULL            COMMENT '审核评语/驳回原因',
    `reviewer_id`   BIGINT       DEFAULT NULL             COMMENT '审核管理员ID',
    `review_time`   DATETIME     DEFAULT NULL             COMMENT '审核处理时间',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `ix_claim_article` (`article_id`),
    KEY `ix_claim_applicant` (`applicant_id`),
    KEY `ix_claim_state` (`apply_state`),
    CONSTRAINT `fk_claim_article` FOREIGN KEY (`article_id`) REFERENCES `lost_article`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_claim_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `sys_user`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_claim_reviewer` FOREIGN KEY (`reviewer_id`) REFERENCES `sys_user`(`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='认领申请表';

-- =============================================
-- 5. 系统消息表 (sys_message)
CREATE TABLE IF NOT EXISTS `sys_message` (
    `id`           BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '消息主键ID',
    `recipient_id` BIGINT       NOT NULL                 COMMENT '接收者用户ID',
    `msg_type`     VARCHAR(50)  NOT NULL                 COMMENT '消息类型：CLAIM_APPLY CLAIM_APPROVED CLAIM_REJECTED ARTICLE_EXPIRED SYSTEM',
    `msg_title`    VARCHAR(200) NOT NULL                 COMMENT '消息标题',
    `msg_body`     TEXT                                  COMMENT '消息正文内容',
    `is_read`      TINYINT      NOT NULL DEFAULT 0       COMMENT '阅读状态：0未读 1已读',
    `biz_reference` BIGINT      DEFAULT NULL             COMMENT '关联业务数据ID',
    `create_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (`id`),
    KEY `ix_msg_recipient_read` (`recipient_id`, `is_read`),
    KEY `ix_msg_create_time` (`create_time`),
    CONSTRAINT `fk_msg_recipient` FOREIGN KEY (`recipient_id`) REFERENCES `sys_user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统消息通知表';

-- =============================================
-- 6. 操作日志表 (operation_log)
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '日志主键ID',
    `operator_id`   BIGINT       DEFAULT NULL             COMMENT '操作者用户ID',
    `action_type`   VARCHAR(50)  NOT NULL                 COMMENT '操作类型：CREATE UPDATE DELETE REVIEW LOGIN',
    `entity_type`   VARCHAR(50)  NOT NULL                 COMMENT '操作实体类型：ARTICLE CLAIM USER CATEGORY',
    `entity_id`     BIGINT       NOT NULL                 COMMENT '操作实体ID',
    `change_summary` VARCHAR(500) DEFAULT NULL            COMMENT '变更摘要描述',
    `request_ip`    VARCHAR(50)  DEFAULT NULL             COMMENT '请求来源IP地址',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `ix_log_operator` (`operator_id`),
    KEY `ix_log_entity` (`entity_type`, `entity_id`),
    KEY `ix_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作审计日志表';

-- =============================================
-- 7. 校园公告表 (campus_bulletin)
CREATE TABLE IF NOT EXISTS `campus_bulletin` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '公告主键ID',
    `subject`     VARCHAR(200) NOT NULL                 COMMENT '公告标题',
    `body`        TEXT                                  COMMENT '公告正文',
    `is_pinned`   TINYINT      NOT NULL DEFAULT 0       COMMENT '是否置顶：1置顶 0普通',
    `author_id`   BIGINT       NOT NULL                 COMMENT '发布者用户ID',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `ix_bulletin_pinned` (`is_pinned`),
    KEY `ix_bulletin_create_time` (`create_time`),
    CONSTRAINT `fk_bulletin_author` FOREIGN KEY (`author_id`) REFERENCES `sys_user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='校园公告表';

-- =============================================
-- Seed Data

-- 管理员账号：admin / admin123
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `mobile`, `student_no`, `academy`, `role_type`, `is_active`) VALUES
('admin', '$2b$10$FugdgDFeT6qojnd6phm/FuoxbSeKN.LU9Fv1mqnrCK/cMwlyuG.jS', '系统管理员', '13900000001', 'T0001', '信息化中心', 'ADMIN', 1);

-- 测试普通用户：student01 / 123456
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `mobile`, `email`, `student_no`, `academy`, `role_type`, `is_active`) VALUES
('student01', '$2b$10$7lrlSn/UPayG.yhP6MQy8OElxZkoofh9yFa.B8ZjdEQDjILhjUVma', '张同学', '13800001111', 'zhang@whut.edu.cn', '20240101001', '计算机科学与技术学院', 'USER', 1);

-- 第二个测试用户：student02 / 123456
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `mobile`, `email`, `student_no`, `academy`, `role_type`, `is_active`) VALUES
('student02', '$2b$10$7lrlSn/UPayG.yhP6MQy8OElxZkoofh9yFa.B8ZjdEQDjILhjUVma', '李同学', '13800002222', 'li@whut.edu.cn', '20240101002', '信息工程学院', 'USER', 1);

-- 物品分类初始数据
INSERT INTO `goods_category` (`category_name`, `description`, `sort_value`) VALUES
('数码电子', '手机、笔记本电脑、平板、耳机、U盘、充电宝等数码产品', 1),
('证件卡片', '学生证、身份证、校园卡、银行卡、公交卡等证件类', 2),
('生活日用', '水杯、雨伞、衣物、钥匙、眼镜等日常用品', 3),
('图书文具', '教材、笔记本、文具盒、书包等学习相关用品', 4),
('贵重财物', '钱包、现金、手表、首饰、珠宝等高价值物品', 5),
('其他物品', '不易归类的其他遗失或拾到物品', 99);

-- 示例失物数据（用于前端展示）
INSERT INTO `lost_article` (`article_type`, `title`, `description`, `category_id`, `location_info`, `happened_at`, `contact_person`, `contact_tel`, `contact_qq`, `article_state`, `publisher_id`, `expiry_time`) VALUES
('LOST', '黑色双肩背包', '黑色耐克双肩背包，内有《数据结构》课本一本、蓝色笔袋一个', 3, '鉴湖校区第二教学楼201教室', '2026-06-18 10:30:00', '张同学', '13800001111', '123456789', 'PENDING', 2, DATE_ADD(NOW(), INTERVAL 30 DAY)),
('FOUND', '校园卡一张', '在图书馆门口捡到校园卡一张，卡号以2024开头', 2, '南湖图书馆正门', '2026-06-19 08:15:00', '李同学', '13800002222', '987654321', 'PENDING', 3, DATE_ADD(NOW(), INTERVAL 30 DAY)),
('LOST', '白色AirPods耳机', '白色AirPods Pro二代，带蓝色保护壳，刻有名字缩写"ZQ"', 1, '鉴湖操场跑道旁', '2026-06-17 16:45:00', '张同学', '13800001111', '123456789', 'PENDING', 2, DATE_ADD(NOW(), INTERVAL 30 DAY)),
('FOUND', '钥匙串', '捡到钥匙一串共5把，含大众车钥匙一把、蓝色门禁卡一张', 3, '东院食堂二楼', '2026-06-20 12:00:00', '李同学', '13800002222', '987654321', 'PENDING', 3, DATE_ADD(NOW(), INTERVAL 30 DAY));

-- 系统公告示例
INSERT INTO `campus_bulletin` (`subject`, `body`, `is_pinned`, `author_id`) VALUES
('失物招领系统使用须知', '欢迎使用校园失物招领平台！发布物品时请如实填写信息，认领物品请提供有效证明。禁止发布虚假信息，违者将追究责任。', 1, 1),
('近期失物招领处搬迁通知', '南湖校区失物招领处已从大学生活动中心搬迁至图书馆一楼服务中心，请同学们相互转告。', 0, 1);
