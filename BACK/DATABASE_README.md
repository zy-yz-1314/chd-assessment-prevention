# 数据库初始化说明

## 📋 文件说明

`database_init.sql` - 完整的数据库初始化脚本，包含系统所需的所有表结构和初始数据。

## 🚀 使用方法

### 方法 1：使用 MySQL 命令行

```bash
# 方式1：直接执行SQL文件
mysql -u Zeroy -p coronary_heart_disease < database_init.sql

# 方式2：先登录MySQL，再执行
mysql -u Zeroy -p
source database_init.sql;
```

### 方法 2：使用数据库管理工具

1. 打开 MySQL 客户端（如 Navicat、DBeaver、MySQL Workbench 等）
2. 连接到数据库服务器
3. 打开 `database_init.sql` 文件
4. 执行整个脚本

### 方法 3：在应用启动时自动执行

如果配置了 Spring Boot 的自动初始化，可以将脚本放在 `src/main/resources/` 目录下，并配置：

```yaml
spring:
  sql:
    init:
      mode: always
      schema-locations: classpath:database_init.sql
```

## 📊 包含的表结构

脚本包含以下14个表：

1. **users** - 用户表
2. **questionnaires** - 问卷表
3. **health_data** - 健康数据表
4. **health_reminders** - 健康提醒表
5. **health_knowledge** - 健康知识表
6. **health_habits** - 生活习惯建议表
7. **system_config** - 系统配置表
8. **regions** - 地区数据表
9. **risk_reports** - 风险评估报告表
10. **personalized_recommendations** - 个性化建议表
11. **user_statistics** - 用户统计表
12. **risk_distribution** - 风险分布统计表
13. **conversations** - 对话表（聊天功能）
14. **chat_messages** - 聊天消息表（聊天功能）

## 📝 初始数据

脚本会自动插入以下初始数据：

- ✅ 系统配置（app_config、questionnaire_options）
- ✅ 健康知识（3条示例数据）
- ✅ 生活习惯建议（4条示例数据）
- ✅ 地区数据（北京、天津、上海示例数据）

## ⚠️ 注意事项

1. **数据库名称**：脚本会创建名为 `coronary_heart_disease` 的数据库
2. **字符集**：使用 `utf8mb4` 字符集，支持中文和 emoji
3. **外键约束**：所有外键都设置了 `ON DELETE CASCADE`，删除父记录时会自动删除子记录
4. **索引优化**：已为常用查询字段创建索引，提升查询性能
5. **重复执行**：脚本使用 `CREATE TABLE IF NOT EXISTS` 和 `ON DUPLICATE KEY UPDATE`，可以安全地重复执行

## 🔍 验证安装

执行脚本后，可以运行以下 SQL 验证：

```sql
-- 查看所有表
SHOW TABLES;

-- 查看表数量（应该返回14）
SELECT COUNT(*) FROM information_schema.tables 
WHERE table_schema = 'coronary_heart_disease';

-- 检查系统配置
SELECT * FROM system_config;

-- 检查健康知识
SELECT COUNT(*) FROM health_knowledge;
```

## 🔄 更新数据库

如果需要更新现有数据库结构，请：

1. 备份现有数据
2. 查看 `try/` 目录下的更新脚本
3. 按顺序执行更新脚本

## 📞 问题排查

如果遇到问题：

1. **表已存在错误**：脚本已使用 `IF NOT EXISTS`，可以安全忽略
2. **外键约束错误**：确保先创建父表（users）再创建子表
3. **字符集问题**：确保数据库使用 `utf8mb4` 字符集
4. **权限问题**：确保数据库用户有 CREATE、INSERT、INDEX 权限

## 📚 相关文件

- `try/database.sql` - 原始数据库脚本
- `try/database_chat_tables.sql` - 聊天功能表脚本
- `src/main/resources/application.yml` - 数据库连接配置

