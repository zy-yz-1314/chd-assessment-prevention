# 心衡 — 冠心病风险评估与预防小程序

基于 Spring Boot + uni-app 的冠心病（CHD）风险评估与健康管理平台，支持多端运行（微信小程序 / H5 / App）。

## 功能概览

- **冠心病风险评估** — 多因子模型（年龄、生活习惯、实验室指标、心理压力等），输出风险分数与等级
- **问卷数据收集** — 支持基础信息、生活习惯、饮食运动、吸烟饮酒、压力评估、实验室检测等完整维度
- **健康助手** — 基于 DeepSeek AI 的智能健康咨询对话
- **历史风险报告** — 查看历次评估结果与趋势
- **健康知识库** — 冠心病预防与健康生活建议
- **用户系统** — 注册 / 登录（JWT 认证）、个人资料管理

## 技术栈

| 层 | 技术 |
|---|------|
| 后端框架 | Spring Boot 2.7.18 |
| 数据库 | MySQL 8.0 + Redis |
| 安全 | Spring Security + JWT (HS512) |
| ORM | Spring Data JPA |
| AI 对话 | DeepSeek Chat API |
| 前端框架 | uni-app (Vue 3 + Vite + TypeScript) |
| 目标平台 | 微信小程序 / H5 / Android / iOS |

## 项目结构

```
├── BACK/                    # 后端 — Spring Boot REST API
│   ├── src/                 # 源代码
│   ├── database_init.sql    # 数据库初始化脚本
│   └── pom.xml              # Maven 配置
│
├── FRONT/                   # 前端 — uni-app (Vue 3)
│   └── uni-preset-vue-vite/ # 前端工程
│       └── src/
│           ├── pages/       # 页面（12个）
│           ├── components/  # 组件库
│           ├── api/         # API 接口层
│           ├── utils/       # 工具函数
│           └── styles/      # 全局样式
│
├── .gitignore               # Git 忽略规则
└── .env.example             # 环境变量模板
```

## 快速开始

### 环境要求

- JDK 17+ / Maven 3.6+
- MySQL 8.0+ / Redis 6.0+
- Node.js 18+（前端开发）
- DeepSeek API Key（AI 对话功能）

### 1. 配置环境变量

```bash
cp .env.example .env
# 编辑 .env 填入数据库密码、JWT 密钥、DeepSeek API Key
```

### 2. 启动后端

```bash
cd BACK
# 初始化数据库
mysql -u root -p < database_init.sql

# 启动服务（默认 http://localhost:8080/api）
mvn spring-boot:run
```

### 3. 启动前端

```bash
cd FRONT/uni-preset-vue-vite
npm install
# H5 开发
npm run dev:h5
# 微信小程序开发
npm run dev:mp-weixin
```

## 风险评估模型

风险分数范围 0–100，综合考虑：

- 基础因子（年龄、性别、种族）
- 生活方式（吸烟、饮酒、运动、饮食、睡眠）
- 健康指标（血压、血糖、血脂、体重、实验室检测）
- 心理压力（工作压力、焦虑程度）
- 职业因素（工作类型、工作时长）

| 分数 | 等级 |
|------|------|
| 0–29 | 低风险 |
| 30–59 | 中等风险 |
| 60–100 | 高风险 |

## 相关文档

- [后端 API 文档](BACK/README.md)
- [前端接口文档](FRONT/front_api.md)
- [数据库说明](BACK/DATABASE_README.md)
- [实验室检测标准](BACK/LAB_TESTS_STANDARDS.md)
- [风险等级参考](BACK/RISK_LEVEL_REFERENCE.md)
- [测试数据指南](BACK/TEST_DATA_GUIDE.md)
- [数据分析 API 设计](FRONT/DATA_ANALYSIS_API_DESIGN.md)
- [历史风险报告 API](FRONT/HISTORY_RISK_REPORT_API_DESIGN.md)

## License

MIT
