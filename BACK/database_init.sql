-- =====================================================
-- 冠心病检测与预防系统 - 完整数据库初始化脚本
-- 版本: 1.0.0
-- 创建日期: 2024
-- 说明: 此脚本包含系统所需的所有数据库表结构
-- =====================================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS coronary_heart_disease 
    DEFAULT CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE coronary_heart_disease;

-- =====================================================
-- 1. 用户表
-- =====================================================
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(16) UNIQUE NOT NULL COMMENT '用户名',
    email VARCHAR(100) UNIQUE NOT NULL COMMENT '邮箱',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码哈希',
    phone VARCHAR(20) COMMENT '手机号',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像URL',
    gender ENUM('男', '女', '其他') COMMENT '性别',
    birth DATE COMMENT '生日',
    region VARCHAR(100) COMMENT '地区',
    address TEXT COMMENT '地址',
    preferences JSON COMMENT '用户偏好设置',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 2. 问卷表
-- =====================================================
CREATE TABLE IF NOT EXISTS questionnaires (
    id VARCHAR(36) PRIMARY KEY COMMENT '问卷ID',
    user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
    type ENUM('self', 'other') NOT NULL COMMENT '问卷类型：自己/他人',
    basic_info JSON NOT NULL COMMENT '基本信息',
    male_specific JSON COMMENT '男性特定信息',
    female_specific JSON COMMENT '女性特定信息',
    hypertension JSON COMMENT '高血压信息',
    other_conditions JSON COMMENT '其他疾病信息',
    lifestyle JSON COMMENT '生活方式信息',
    diet JSON COMMENT '饮食信息',
    exercise JSON COMMENT '运动信息',
    sleep JSON COMMENT '睡眠信息',
    occupation JSON COMMENT '职业信息',
    smoking JSON COMMENT '吸烟信息',
    drinking JSON COMMENT '饮酒信息',
    stress JSON COMMENT '压力信息',
    weight JSON COMMENT '体重信息',
    lab_tests JSON COMMENT '实验室检查指标：LDL-C、HDL-C、LDL-C/HDL-C比值等',
    coronary_lesion JSON COMMENT '冠状动脉病变信息：病变支数、SYNTAX评分等',
    target_info JSON COMMENT '目标信息',
    risk_score INT COMMENT '风险分数',
    risk_level VARCHAR(20) COMMENT '风险等级',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_risk_score (risk_score),
    INDEX idx_created_at (created_at),
    INDEX idx_user_created (user_id, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='问卷表';

-- =====================================================
-- 3. 健康数据表
-- =====================================================
CREATE TABLE IF NOT EXISTS health_data (
    id VARCHAR(36) PRIMARY KEY COMMENT '健康数据ID',
    user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
    type VARCHAR(50) NOT NULL COMMENT '数据类型',
    value VARCHAR(100) NOT NULL COMMENT '数据值',
    unit VARCHAR(20) COMMENT '单位',
    recorded_at TIMESTAMP NOT NULL COMMENT '记录时间',
    notes TEXT COMMENT '备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_type (type),
    INDEX idx_recorded_at (recorded_at),
    INDEX idx_user_type (user_id, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康数据表';

-- =====================================================
-- 4. 健康提醒表
-- =====================================================
CREATE TABLE IF NOT EXISTS health_reminders (
    id VARCHAR(255) PRIMARY KEY COMMENT '提醒ID',
    user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
    type VARCHAR(50) NOT NULL COMMENT '提醒类型',
    title VARCHAR(100) NOT NULL COMMENT '提醒标题',
    description TEXT COMMENT '提醒描述',
    icon VARCHAR(10) COMMENT '图标',
    scheduled_time TIME COMMENT '计划时间',
    priority ENUM('低', '中', '高') COMMENT '优先级',
    completed BOOLEAN DEFAULT FALSE COMMENT '是否完成',
    date DATE NOT NULL COMMENT '日期',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_date (date),
    INDEX idx_type (type),
    INDEX idx_completed (completed),
    INDEX idx_user_date (user_id, date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康提醒表';

-- =====================================================
-- 5. 健康知识表
-- =====================================================
CREATE TABLE IF NOT EXISTS health_knowledge (
    id VARCHAR(36) PRIMARY KEY COMMENT '知识ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    description TEXT COMMENT '描述',
    icon VARCHAR(10) COMMENT '图标',
    category VARCHAR(50) NOT NULL COMMENT '分类',
    content TEXT NOT NULL COMMENT '内容',
    tags JSON COMMENT '标签',
    read_time VARCHAR(20) COMMENT '阅读时间',
    difficulty ENUM('初级', '中级', '高级') COMMENT '难度',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_difficulty (difficulty),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX idx_content (title, description, content)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康知识表';

-- =====================================================
-- 6. 生活习惯建议表
-- =====================================================
CREATE TABLE IF NOT EXISTS health_habits (
    id VARCHAR(36) PRIMARY KEY COMMENT '习惯ID',
    category VARCHAR(50) NOT NULL COMMENT '分类',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    description TEXT NOT NULL COMMENT '描述',
    icon VARCHAR(10) COMMENT '图标',
    tips JSON COMMENT '建议',
    difficulty ENUM('低', '中', '高') COMMENT '难度',
    benefits JSON COMMENT '好处',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_category (category),
    INDEX idx_difficulty (difficulty),
    FULLTEXT INDEX idx_content (title, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生活习惯建议表';

-- =====================================================
-- 7. 系统配置表
-- =====================================================
CREATE TABLE IF NOT EXISTS system_config (
    id VARCHAR(36) PRIMARY KEY COMMENT '配置ID',
    config_key VARCHAR(100) UNIQUE NOT NULL COMMENT '配置键',
    config_value JSON NOT NULL COMMENT '配置值',
    description TEXT COMMENT '描述',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- =====================================================
-- 8. 地区数据表
-- =====================================================
CREATE TABLE IF NOT EXISTS regions (
    id VARCHAR(36) PRIMARY KEY COMMENT '地区ID',
    code VARCHAR(20) UNIQUE NOT NULL COMMENT '地区代码',
    name VARCHAR(100) NOT NULL COMMENT '地区名称',
    parent_code VARCHAR(20) COMMENT '父级代码',
    level TINYINT NOT NULL COMMENT '级别',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_code (code),
    INDEX idx_parent_code (parent_code),
    INDEX idx_level (level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='地区数据表';

-- =====================================================
-- 9. 风险评估报告表
-- =====================================================
CREATE TABLE IF NOT EXISTS risk_reports (
    id VARCHAR(36) PRIMARY KEY COMMENT '报告ID',
    questionnaire_id VARCHAR(36) NOT NULL COMMENT '问卷ID',
    overall_risk JSON NOT NULL COMMENT '总体风险',
    risk_factors JSON NOT NULL COMMENT '风险因素',
    recommendations JSON NOT NULL COMMENT '建议',
    comparison JSON COMMENT '对比数据',
    trends JSON COMMENT '趋势数据',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id) ON DELETE CASCADE,
    INDEX idx_questionnaire_id (questionnaire_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险评估报告表';

-- =====================================================
-- 10. 个性化建议表
-- =====================================================
CREATE TABLE IF NOT EXISTS personalized_recommendations (
    id VARCHAR(36) PRIMARY KEY COMMENT '建议ID',
    questionnaire_id VARCHAR(36) NOT NULL COMMENT '问卷ID',
    recommendations JSON NOT NULL COMMENT '建议内容',
    health_goals JSON COMMENT '健康目标',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (questionnaire_id) REFERENCES questionnaires(id) ON DELETE CASCADE,
    INDEX idx_questionnaire_id (questionnaire_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='个性化建议表';

-- =====================================================
-- 11. 用户统计表
-- =====================================================
CREATE TABLE IF NOT EXISTS user_statistics (
    id VARCHAR(36) PRIMARY KEY COMMENT '统计ID',
    user_id VARCHAR(36) NOT NULL COMMENT '用户ID',
    total_questionnaires INT DEFAULT 0 COMMENT '总问卷数',
    average_risk_score INT DEFAULT 0 COMMENT '平均风险分数',
    risk_trend VARCHAR(20) COMMENT '风险趋势',
    completed_reminders INT DEFAULT 0 COMMENT '完成提醒数',
    health_data_records INT DEFAULT 0 COMMENT '健康数据记录数',
    last_assessment TIMESTAMP COMMENT '最后评估时间',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户统计表';

-- =====================================================
-- 12. 风险分布统计表
-- =====================================================
CREATE TABLE IF NOT EXISTS risk_distribution (
    id VARCHAR(36) PRIMARY KEY COMMENT '统计ID',
    risk_level VARCHAR(20) NOT NULL COMMENT '风险等级',
    count INT NOT NULL COMMENT '数量',
    percentage DECIMAL(5,2) NOT NULL COMMENT '百分比',
    average_score INT NOT NULL COMMENT '平均分数',
    total_users INT NOT NULL COMMENT '总用户数',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_risk_level (risk_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险分布统计表';

-- =====================================================
-- 13. 对话表（聊天功能）
-- =====================================================
CREATE TABLE IF NOT EXISTS conversations (
    id VARCHAR(64) PRIMARY KEY COMMENT '对话ID',
    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
    title VARCHAR(255) DEFAULT NULL COMMENT '对话标题',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='对话表';

-- =====================================================
-- 14. 聊天消息表（聊天功能）
-- =====================================================
CREATE TABLE IF NOT EXISTS chat_messages (
    id VARCHAR(64) PRIMARY KEY COMMENT '消息ID',
    conversation_id VARCHAR(64) NOT NULL COMMENT '对话ID',
    role ENUM('user', 'assistant', 'system') NOT NULL COMMENT '消息角色',
    content TEXT NOT NULL COMMENT '消息内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_conversation_id (conversation_id),
    INDEX idx_created_at (created_at),
    FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- =====================================================
-- 插入初始数据
-- =====================================================

-- 插入系统配置
INSERT INTO system_config (id, config_key, config_value, description) VALUES
(UUID(), 'app_config', '{
    "appVersion": "1.0.0",
    "minVersion": "1.0.0",
    "updateRequired": false,
    "features": {
        "questionnaire": true,
        "analysis": true,
        "healthAssistant": true
    },
    "questionnaire": {
        "maxAge": 85,
        "minAge": 20,
        "races": ["汉族", "回族", "藏族", "维吾尔族", "蒙古族", "其他"],
        "educations": ["高中及以下", "大专", "本科", "硕士", "博士及以上"],
        "incomes": ["< 5k / 月", "5k - 10k / 月", "10k - 20k / 月", "> 20k / 月"]
    }
}', '应用基础配置')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);

INSERT INTO system_config (id, config_key, config_value, description) VALUES
(UUID(), 'questionnaire_options', '{
    "diet": {
        "types": ["高盐高脂肪", "低盐低脂肪", "中等", "其他"],
        "foods": ["肉类（瘦肉，禽类等）", "脂肪类（动物内脏，肥肉等）", "豆制品", "鱼类", "蛋类", "蔬菜", "奶类", "甜食", "水果"]
    },
    "exercise": {
        "levels": ["经常锻炼", "偶尔锻炼", "不锻炼"],
        "frequencies": ["每天坚持运动一小时左右", "每周运动一次", "每月运动一次", "几乎不运动"]
    },
    "sleep": {
        "qualities": ["良好", "一般", "较差"]
    },
    "occupation": {
        "types": ["体力劳动", "脑力劳动", "其他"],
        "workHours": ["40小时以下", "41-50小时", "51-60小时", "60小时以上"]
    },
    "smoking": {
        "habits": ["从来不吸烟", "过去吸现在已戒", "一直在吸烟"],
        "years": ["1年内", "1-5年", "6-10年", "10年以上"],
        "dailyAmounts": ["偶尔", "5-10支", "11-20支", "20支以上"]
    },
    "drinking": {
        "frequencies": ["每日", "每周2次以上", "每月小于5次", "一年小于5次", "从不"]
    },
    "stress": {
        "workStress": ["非常大", "很大", "较大", "不大"],
        "anxietyLevels": ["从不或偶尔", "有时", "经常", "总是"]
    },
    "weight": {
        "statuses": ["偏瘦", "正常", "超重", "肥胖"]
    }
}', '问卷选项配置')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);

-- 插入健康知识数据
INSERT INTO health_knowledge (id, title, description, icon, category, content, tags, read_time, difficulty) VALUES
(UUID(), '心血管健康基础知识', '了解心脏保护的基本知识', '❤️', '心血管', '心血管疾病是全球主要的死亡原因之一。了解心血管健康的基本知识对于预防疾病至关重要。

## 什么是心血管疾病？
心血管疾病是指影响心脏和血管的疾病，包括：
- 冠心病（心肌梗死）
- 中风
- 高血压
- 心律失常
- 心力衰竭

## 主要危险因素
1. **不可改变因素**：
   - 年龄（男性45岁以上，女性55岁以上）
   - 性别（男性风险较高）
   - 家族史

2. **可改变因素**：
   - 吸烟
   - 高血压
   - 高胆固醇
   - 糖尿病
   - 缺乏运动
   - 肥胖
   - 压力过大

## 预防措施
1. **健康饮食**：低盐、低脂、高纤维
2. **规律运动**：每周至少150分钟中等强度运动
3. **戒烟限酒**：完全戒烟，限制饮酒
4. **控制体重**：保持健康体重
5. **定期体检**：监测血压、血糖、血脂
6. **管理压力**：学会放松技巧

## 早期症状识别
- 胸痛或不适
- 呼吸急促
- 疲劳
- 头晕
- 心悸
- 腿部肿胀

如果出现这些症状，应及时就医。', '["心脏", "血管", "预防", "健康"]', '5分钟', '初级'),
(UUID(), '健康饮食指南', '科学合理的饮食搭配', '🥗', '饮食', '健康的饮食习惯是预防心血管疾病的重要措施。

## 饮食原则
1. **均衡营养**：保证各种营养素的平衡摄入
2. **控制热量**：避免过量摄入导致肥胖
3. **减少盐分**：每日盐摄入量不超过6克
4. **限制脂肪**：减少饱和脂肪和反式脂肪摄入
5. **增加纤维**：多吃蔬菜、水果、全谷物

## 推荐食物
- **蔬菜**：深绿色蔬菜、胡萝卜、西红柿等
- **水果**：苹果、香蕉、橙子、浆果等
- **全谷物**：燕麦、糙米、全麦面包等
- **蛋白质**：鱼类、豆类、坚果、瘦肉
- **健康脂肪**：橄榄油、牛油果、坚果

## 避免食物
- 高盐食物：腌制食品、快餐
- 高糖食物：含糖饮料、甜点
- 高脂食物：油炸食品、肥肉
- 加工食品：香肠、培根等

## 饮食建议
1. 每天至少5份蔬菜水果
2. 选择全谷物而非精制谷物
3. 每周至少2次鱼类
4. 限制红肉摄入
5. 多喝水，少喝含糖饮料', '["饮食", "营养", "健康", "预防"]', '3分钟', '初级'),
(UUID(), '运动与心血管健康', '科学运动保护心脏', '🏃', '运动', '规律的运动是维护心血管健康的重要方式。

## 运动的好处
1. **强化心脏**：提高心脏泵血效率
2. **改善循环**：促进血液循环
3. **控制体重**：帮助维持健康体重
4. **降低血压**：减少高血压风险
5. **改善血脂**：提高好胆固醇，降低坏胆固醇
6. **减少压力**：释放内啡肽，改善心情

## 推荐运动类型
### 有氧运动
- 快走、慢跑
- 游泳
- 骑自行车
- 跳舞
- 太极拳

### 力量训练
- 举重
- 俯卧撑
- 深蹲
- 引体向上

### 柔韧性训练
- 瑜伽
- 拉伸
- 普拉提

## 运动强度
- **低强度**：可以轻松交谈
- **中等强度**：稍微出汗，可以简短交谈
- **高强度**：大量出汗，难以交谈

## 运动建议
1. 每周至少150分钟中等强度有氧运动
2. 每周至少2次力量训练
3. 循序渐进，避免过度运动
4. 运动前热身，运动后拉伸
5. 如有心脏问题，请咨询医生

## 注意事项
- 运动前进行健康评估
- 选择适合的运动强度
- 注意运动安全
- 及时补充水分
- 出现不适立即停止', '["运动", "心脏", "健康", "锻炼"]', '4分钟', '中级')
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 插入生活习惯建议数据
INSERT INTO health_habits (id, category, title, description, icon, tips, difficulty, benefits) VALUES
(UUID(), '饮水', '充足饮水', '每天至少喝 8 杯水，保持身体水分平衡', '💧', '["起床后喝一杯温水", "餐前 30 分钟喝水", "运动后及时补充水分", "睡前 2 小时减少饮水"]', '低', '["促进新陈代谢", "维持身体机能", "改善皮肤状态"]'),
(UUID(), '运动', '规律运动', '每周至少进行 150 分钟中等强度运动', '🏃', '["选择喜欢的运动方式", "循序渐进增加强度", "运动前充分热身", "运动后适当拉伸"]', '中', '["增强心肺功能", "控制体重", "改善心情", "提高免疫力"]'),
(UUID(), '睡眠', '充足睡眠', '每天保证 7-9 小时优质睡眠', '😴', '["固定作息时间", "睡前避免电子设备", "保持卧室安静黑暗", "睡前放松身心"]', '中', '["恢复身体机能", "提高免疫力", "改善记忆", "调节情绪"]'),
(UUID(), '饮食', '均衡饮食', '保持营养均衡的饮食习惯', '🥗', '["多吃蔬菜水果", "控制盐分摄入", "选择全谷物", "适量蛋白质"]', '中', '["提供充足营养", "控制体重", "预防疾病", "提高免疫力"]')
ON DUPLICATE KEY UPDATE title = VALUES(title);

-- 插入地区数据（示例）
INSERT INTO regions (id, code, name, parent_code, level) VALUES
(UUID(), '110000', '北京市', NULL, 1),
(UUID(), '110100', '北京市', '110000', 2),
(UUID(), '110101', '东城区', '110100', 3),
(UUID(), '110102', '西城区', '110100', 3),
(UUID(), '120000', '天津市', NULL, 1),
(UUID(), '120100', '天津市', '120000', 2),
(UUID(), '120101', '和平区', '120100', 3),
(UUID(), '120102', '河东区', '120100', 3),
(UUID(), '310000', '上海市', NULL, 1),
(UUID(), '310100', '上海市', '310000', 2),
(UUID(), '310101', '黄浦区', '310100', 3),
(UUID(), '310102', '徐汇区', '310100', 3)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- =====================================================
-- 创建视图
-- =====================================================

-- 用户问卷统计视图
CREATE OR REPLACE VIEW user_questionnaire_stats AS
SELECT 
    u.id as user_id,
    u.username,
    COUNT(q.id) as total_questionnaires,
    AVG(q.risk_score) as average_risk_score,
    MAX(q.created_at) as last_assessment
FROM users u
LEFT JOIN questionnaires q ON u.id = q.user_id
GROUP BY u.id, u.username;

-- =====================================================
-- 完成提示
-- =====================================================
SELECT '数据库初始化完成！' AS message;
SELECT COUNT(*) AS total_tables FROM information_schema.tables 
WHERE table_schema = 'coronary_heart_disease';

