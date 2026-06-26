# 历史风险评估报告接口设计文档

## 📋 需求概述

在首页添加一个可查看历史风险评估报告的页面，需要提供以下功能：
1. 查看用户的所有历史风险评估报告列表
2. 查看每个报告的详细信息
3. 查看报告统计信息（用于首页展示）

## 🔌 需要编写的接口

### 1. 获取用户历史风险评估报告列表 ⭐ **核心接口**

**接口路径**: `GET /api/analysis/reports/history`

**功能**: 获取当前用户的所有历史风险评估报告列表，包含报告摘要信息

**请求参数**:
- `page` (可选，默认1): 页码
- `limit` (可选，默认10): 每页数量
- `sort` (可选，默认"desc"): 排序方式，"desc"按时间倒序，"asc"按时间正序

**请求头**:
- `X-User-Id`: 用户ID（必需）

**响应示例**:
```json
{
  "code": 200,
  "message": "获取历史报告列表成功",
  "data": {
    "list": [
      {
        "questionnaireId": "uuid-123",
        "riskScore": 65,
        "riskLevel": "高风险",
        "createdAt": "2024-12-04 10:30:00",
        "overallRisk": {
          "score": 65,
          "level": "高风险",
          "description": "您的心血管疾病风险较高，建议立即采取行动并咨询医生"
        },
        "mainRiskFactors": [
          {
            "name": "年龄",
            "riskLevel": "高",
            "contribution": 30
          },
          {
            "name": "低密度脂蛋白胆固醇（LDL-C）",
            "riskLevel": "高",
            "contribution": 25
          }
        ],
        "hasFullReport": true
      }
    ],
    "total": 15,
    "page": 1,
    "limit": 10,
    "totalPages": 2
  }
}
```

**实现要点**:
- 需要关联查询 `questionnaires` 和 `risk_reports` 表
- 只返回当前用户的报告
- 如果报告不存在，可以返回问卷基本信息，但 `hasFullReport` 为 false
- 支持分页和排序

---

### 2. 获取报告统计信息 ⭐ **首页展示接口**

**接口路径**: `GET /api/analysis/reports/statistics`

**功能**: 获取用户风险评估报告的统计信息，用于首页展示

**请求头**:
- `X-User-Id`: 用户ID（必需）

**响应示例**:
```json
{
  "code": 200,
  "message": "获取报告统计信息成功",
  "data": {
    "totalReports": 15,
    "latestReport": {
      "questionnaireId": "uuid-123",
      "riskScore": 65,
      "riskLevel": "高风险",
      "createdAt": "2024-12-04 10:30:00"
    },
    "previousReport": {
      "questionnaireId": "uuid-456",
      "riskScore": 70,
      "riskLevel": "高风险",
      "createdAt": "2024-11-15 14:20:00"
    },
    "trend": {
      "scoreChange": -5,
      "levelChange": "improved",
      "description": "风险分数下降5分，风险有所改善"
    },
    "averageRiskScore": 68.5,
    "riskDistribution": {
      "低风险": 2,
      "中风险": 8,
      "高风险": 5
    },
    "lastAssessmentDate": "2024-12-04",
    "nextAssessmentDate": "2025-06-04"
  }
}
```

**实现要点**:
- 获取最近两次报告用于趋势对比
- 计算平均风险分数
- 统计风险等级分布
- 计算下次评估日期（通常为6个月后）

---

### 3. 获取单个报告的详细信息 ✅ **已存在，需增强**

**接口路径**: `GET /api/analysis/report/{questionnaireId}`

**功能**: 获取指定问卷的完整风险分析报告

**当前状态**: 已实现，但需要添加用户权限验证

**需要增强**:
- 验证该报告是否属于当前用户
- 如果报告不存在，尝试实时生成

**请求参数**:
- `questionnaireId`: 问卷ID（路径参数）

**请求头**:
- `X-User-Id`: 用户ID（必需，用于权限验证）

**响应**: 与现有接口相同，但需要确保用户只能访问自己的报告

---

### 4. 获取报告对比分析 ⭐ **可选接口**

**接口路径**: `GET /api/analysis/reports/compare`

**功能**: 对比两个历史报告，显示变化趋势

**请求参数**:
- `questionnaireId1`: 第一个问卷ID（必需）
- `questionnaireId2`: 第二个问卷ID（必需，通常是更早的报告）

**请求头**:
- `X-User-Id`: 用户ID（必需）

**响应示例**:
```json
{
  "code": 200,
  "message": "获取报告对比成功",
  "data": {
    "report1": {
      "questionnaireId": "uuid-123",
      "riskScore": 65,
      "riskLevel": "高风险",
      "createdAt": "2024-12-04"
    },
    "report2": {
      "questionnaireId": "uuid-456",
      "riskScore": 70,
      "riskLevel": "高风险",
      "createdAt": "2024-11-15"
    },
    "comparison": {
      "scoreChange": -5,
      "levelChange": "improved",
      "riskFactorsChanged": [
        {
          "name": "低密度脂蛋白胆固醇（LDL-C）",
          "before": "3.8 mmol/L",
          "after": "3.2 mmol/L",
          "change": "improved"
        }
      ],
      "recommendationsChanged": [
        {
          "category": "血脂管理",
          "status": "improved",
          "description": "LDL-C已从3.8降至3.2，继续努力"
        }
      ]
    }
  }
}
```

---

## 📊 数据库查询需求

### 需要新增的 Repository 方法

在 `RiskReportRepository` 中需要添加：

```java
// 根据用户ID查询所有报告（通过关联查询）
@Query("SELECT rr FROM RiskReport rr " +
       "JOIN Questionnaire q ON rr.questionnaireId = q.id " +
       "WHERE q.userId = :userId " +
       "ORDER BY q.createdAt DESC")
Page<RiskReport> findByUserIdOrderByCreatedAtDesc(@Param("userId") String userId, Pageable pageable);

// 查询用户最近一次报告
@Query("SELECT rr FROM RiskReport rr " +
       "JOIN Questionnaire q ON rr.questionnaireId = q.id " +
       "WHERE q.userId = :userId " +
       "ORDER BY q.createdAt DESC")
List<RiskReport> findLatestByUserId(@Param("userId") String userId, Pageable pageable);

// 统计用户报告数量
@Query("SELECT COUNT(rr) FROM RiskReport rr " +
       "JOIN Questionnaire q ON rr.questionnaireId = q.id " +
       "WHERE q.userId = :userId")
long countByUserId(@Param("userId") String userId);
```

或者更简单的方式：在 `QuestionnaireRepository` 中查询问卷，然后通过 `questionnaireId` 查询对应的报告。

---

## 🎯 实现优先级

### 高优先级（必须实现）
1. ✅ **获取用户历史风险评估报告列表** (`GET /api/analysis/reports/history`)
   - 这是核心功能，首页必须使用

2. ✅ **获取报告统计信息** (`GET /api/analysis/reports/statistics`)
   - 用于首页展示统计卡片

3. ✅ **增强现有报告详情接口** (`GET /api/analysis/report/{questionnaireId}`)
   - 添加用户权限验证

### 中优先级（建议实现）
4. ⭐ **获取报告对比分析** (`GET /api/analysis/reports/compare`)
   - 增强用户体验，但不是必需功能

---

## 📝 实现建议

### 1. 在 `AnalysisController` 中添加新接口

```java
@GetMapping("/reports/history")
public Result<Map<String, Object>> getHistoryReports(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "10") int limit,
        @RequestParam(defaultValue = "desc") String sort,
        HttpServletRequest httpRequest) {
    // 实现逻辑
}

@GetMapping("/reports/statistics")
public Result<Map<String, Object>> getReportStatistics(
        HttpServletRequest httpRequest) {
    // 实现逻辑
}
```

### 2. 在 `AnalysisService` 中添加业务逻辑方法

```java
public Map<String, Object> getHistoryReports(String userId, int page, int limit, String sort) {
    // 查询用户的问卷列表
    // 关联查询风险报告
    // 构建响应数据
}

public Map<String, Object> getReportStatistics(String userId) {
    // 查询统计信息
    // 计算趋势
    // 构建响应数据
}
```

### 3. 在 `RiskReportRepository` 或 `QuestionnaireRepository` 中添加查询方法

建议在 `QuestionnaireRepository` 中添加方法，因为可以通过 `userId` 直接查询问卷，然后通过 `questionnaireId` 查询报告。

---

## 🔒 安全考虑

1. **用户权限验证**: 所有接口必须验证用户只能访问自己的报告
2. **参数验证**: 验证 `questionnaireId` 是否属于当前用户
3. **分页限制**: 限制每页最大数量，防止性能问题

---

## 📱 前端使用示例

### 获取历史报告列表
```javascript
// 获取历史报告列表
const getHistoryReports = async (page = 1, limit = 10) => {
  const response = await request.get('/api/analysis/reports/history', {
    params: { page, limit },
    headers: { 'X-User-Id': userId }
  });
  return response.data;
};
```

### 获取统计信息
```javascript
// 获取报告统计信息（用于首页）
const getReportStatistics = async () => {
  const response = await request.get('/api/analysis/reports/statistics', {
    headers: { 'X-User-Id': userId }
  });
  return response.data;
};
```

---

## ✅ 检查清单

- [ ] 实现 `GET /api/analysis/reports/history` 接口
- [ ] 实现 `GET /api/analysis/reports/statistics` 接口
- [ ] 增强 `GET /api/analysis/report/{questionnaireId}` 接口（添加权限验证）
- [ ] 在 Repository 中添加必要的查询方法
- [ ] 在 Service 中实现业务逻辑
- [ ] 添加异常处理和日志记录
- [ ] 更新 SecurityConfig（如果需要）
- [ ] 测试接口功能

---

## 📌 注意事项

1. **性能优化**: 如果报告数据量大，考虑添加索引和缓存
2. **数据一致性**: 确保问卷和报告的关联关系正确
3. **错误处理**: 如果报告不存在，应该返回友好的错误信息
4. **分页**: 默认每页10条，最大不超过50条

