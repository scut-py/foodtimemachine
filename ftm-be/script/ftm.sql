-- 创建数据库
CREATE
DATABASE IF NOT EXISTS ftm DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE
ftm;

-- 用户冰箱表
CREATE TABLE fridges
(
    fridge_id       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '冰箱ID，主键自增',
    fridge_name     VARCHAR(100) NOT NULL COMMENT '冰箱名称',
    fridge_password VARCHAR(255) NOT NULL COMMENT '冰箱密码',
    fridge_email    VARCHAR(100) NULL COMMENT '冰箱关联邮箱（可空）',
    created_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    PRIMARY KEY (fridge_id),
    UNIQUE KEY uk_fridge_email (fridge_email),
    KEY             idx_fridge_name (fridge_name),
    KEY             idx_created_time (created_time),
    KEY             idx_is_deleted (is_deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户冰箱表';


-- 人员信息表
CREATE TABLE persons
(
    person_id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '人员ID，主键自增',
    person_name          VARCHAR(50) NOT NULL COMMENT '人员姓名',
    person_age           TINYINT UNSIGNED NOT NULL COMMENT '人员年龄',
    person_food_cant_eat VARCHAR(200) COMMENT '不能吃的食物，多个用逗号分隔',
    fridge_person_id     BIGINT UNSIGNED NOT NULL COMMENT '外键，关联冰箱ID',
    created_time         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time         DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted           TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    PRIMARY KEY (person_id),
    KEY                  idx_fridge_person_id (fridge_person_id),
    KEY                  idx_person_name (person_name),
    KEY                  idx_created_time (created_time),
    KEY                  idx_is_deleted (is_deleted),
    CONSTRAINT fk_persons_fridge_id FOREIGN KEY (fridge_person_id) REFERENCES fridges (fridge_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='人员信息表';

-- 食物信息表
CREATE TABLE foods
(
    food_id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '食物ID，主键自增',
    food_name       VARCHAR(100) NOT NULL COMMENT '食物名称',
    food_freshness  TINYINT      NOT NULL COMMENT '新鲜度等级：1-5',
    food_source     VARCHAR(20)  NOT NULL COMMENT '食物来源：水果/蔬菜/谷类/豆类/肉类/蛋类/乳制品/其他',
    food_ingredient VARCHAR(30)  NOT NULL COMMENT '食物成分：碳水化合物类/蛋白质类/脂肪类/维生素和矿物质类',
    food_image_url  VARCHAR(500) COMMENT '食物图片存放路径',
    food_encode_url VARCHAR(500) COMMENT '食物图片编码文件存放路径',
    fridge_food_id  BIGINT UNSIGNED NOT NULL COMMENT '外键，关联冰箱ID',
    created_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    PRIMARY KEY (food_id),
    KEY             idx_fridge_food_id (fridge_food_id),
    KEY             idx_food_name (food_name),
    KEY             idx_food_freshness (food_freshness),
    KEY             idx_food_source (food_source),
    KEY             idx_food_ingredient (food_ingredient),
    KEY             idx_created_time (created_time),
    KEY             idx_is_deleted (is_deleted),
    CONSTRAINT fk_foods_fridge_id FOREIGN KEY (fridge_food_id) REFERENCES fridges (fridge_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='食物信息表';

-- 食谱信息表
CREATE TABLE recipes
(
    recipe_id        BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '食谱ID，主键自增',
    recipe_name      VARCHAR(100) NOT NULL COMMENT '食谱名称',
    recipe_foods     VARCHAR(100) NOT NULL COMMENT '食谱所需食材',
    recipe_persons   VARCHAR(50)  NOT NULL COMMENT '食谱适用人员',
    recipe_steps     VARCHAR(500) NOT NULL COMMENT '食谱制作步骤',
    fridge_recipe_id BIGINT UNSIGNED NOT NULL COMMENT '外键，关联冰箱ID',
    created_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_deleted       TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除标志：0-未删除，1-已删除',
    PRIMARY KEY (recipe_id),
    KEY              idx_fridge_recipe_id (fridge_recipe_id),
    KEY              idx_recipe_name (recipe_name),
    KEY              idx_created_time (created_time),
    KEY              idx_is_deleted (is_deleted),
    CONSTRAINT fk_recipes_fridge_id FOREIGN KEY (fridge_recipe_id) REFERENCES fridges (fridge_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='食谱信息表';