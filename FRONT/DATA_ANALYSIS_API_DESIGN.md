# 历史总体数据分析接口设计文档

## 📋 需求概述

前端新增了历史总体数据分析功能，主要用于统计和分析问卷二（详细指标评估）的相关数据。该功能需要统计：
1. 用户人群中各项指标的数据占比（正常/异常）
2. 各项指标的风险占比（低风险/中风险/高风险）
3. 冠状动脉病变相关统计

## 🔌 需要实现的接口

### 1. 获取历史总体数据分析 ⭐ **核心接口**

**接口路径**: `GET /api/analysis/data/statistics`

**功能**: 获取历史问卷数据的统计分析，包括实验室检查指标统计和冠状动脉病变统计

---

## 📝 接口详细说明

### 请求信息

**请求方法**: `GET`

**请求路径**: `/api/analysis/data/statistics`

**请求头**:
```
Authorization: Bearer {token}
X-User-Id: {userId}
```

**请求参数** (Query Parameters):

| 参数名 | 类型 | 必填 | 说明 | 示例 |
|--------|------|------|------|------|
| startDate | string | 否 | 开始日期，格式：YYYY-MM-DD | 2024-01-01 |
| endDate | string | 否 | 结束日期，格式：YYYY-MM-DD | 2024-12-31 |
| gender | string | 否 | 性别筛选，"男" 或 "女" | 男 |
| ageRange | string | 否 | 年龄范围，格式："20-30" 或 "30-40" 等 | 30-50 |

**说明**:
- 所有筛选参数均为可选，如果不传则统计所有数据
- 日期范围筛选基于问卷创建时间（createdAt）
- 性别筛选基于问卷中的 `basicInfo.gender`
- 年龄范围筛选基于问卷创建时的年龄（需要从出生日期计算）

---

### 响应数据结构

**成功响应** (HTTP 200):

```json
{
  "code": 200,
  "message": "获取数据分析成功",
  "data": {
    "totalCount": 150,           // 总问卷数（符合筛选条件）
    "validCount": 120,           // 有效数据数（有实验室检查指标数据的问卷数）
    "averageRiskScore": 58.5,    // 平均风险分数
    
    // 实验室检查指标统计
    "labTests": {
      // 总胆固醇 (TC)
      "totalCholesterol": {
        "average": 5.1,          // 平均值（mmol/L）
        "distribution": {
          "normal": 65,          // 正常占比（%），正常范围：< 5.2
          "abnormal": 35         // 异常占比（%）
        },
        "riskDistribution": {
          "low": 45,             // 低风险占比（%）
          "medium": 35,          // 中风险占比（%）
          "high": 20             // 高风险占比（%）
        }
      },
      
      // 低密度脂蛋白胆固醇 (LDL-C)
      "ldlc": {
        "average": 3.2,          // 平均值（mmol/L）
        "distribution": {
          "normal": 60,          // 正常占比（%），正常范围：< 3.4
          "abnormal": 40
        },
        "riskDistribution": {
          "low": 40,             // 低风险占比（%）
          "medium": 40,          // 中风险占比（%）
          "high": 20             // 高风险占比（%）
        }
      },
      
      // 高密度脂蛋白胆固醇 (HDL-C)
      "hdlc": {
        "average": 1.2,          // 平均值（mmol/L）
        "distribution": {
          "normal": 70,          // 正常占比（%），正常范围：男性≥1.0，女性≥1.3
          "abnormal": 30
        },
        "riskDistribution": {
          "low": 50,
          "medium": 30,
          "high": 20
        }
      },
      
      // 甘油三酯 (TG)
      "triglycerides": {
        "average": 1.8,          // 平均值（mmol/L）
        "distribution": {
          "normal": 55,          // 正常占比（%），正常范围：< 1.7
          "abnormal": 45
        },
        "riskDistribution": {
          "low": 35,
          "medium": 40,
          "high": 25
        }
      },
      
      // 空腹血糖 (FBG)
      "fastingGlucose": {
        "average": 5.8,          // 平均值（mmol/L）
        "distribution": {
          "normal": 75,          // 正常占比（%），正常范围：< 6.1
          "abnormal": 25
        },
        "riskDistribution": {
          "low": 55,
          "medium": 30,
          "high": 15
        }
      },
      
      // 糖化血红蛋白 (HbA1c)
      "hba1c": {
        "average": 6.0,          // 平均值（%）
        "distribution": {
          "normal": 70,          // 正常占比（%），正常范围：< 6.5
          "abnormal": 30
        },
        "riskDistribution": {
          "low": 50,
          "medium": 35,
          "high": 15
        }
      }
    },
    
    // 冠状动脉病变统计
    "coronaryLesion": {
      "total": 80,               // 有冠状动脉病变数据的问卷总数
      "diseasedBranches": {      // 病变支数分布
        "0": 20,                 // 0支病变的人数
        "1": 30,                 // 1支病变的人数
        "2": 20,                 // 2支病变的人数
        "3": 10                  // 3支病变的人数
      },
      "syntaxScore": {
        "average": 12.5,         // SYNTAX评分平均值
        "min": 5,                // SYNTAX评分最小值
        "max": 35                // SYNTAX评分最大值
      }
    }
  },
  "timestamp": 1703123456789
}
```

**失败响应**:

```json
{
  "code": 400,
  "message": "参数错误：开始日期不能晚于结束日期",
  "timestamp": 1703123456789
}
```

```json
{
  "code": 401,
  "message": "用户未登录",
  "timestamp": 1703123456789
}
```

```json
{
  "code": 500,
  "message": "服务器内部错误",
  "timestamp": 1703123456789
}
```

---

## 🔍 业务逻辑说明

### 1. 数据筛选逻辑

1. **日期筛选**:
   - 筛选条件：`questionnaires.createdAt >= startDate AND questionnaires.createdAt <= endDate`
   - 如果只提供 `startDate`，则查询该日期之后的所有数据
   - 如果只提供 `endDate`，则查询该日期之前的所有数据

2. **性别筛选**:
   - 筛选条件：`questionnaires.basicInfo.gender = gender`
   - 需要在查询时从 JSON 字段中提取性别信息

3. **年龄范围筛选**:
   - 需要从 `basicInfo` 中的出生日期（如果有）或年龄字段计算
   - 格式：`"20-30"` 表示 20-30 岁（包含边界）

### 2. 统计指标说明

#### 2.1 总体统计

- **totalCount**: 符合筛选条件的问卷总数
- **validCount**: 有效数据数（即 `labTests` 不为空或至少有一个指标的问卷数）
- **averageRiskScore**: 所有有效问卷的风险分数平均值（从 `risk_reports` 表中获取 `riskScore` 字段）

#### 2.2 实验室检查指标统计

对于每个指标，需要统计：

1. **平均值 (average)**: 
   - 计算所有有效值的算术平均值
   - 只统计非空且有效的数值

2. **正常/异常占比 (distribution)**:
   - 根据临床参考值判断正常/异常
   - 正常占比 = (正常值数量 / 总有效值数量) × 100
   - 异常占比 = (异常值数量 / 总有效值数量) × 100

3. **风险分布 (riskDistribution)**:
   - 根据指标值和风险等级计算规则，将每个值分类为低风险、中风险、高风险
   - 低风险占比 = (低风险数量 / 总有效值数量) × 100
   - 中风险占比 = (中风险数量 / 总有效值数量) × 100
   - 高风险占比 = (高风险数量 / 总有效值数量) × 100

#### 2.3 正常值范围参考

| 指标 | 正常范围 | 说明 |
|------|----------|------|
| 总胆固醇 (TC) | < 5.2 mmol/L | 冠心病患者建议 < 4.5 |
| 低密度脂蛋白 (LDL-C) | < 3.4 mmol/L | 高危 < 2.6，极高危 < 1.8 |
| 高密度脂蛋白 (HDL-C) | 男性≥1.0，女性≥1.3 mmol/L | 越高越好 |
| 甘油三酯 (TG) | < 1.7 mmol/L | |
| 空腹血糖 (FBG) | < 6.1 mmol/L | 合并糖尿病 < 5.6 |
| 糖化血红蛋白 (HbA1c) | < 6.5 % | |

**注意**: HDL-C 的正常值需要根据性别判断。

#### 2.4 风险等级划分规则

**总胆固醇 (TC)**:
- 低风险: < 5.2 mmol/L
- 中风险: 5.2 - 6.2 mmol/L
- 高风险: ≥ 6.2 mmol/L

**低密度脂蛋白 (LDL-C)**:
- 低风险: < 3.4 mmol/L
- 中风险: 3.4 - 4.1 mmol/L
- 高风险: ≥ 4.1 mmol/L

**高密度脂蛋白 (HDL-C)**:
- 低风险: 男性≥1.0，女性≥1.3 mmol/L
- 中风险: 男性 0.9-1.0，女性 1.1-1.3 mmol/L
- 高风险: 男性<0.9，女性<1.1 mmol/L

**甘油三酯 (TG)**:
- 低风险: < 1.7 mmol/L
- 中风险: 1.7 - 2.3 mmol/L
- 高风险: ≥ 2.3 mmol/L

**空腹血糖 (FBG)**:
- 低风险: < 6.1 mmol/L
- 中风险: 6.1 - 7.0 mmol/L
- 高风险: ≥ 7.0 mmol/L

**糖化血红蛋白 (HbA1c)**:
- 低风险: < 6.5 %
- 中风险: 6.5 - 7.0 %
- 高风险: ≥ 7.0 %

#### 2.5 冠状动脉病变统计

1. **病变支数分布 (diseasedBranches)**:
   - 统计 `coronaryLesion.diseasedBranches` 字段
   - 按 0、1、2、3 支分别统计人数
   - 只统计有 `coronaryLesion` 数据的问卷

2. **SYNTAX 评分统计**:
   - 计算 `coronaryLesion.syntaxScore` 的平均值、最小值、最大值
   - 只统计有效值（非空且合理的范围：0-100）

### 3. 数据字段映射

根据数据库表结构，需要从以下位置获取数据：

1. **问卷表 (questionnaires)**:
   - `id`: 问卷ID
   - `userId`: 用户ID（用于筛选当前用户的数据，如果需要的话）
   - `createdAt`: 创建时间（用于日期筛选）
   - `data`: JSON 字段，包含：
     - `basicInfo`: 基本信息（性别、年龄等）
     - `labTests`: 实验室检查指标
     - `coronaryLesion`: 冠状动脉病变信息

2. **风险报告表 (risk_reports)**:
   - `questionnaireId`: 关联问卷ID
   - `riskScore`: 风险分数（用于计算平均风险分数）

---

## 💻 实现建议

### 1. 数据库查询

建议使用以下查询策略：

```sql
-- 示例：查询总胆固醇统计
SELECT 
  AVG(JSON_EXTRACT(data, '$.labTests.totalCholesterol')) as average,
  COUNT(CASE WHEN JSON_EXTRACT(data, '$.labTests.totalCholesterol') < 5.2 THEN 1 END) as normal_count,
  COUNT(CASE WHEN JSON_EXTRACT(data, '$.labTests.totalCholesterol') >= 5.2 THEN 1 END) as abnormal_count
FROM questionnaires q
WHERE JSON_EXTRACT(data, '$.labTests.totalCholesterol') IS NOT NULL
  AND q.createdAt >= :startDate
  AND q.createdAt <= :endDate
  AND JSON_EXTRACT(data, '$.basicInfo.gender') = :gender;
```

**注意**: 
- 根据实际使用的数据库（MySQL/PostgreSQL等）调整 JSON 字段查询语法
- MySQL 5.7+ 支持 JSON_EXTRACT，PostgreSQL 使用 `->` 和 `->>` 操作符

### 2. Service 层实现

建议创建 `AnalysisService` 的方法：

```java
public DataAnalysisStatistics getDataStatistics(
    String userId,
    String startDate,
    String endDate,
    String gender,
    String ageRange
) {
    // 1. 构建查询条件
    // 2. 查询问卷数据
    // 3. 统计各项指标
    // 4. 计算占比和风险分布
    // 5. 构建返回对象
}
```

### 3. 性能优化

1. **索引优化**:
   - 在 `questionnaires.createdAt` 上创建索引
   - 考虑在 JSON 字段的常用路径上创建虚拟列索引（MySQL 5.7+）

2. **缓存策略**:
   - 对于全量统计（无筛选条件），可以缓存结果 5-10 分钟
   - 使用 Redis 缓存统计结果，key 格式：`analysis:statistics:{filters_hash}`

3. **分页考虑**:
   - 如果数据量很大，考虑分批查询和聚合

### 4. 错误处理

1. **参数验证**:
   - 验证日期格式
   - 验证日期范围（开始日期不能晚于结束日期）
   - 验证性别参数（只能是"男"或"女"）

2. **数据异常处理**:
   - 对于无效的指标值（如负数、超出合理范围），应排除在统计之外
   - 记录日志便于排查问题

---

## 📊 数据示例

### 完整响应示例

```json
{
  "code": 200,
  "message": "获取数据分析成功",
  "data": {
    "totalCount": 150,
    "validCount": 120,
    "averageRiskScore": 58.5,
    "labTests": {
      "totalCholesterol": {
        "average": 5.1,
        "distribution": {
          "normal": 65,
          "abnormal": 35
        },
        "riskDistribution": {
          "low": 45,
          "medium": 35,
          "high": 20
        }
      },
      "ldlc": {
        "average": 3.2,
        "distribution": {
          "normal": 60,
          "abnormal": 40
        },
        "riskDistribution": {
          "low": 40,
          "medium": 40,
          "high": 20
        }
      },
      "hdlc": {
        "average": 1.2,
        "distribution": {
          "normal": 70,
          "abnormal": 30
        },
        "riskDistribution": {
          "low": 50,
          "medium": 30,
          "high": 20
        }
      },
      "triglycerides": {
        "average": 1.8,
        "distribution": {
          "normal": 55,
          "abnormal": 45
        },
        "riskDistribution": {
          "low": 35,
          "medium": 40,
          "high": 25
        }
      },
      "fastingGlucose": {
        "average": 5.8,
        "distribution": {
          "normal": 75,
          "abnormal": 25
        },
        "riskDistribution": {
          "low": 55,
          "medium": 30,
          "high": 15
        }
      },
      "hba1c": {
        "average": 6.0,
        "distribution": {
          "normal": 70,
          "abnormal": 30
        },
        "riskDistribution": {
          "low": 50,
          "medium": 35,
          "high": 15
        }
      }
    },
    "coronaryLesion": {
      "total": 80,
      "diseasedBranches": {
        "0": 20,
        "1": 30,
        "2": 20,
        "3": 10
      },
      "syntaxScore": {
        "average": 12.5,
        "min": 5,
        "max": 35
      }
    }
  },
  "timestamp": 1703123456789
}
```

---

## ✅ 实现检查清单

- [ ] 实现 `GET /api/analysis/data/statistics` 接口
- [ ] 实现日期范围筛选逻辑
- [ ] 实现性别筛选逻辑
- [ ] 实现年龄范围筛选逻辑（可选）
- [ ] 实现总体统计（totalCount, validCount, averageRiskScore）
- [ ] 实现实验室检查指标统计（6个指标）
- [ ] 实现正常/异常占比计算
- [ ] 实现风险分布计算（低/中/高风险占比）
- [ ] 实现冠状动脉病变统计
- [ ] 添加参数验证和错误处理
- [ ] 添加日志记录
- [ ] 性能优化（索引、缓存）
- [ ] 编写单元测试
- [ ] 更新 API 文档

---

## 📌 注意事项

1. **数据一致性**: 确保统计的数据来自问卷二的提交（即有 `labTests` 字段的问卷）
2. **精度处理**: 平均值保留 2 位小数，百分比保留整数
3. **空值处理**: 对于某个指标没有数据的问卷，应排除在该指标的统计之外
4. **性别相关**: HDL-C 的正常值范围需要根据性别分别判断
5. **性能考虑**: 如果数据量很大，考虑异步计算或使用物化视图
6. **扩展性**: 未来可能会增加更多指标，建议设计可扩展的统计框架

---

## 🔗 相关文档

- [问卷提交接口文档](./FRONTEND_API_MODIFICATION_GUIDE.md) - 了解问卷数据结构
- [历史风险报告接口文档](./HISTORY_RISK_REPORT_API_DESIGN.md) - 了解相关接口

---

**文档版本**: v1.0  
**创建日期**: 2024-12-05  
**最后更新**: 2024-12-05

