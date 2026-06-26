# 冠心病检测与预防系统 - 后端接口

## 项目概述

基于Spring Boot的冠心病检测与预防系统后端，提供RESTful API接口，支持用户认证、问卷数据收集、风险评估分析、健康助手等功能。

## 技术栈

- **框架**: Spring Boot 2.7.18
- **数据库**: MySQL 8.0
- **安全**: Spring Security + JWT
- **ORM**: Spring Data JPA
- **缓存**: Redis
- **构建工具**: Maven

## 项目结构

```
src/main/java/com/coronary/heartdisease/
├── CoronaryHeartDiseaseApplication.java    # 启动类
├── common/                                 # 通用类
│   └── Result.java                        # 统一响应结果
├── config/                                # 配置类
│   └── WebConfig.java                     # Web配置
├── controller/                            # 控制器层
│   ├── AuthController.java                # 认证控制器
│   ├── QuestionnaireController.java       # 问卷控制器
│   ├── HealthController.java              # 健康助手控制器
│   ├── SystemController.java              # 系统配置控制器
│   ├── UserController.java                # 用户控制器
│   └── AnalysisController.java            # 分析控制器
├── dto/                                   # 数据传输对象
│   ├── AuthRequest.java                   # 认证请求DTO
│   ├── AuthResponse.java                  # 认证响应DTO
│   ├── LoginRequest.java                  # 登录请求DTO
│   ├── QuestionnaireRequest.java          # 问卷请求DTO
│   ├── QuestionnaireResponse.java         # 问卷响应DTO
│   ├── UserProfileRequest.java            # 用户资料请求DTO
│   └── UserProfileResponse.java           # 用户资料响应DTO
├── entity/                                # 实体类
│   ├── User.java                          # 用户实体
│   ├── Questionnaire.java                 # 问卷实体
│   ├── HealthReminder.java                # 健康提醒实体
│   └── SystemConfig.java                  # 系统配置实体
├── exception/                             # 异常处理
│   └── GlobalExceptionHandler.java        # 全局异常处理器
├── repository/                            # 数据访问层
│   ├── UserRepository.java                # 用户Repository
│   ├── QuestionnaireRepository.java       # 问卷Repository
│   ├── HealthReminderRepository.java      # 健康提醒Repository
│   └── SystemConfigRepository.java        # 系统配置Repository
├── security/                              # 安全配置
│   ├── SecurityConfig.java                # 安全配置
│   ├── JwtAuthenticationFilter.java       # JWT认证过滤器
│   └── CustomUserDetailsService.java      # 自定义用户详情服务
├── service/                               # 服务层
│   ├── AuthService.java                   # 认证服务
│   ├── QuestionnaireService.java          # 问卷服务
│   ├── HealthService.java                 # 健康助手服务
│   ├── SystemConfigService.java           # 系统配置服务
│   ├── UserService.java                   # 用户服务
│   └── AnalysisService.java               # 分析服务
└── util/                                  # 工具类
    └── JwtUtil.java                       # JWT工具类
```

## 快速开始

### 1. 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 2. 数据库配置

执行 `database_init.sql` 文件创建数据库和表结构：

```bash
mysql -h <your-db-host> -P <port> -u <username> -p coronary_heart_disease < database_init.sql
```

### 3. 配置文件

通过环境变量配置数据库连接信息（参见 `.env.example`）：

```bash
export DB_URL=jdbc:mysql://<your-db-host>:3306/coronary_heart_disease?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
export DB_USERNAME=<your-username>
export DB_PASSWORD=<your-password>
export JWT_SECRET=<your-jwt-secret>
export DEEPSEEK_API_KEY=<your-deepseek-api-key>
```

### 4. 启动应用

```bash
# 编译项目
mvn clean compile

# 运行应用
mvn spring-boot:run
```

应用将在 `http://localhost:8080/api` 启动。

## API接口文档

### 基础信息

- **基础URL**: `http://localhost:8080/api`
- **认证方式**: JWT Token (Bearer Token)
- **请求头**: `Content-Type: application/json`
- **响应格式**: JSON

### 核心接口

#### 1. 用户认证

- `POST /auth/register` - 用户注册
- `POST /auth/login` - 用户登录
- `POST /auth/refresh` - 刷新Token

#### 2. 问卷数据收集

- `POST /questionnaire/submit` - 提交问卷数据（核心接口）
- `GET /questionnaire/history` - 获取问卷历史
- `GET /questionnaire/{id}` - 获取问卷详情

#### 3. 健康助手

- `GET /health/reminders` - 获取健康提醒
- `PUT /health/reminders/{id}` - 更新提醒状态
- `GET /health/habits` - 获取生活习惯建议
- `GET /health/knowledge` - 获取健康知识

#### 4. 系统配置

- `GET /system/config` - 获取系统配置
- `GET /system/regions` - 获取地区数据

#### 5. 用户资料管理

- `GET /user/profile` - 获取用户资料
- `PUT /user/profile` - 更新用户资料
- `POST /user/avatar` - 上传头像
- `PUT /user/password` - 修改密码

#### 6. 风险评估分析

- `GET /analysis/report/{id}` - 获取风险分析报告
- `GET /analysis/recommendations/{id}` - 获取个性化建议

## 测试接口

### 1. 测试API连通性

```bash
curl http://localhost:8080/api/system/config
```

### 2. 用户注册

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "123456",
    "confirmPassword": "123456"
  }'
```

### 3. 用户登录

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "account": "testuser",
    "password": "123456"
  }'
```

### 4. 提交问卷（需要认证）

```bash
curl -X POST http://localhost:8080/api/questionnaire/submit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "X-User-Id: YOUR_USER_ID" \
  -d '{
    "basicInfo": {
      "age": 30,
      "gender": "男",
      "race": "汉族"
    },
    "diet": {
      "type": "中等",
      "foods": ["蔬菜", "水果"]
    },
    "exercise": {
      "level": "经常锻炼",
      "frequency": "每天坚持运动一小时左右"
    },
    "sleep": {
      "quality": "良好"
    },
    "occupation": {
      "type": "脑力劳动",
      "workHours": "41-50小时"
    },
    "smoking": {
      "habit": "从来不吸烟"
    },
    "drinking": {
      "frequency": "每月小于5次"
    },
    "stress": {
      "workStress": "较大",
      "anxietyLevel": "有时"
    },
    "weight": {
      "status": "正常"
    },
    "predictionType": "self"
  }'
```

## 数据库设计

### 主要表结构

1. **users** - 用户表
2. **questionnaires** - 问卷表（包含新增字段）
3. **health_reminders** - 健康提醒表
4. **system_config** - 系统配置表
5. **health_knowledge** - 健康知识表
6. **health_habits** - 生活习惯建议表

### 新增问卷字段

系统支持以下新增问卷字段：

- **diet** - 饮食习惯
- **exercise** - 体育锻炼
- **sleep** - 睡眠质量
- **occupation** - 职业工作
- **smoking** - 详细吸烟情况
- **drinking** - 饮酒情况
- **stress** - 压力评估
- **weight** - 体重状况

## 风险评估算法

系统采用多因子风险评估模型，综合考虑：

1. **基础因子**: 年龄、性别、种族
2. **生活方式因子**: 吸烟、饮酒、运动、饮食
3. **健康因子**: 血压、血糖、血脂、体重
4. **心理因子**: 压力、焦虑
5. **职业因子**: 工作类型、工作时间

风险分数范围：0-100分
- 0-29分：低风险
- 30-59分：中等风险
- 60-100分：高风险

## 安全特性

1. **JWT认证**: 使用JWT Token进行身份验证
2. **密码加密**: 使用BCrypt加密存储密码
3. **CORS支持**: 支持跨域请求
4. **参数验证**: 全面的输入参数验证
5. **异常处理**: 统一的异常处理机制

## 部署说明

### 1. 生产环境配置

所有敏感信息通过环境变量注入，不要在配置文件中写入真实凭据：

```bash
export DB_URL=jdbc:mysql://<your-db-host>:3306/coronary_heart_disease?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
export DB_USERNAME=<your-username>
export DB_PASSWORD=<your-password>
export JWT_SECRET=<generate-a-strong-random-secret>
export DEEPSEEK_API_KEY=<your-deepseek-api-key>
```

### 2. Docker部署

```dockerfile
FROM openjdk:17-jre-alpine
COPY target/coronary-heart-disease-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### 3. 环境变量

所有敏感配置通过环境变量注入，详见 `.env.example`：

```bash
export DB_URL=jdbc:mysql://<your-db-host>:3306/coronary_heart_disease?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
export DB_USERNAME=<your-username>
export DB_PASSWORD=<your-password>
export JWT_SECRET=<your-jwt-secret>
export DEEPSEEK_API_KEY=<your-deepseek-api-key>
```

## 开发说明

### 1. 代码规范

- 使用Lombok减少样板代码
- 统一的异常处理
- 完整的参数验证
- 详细的日志记录

### 2. 测试

```bash
# 运行单元测试
mvn test

# 运行集成测试
mvn verify
```

### 3. 代码检查

```bash
# 代码格式化
mvn spotless:apply

# 代码检查
mvn checkstyle:check
```

## 常见问题

### 1. 数据库连接失败

检查数据库连接配置和网络连通性。

### 2. JWT Token无效

检查Token是否过期或格式是否正确。

### 3. 参数验证失败

检查请求参数是否符合API文档要求。

## 更新日志

### v1.0.0 (2024-01-01)

- 初始版本发布
- 支持用户认证和问卷数据收集
- 实现风险评估分析
- 提供健康助手功能
- 支持新增问卷字段

## 许可证

MIT License

## 联系方式

如有问题，请联系开发团队。