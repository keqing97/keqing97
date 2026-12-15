-- ============================================================
-- AI 漫剧平台 · 数据库建表脚本（MySQL 8 / utf8mb4）
-- 执行：mysql -u root -p < sql/schema.sql
-- ============================================================
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS aidrama DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE aidrama;

DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS audit_log;
DROP TABLE IF EXISTS episode;
DROP TABLE IF EXISTS drama;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(40)  NOT NULL COMMENT '登录名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    nickname    VARCHAR(60)           DEFAULT NULL COMMENT '昵称',
    email       VARCHAR(100)          DEFAULT NULL COMMENT '邮箱',
    role        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT 'USER / ADMIN',
    enabled     TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用',
    created_at  DATETIME(6)  NOT NULL COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户';

CREATE TABLE drama (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    title           VARCHAR(60)  NOT NULL COMMENT '漫剧名称',
    cover_url       VARCHAR(255)          DEFAULT NULL COMMENT '封面地址',
    category        VARCHAR(20)  NOT NULL COMMENT '分类',
    description     VARCHAR(500)          DEFAULT NULL COMMENT '剧情简介',
    total_episodes  INT          NOT NULL DEFAULT 0 COMMENT '总集数（自动同步）',
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/APPROVED/REJECTED/OFFLINE',
    play_count      BIGINT       NOT NULL DEFAULT 0 COMMENT '累计播放量',
    rating          DECIMAL(3,1)          DEFAULT NULL COMMENT '评分 0-10',
    release_date    DATE                  DEFAULT NULL COMMENT '上线日期',
    author_id       BIGINT       NOT NULL COMMENT '作者（users.id）',
    reject_reason   VARCHAR(255)          DEFAULT NULL COMMENT '驳回原因',
    created_at      DATETIME(6)  NOT NULL COMMENT '创建时间',
    updated_at      DATETIME(6)  NOT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_drama_status (status),
    KEY idx_drama_category (category),
    KEY idx_drama_author (author_id),
    KEY idx_drama_play_count (play_count),
    CONSTRAINT fk_drama_author FOREIGN KEY (author_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '漫剧作品';

CREATE TABLE episode (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    drama_id    BIGINT       NOT NULL COMMENT '所属漫剧',
    episode_no  INT          NOT NULL COMMENT '第几集',
    title       VARCHAR(60)  NOT NULL COMMENT '分集标题',
    duration    INT          NOT NULL COMMENT '时长（秒）',
    video_url   VARCHAR(255)          DEFAULT NULL COMMENT '播放地址',
    play_count  BIGINT       NOT NULL DEFAULT 0 COMMENT '单集播放量',
    created_at  DATETIME(6)  NOT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_drama_episode_no (drama_id, episode_no),
    KEY idx_episode_drama (drama_id),
    CONSTRAINT fk_episode_drama FOREIGN KEY (drama_id) REFERENCES drama (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '剧集';

CREATE TABLE audit_log (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    drama_id     BIGINT       NOT NULL COMMENT '漫剧',
    action       VARCHAR(20)  NOT NULL COMMENT 'SUBMIT/APPROVE/REJECT/OFFLINE/RESUBMIT',
    operator_id  BIGINT       NOT NULL COMMENT '操作人',
    remark       VARCHAR(255)          DEFAULT NULL COMMENT '备注/原因',
    created_at   DATETIME(6)  NOT NULL COMMENT '时间',
    PRIMARY KEY (id),
    KEY idx_audit_drama (drama_id),
    CONSTRAINT fk_audit_drama FOREIGN KEY (drama_id) REFERENCES drama (id) ON DELETE CASCADE,
    CONSTRAINT fk_audit_operator FOREIGN KEY (operator_id) REFERENCES users (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '审核日志';

CREATE TABLE favorite (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL COMMENT '用户',
    drama_id    BIGINT       NOT NULL COMMENT '漫剧',
    created_at  DATETIME(6)  NOT NULL COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_drama (user_id, drama_id),
    KEY idx_fav_drama (drama_id),
    CONSTRAINT fk_fav_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_fav_drama FOREIGN KEY (drama_id) REFERENCES drama (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '收藏';
