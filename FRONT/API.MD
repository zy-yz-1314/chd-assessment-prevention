# 前端接口修改指南 - 问卷提交与风险评估报告

## 📋 目录
1. [问卷提交接口](#1-问卷提交接口)
2. [风险评估报告获取接口](#2-风险评估报告获取接口)
3. [重要注意事项](#3-重要注意事项)
4. [TypeScript 类型定义](#4-typescript-类型定义)
5. [示例代码](#5-示例代码)

---

## 1. 问卷提交接口

### 1.1 接口信息

**接口地址:** `POST /api/questionnaire/submit`  
**基础URL:** `http://localhost:8080/api`  
**Content-Type:** `application/json`

### 1.2 请求头配置

```typescript
{
  "Content-Type": "application/json",
  "X-User-Id": "{userId}"  // 必需：当前登录用户的ID
}
```

**⚠️ 重要：** 所有需要认证的接口都必须在请求头中添加 `X-User-Id`，用于标识当前用户。

### 1.3 请求参数结构

#### 完整请求体结构

```typescript
interface QuestionnaireRequest {
  // ========== 必需字段 ==========
  basicInfo: {
    age: number;              // 必需：年龄
    gender: string;           // 必需：性别 "男" | "女"
    race?: string;            // 可选：种族
    marital?: string;          // 可选：婚姻状况
    education?: string;        // 可选：教育程度
    income?: string;          // 可选：收入
    children?: number;        // 可选：子女数量
    rent?: boolean;           // 可选：是否租房
  };
  
  predictionType: string;      // 必需：预测类型 "self" | "other"
  
  // ========== 性别特定信息（根据性别选择） ==========
  maleSpecific?: {           // 当 gender === "男" 时可选
    prostateHealth?: string;
    testosterone?: string;
    workStress?: string;
  };
  
  femaleSpecific?: {          // 当 gender === "女" 时可选
    menstrualCycle?: string;
    pregnancyHistory?: string;
    breastfeeding?: string;
    hormoneLevel?: string;
  };
  
  // ========== 疾病信息（可选） ==========
  hypertension?: {
    told?: boolean;           // 是否被告知有高血压
    gestational?: boolean;    // 妊娠期高血压
    prehypertension?: boolean; // 高血压前期
    medication?: boolean;     // 是否服药
  };
  
  otherConditions?: {
    hyperlipidemia?: boolean; // 高血脂
    diabetes?: boolean;        // 糖尿病
    prediabetes?: boolean;    // 糖尿病前期
  };
  
  lifestyle?: {
    smoking?: string;         // 吸烟情况
    drink30days?: boolean;    // 30天内是否饮酒
    heavyDrinking?: boolean;  // 是否重度饮酒
    bingeDrinking?: boolean;  // 是否暴饮
  };
  
  // ========== 新增必需字段 ==========
  diet: {                     // 必需
    type: string;             // 饮食类型："高盐高脂肪" | "中等" | "低盐低脂肪"
    foods?: string[];         // 可选：食物列表
  };
  
  exercise: {                 // 必需
    level: string;            // 锻炼水平："不锻炼" | "偶尔锻炼" | "经常锻炼"
    frequency: string;       // 锻炼频率：如 "每天坚持运动一小时左右"
  };
  
  sleep: {                   // 必需
    quality: string;         // 睡眠质量："较差" | "一般" | "良好"
  };
  
  occupation: {              // 必需
    type: string;            // 职业类型："脑力劳动" | "体力劳动" | "混合"
    workHours: string;       // 工作时间："40小时以下" | "41-50小时" | "51-60小时" | "60小时以上"
  };
  
  smoking: {                 // 必需
    habit: string;           // 吸烟习惯："从来不吸烟" | "偶尔吸烟" | "每天吸烟"
    years?: string;          // 可选：吸烟年限
    dailyAmount?: string;    // 可选：每日吸烟量
  };
  
  drinking: {                // 必需
    frequency: string;       // 饮酒频率："从不饮酒" | "每月小于5次" | "每周1-2次" | "每周3次以上"
  };
  
  stress: {                  // 必需
    workStress: string;      // 工作压力："不大" | "较大" | "很大" | "非常大"
    anxietyLevel: string;     // 焦虑水平："从不或偶尔" | "有时" | "经常" | "总是"
  };
  
  weight: {                  // 必需
    status: string;         // 体重状态："偏瘦" | "正常" | "超重" | "肥胖"
  };
  
  // ========== 实验室检查指标（可选，但强烈建议填写） ==========
  labTests?: {
    // 血脂相关指标
    totalCholesterol?: number;      // 总胆固醇 mmol/L，正常<5.2
    ldlc?: number;                  // 低密度脂蛋白 mmol/L，正常<3.4，高危<2.6，极高危<1.8
    hdlc?: number;                  // 高密度脂蛋白 mmol/L，男性≥1.0，女性≥1.3
    ldlcHdlcRatio?: number;         // LDL-C/HDL-C 比值（可自动计算）
    triglycerides?: number;         // 甘油三酯 mmol/L，正常<1.7
    
    // 血压与血糖
    systolicBloodPressure?: number;  // 收缩压 mmHg，正常<140，合并糖尿病<130
    diastolicBloodPressure?: number; // 舒张压 mmHg，正常<90，合并糖尿病<80
    fastingGlucose?: number;        // 空腹血糖 mmol/L，正常<6.1
    postprandialGlucose?: number;    // 餐后2小时血糖 mmol/L，正常<7.8
    hba1c?: number;                  // 糖化血红蛋白 %，正常<6.5
    
    // 心肌损伤标志物
    troponinT?: number;             // 肌钙蛋白T ng/mL，正常<0.1
    troponinI?: number;             // 肌钙蛋白I ng/mL
    ckMb?: number;                  // CK-MB U/L，正常<5
    ckMbPercentage?: number;        // CK-MB百分比 %，正常<5
    
    // 其他指标
    hsCrp?: number;                 // 超敏C反应蛋白 mg/L，正常<3，理想<1
    ecgResult?: string;             // 心电图结果描述
    coronaryImagingResult?: string;  // 冠脉影像结果描述
    stenosisPercentage?: number;     // 血管狭窄程度 0-100%
  };
  
  // ========== 冠状动脉病变信息（可选，但强烈建议填写） ==========
  coronaryLesion?: {
    diseasedBranches?: number;      // 病变支数：0-3
    syntaxScore?: number;           // SYNTAX 评分：0-100
    targetLesions?: number;         // 靶病变数量（可选）
    leftMainLesion?: boolean;       // 左主干病变（可选）
    threeVesselDisease?: boolean;   // 三支病变（可选）
  };
  
  // ========== 他人预测时使用 ==========
  targetInfo?: {
    name?: string;                  // 被预测人姓名
    relation?: string;              // 关系
    note?: string;                  // 备注
  };
}
```

### 1.4 响应数据结构

```typescript
interface QuestionnaireResponse {
  code: number;                    // 状态码：200成功
  message: string;                 // 响应消息："问卷提交成功"
  data: {
    questionnaireId: string;       // 问卷ID（重要：用于后续获取报告）
    riskScore: number;              // 风险分数：0-100
    riskLevel: string;              // 风险等级："低风险" | "中等风险" | "高风险"
    recommendations: Array<{        // 建议列表
      category: string;             // 建议分类
      title: string;                // 建议标题
      description: string;          // 建议描述
      priority: string;             // 优先级："高" | "中" | "低"
    }>;
    nextAssessmentDate: string;     // 下次评估日期 YYYY-MM-DD
  };
  timestamp: number;                // 时间戳
}
```

### 1.5 错误响应

```typescript
// 参数验证失败
{
  code: 400,
  message: "年龄不能为空" | "性别不能为空" | "饮食类型不能为空" | ...,
  data: null
}

// 用户ID缺失
{
  code: 400,
  message: "用户ID不能为空",
  data: null
}

// 服务器错误
{
  code: 500,
  message: "问卷提交失败: {具体错误信息}",
  data: null
}
```

---

## 2. 风险评估报告获取接口

### 2.1 获取单个报告详情

**接口地址:** `GET /api/analysis/report/{questionnaireId}`  
**是否需要认证:** 是（需要 X-User-Id 请求头）

#### 请求示例

```typescript
GET /api/analysis/report/{questionnaireId}
Headers: {
  "X-User-Id": "{userId}"
}
```

#### 响应数据结构

```typescript
interface RiskReportResponse {
  code: number;
  message: string;
  data: {
    questionnaireId: string;
    
    // 整体风险
    overallRisk: {
      score: number;                // 风险分数 0-100
      level: string;                // 风险等级："低风险" | "中等风险" | "高风险"
      description: string;          // 风险描述
    };
    
    // 风险因子列表
    riskFactors: Array<{
      name: string;                 // 因子名称，如 "年龄"、"低密度脂蛋白胆固醇（LDL-C）"
      value: string;                // 因子值，如 "45岁"、"3.5 mmol/L"
      riskLevel: string;            // 风险等级："低" | "中" | "高" | "极高"
      contribution: number;        // 贡献度（分数）
      standard?: string;           // 正常值标准（可选）
    }>;
    
    // 建议列表
    recommendations: Array<{
      category: string;            // 建议分类："医疗建议" | "生活方式" | "运动" | "血脂管理" | "血压管理" | "血糖管理" | "紧急医疗" | "炎症管理"
      title: string;               // 建议标题
      description: string;          // 建议描述
      priority: string;            // 优先级："高" | "中" | "低" | "极高"
      actionable?: boolean;        // 是否可执行（可选）
      target?: string;             // 目标值（可选）
      urgent?: boolean;           // 是否紧急（可选）
    }>;
    
    // 对比分析
    comparison: {
      ageGroup?: string;           // 年龄组对比
      genderGroup?: string;        // 性别组对比
      lifestyleGroup?: string;     // 生活方式组对比
    };
    
    // 趋势分析
    trends: {
      previousScore?: number;      // 上次分数（首次评估为null）
      change?: number;             // 分数变化
      trend?: string;               // 趋势："首次评估" | "改善" | "稳定" | "恶化"
    };
  };
  timestamp: number;
}
```

### 2.2 获取历史报告列表

**接口地址:** `GET /api/analysis/reports/history`  
**是否需要认证:** 是（需要 X-User-Id 请求头）

#### 请求参数（Query）

```typescript
{
  page?: number;      // 页码，默认1
  limit?: number;     // 每页数量，默认10，最大50
  sort?: string;      // 排序方式，默认"desc"（降序），可选"asc"（升序）
}
```

#### 响应数据结构

```typescript
interface HistoryReportsResponse {
  code: number;
  message: string;
  data: {
    list: Array<{
      questionnaireId: string;
      riskScore: number;           // 风险分数
      riskLevel: string;            // 风险等级
      createdAt: string;            // 创建时间 "YYYY-MM-DD HH:mm:ss"
      
      // 整体风险信息
      overallRisk: {
        score: number;
        level: string;
        description: string;
      };
      
      // 主要风险因子（前3个，按贡献度排序）
      mainRiskFactors: Array<{
        name: string;
        value: string;
        riskLevel: string;
        contribution: number;
        standard?: string;
      }>;
      
      hasFullReport: boolean;       // 是否有完整报告
    }>;
    
    total: number;                  // 总记录数
    page: number;                   // 当前页码
    limit: number;                  // 每页数量
    totalPages: number;            // 总页数
  };
  timestamp: number;
}
```

### 2.3 获取报告统计信息

**接口地址:** `GET /api/analysis/reports/statistics`  
**是否需要认证:** 是（需要 X-User-Id 请求头）

#### 响应数据结构

```typescript
interface ReportStatisticsResponse {
  code: number;
  message: string;
  data: {
    totalReports: number;          // 报告总数
    
    // 最近一次报告
    latestReport: {
      questionnaireId: string;
      riskScore: number;
      riskLevel: string;
      createdAt: string;
    } | null;
    
    // 上一次报告（用于趋势对比）
    previousReport: {
      questionnaireId: string;
      riskScore: number;
      riskLevel: string;
      createdAt: string;
    } | null;
    
    // 趋势分析
    trend: {
      scoreChange: number;         // 分数变化（正数表示上升，负数表示下降）
      levelChange: string;         // 等级变化："improved" | "worsened" | "stable" | "no_change"
      description: string;         // 趋势描述
    } | null;
    
    averageRiskScore: number | null;  // 平均风险分数
    
    // 风险分布
    riskDistribution: {
      [key: string]: number;       // key为风险等级，value为数量
      // 例如：{ "低风险": 5, "中等风险": 3, "高风险": 2 }
    };
    
    lastAssessmentDate: string | null;    // 最近评估日期 YYYY-MM-DD
    nextAssessmentDate: string | null;    // 下次评估日期 YYYY-MM-DD
  };
  timestamp: number;
}
```

---

## 3. 重要注意事项

### 3.1 请求头配置

**所有接口都需要在请求头中添加 `X-User-Id`：**

```typescript
const headers = {
  'Content-Type': 'application/json',
  'X-User-Id': currentUserId  // 从登录响应中获取的 userId
};
```

### 3.2 问卷提交注意事项

1. **必需字段验证：**
   - `basicInfo.age` 和 `basicInfo.gender` 必须提供
   - `diet.type`、`exercise.level`、`exercise.frequency`、`sleep.quality`、`occupation.type`、`occupation.workHours`、`smoking.habit`、`drinking.frequency`、`stress.workStress`、`stress.anxietyLevel`、`weight.status` 都是必需字段
   - `predictionType` 必须为 "self" 或 "other"

2. **实验室检查指标：**
   - 虽然 `labTests` 是可选字段，但强烈建议填写，特别是：
     - `ldlc`（低密度脂蛋白）- 关键指标
     - `ldlcHdlcRatio`（LDL-C/HDL-C比值）- 关键指标
     - `systolicBloodPressure` 和 `diastolicBloodPressure`（血压）
     - `fastingGlucose`（空腹血糖）

3. **冠状动脉病变信息：**
   - 虽然 `coronaryLesion` 是可选字段，但强烈建议填写：
     - `diseasedBranches`（病变支数）- 关键指标
     - `syntaxScore`（SYNTAX评分）- 关键指标

4. **保存问卷ID：**
   - 提交成功后，务必保存返回的 `questionnaireId`，用于后续获取详细报告

### 3.3 报告获取注意事项

1. **获取报告时机：**
   - 问卷提交成功后，可以立即调用获取报告接口
   - 如果报告尚未生成，系统会自动计算并返回

2. **权限验证：**
   - 系统会验证 `X-User-Id` 是否与问卷所属用户匹配
   - 如果用户ID不匹配，会返回 "无权访问该问卷的报告"

3. **数据完整性：**
   - `hasFullReport` 字段表示是否有完整报告数据
   - 如果为 `false`，说明报告可能正在生成中，可以稍后重试

### 3.4 错误处理

```typescript
// 统一错误处理示例
try {
  const response = await fetch('/api/questionnaire/submit', {
    method: 'POST',
    headers: {
      'Co