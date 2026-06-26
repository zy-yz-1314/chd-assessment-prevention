# 问卷二空值处理 - 前端接口修改指南

## 概述

根据后端更新，问卷二的实验室检查指标如果为空（null）或未提供，将默认视为**低风险数值**进行评分。前端需要了解以下接口变更和注意事项。

---

## 一、相关接口列表

### 1. 问卷提交接口

**接口路径：** `POST /api/questionnaire/submit`

**请求头：**
- `X-User-Id`: 用户ID（必填）
- `Content-Type: application/json`

**请求体结构：**
```json
{
  "predictionType": "self",
  "basicInfo": {
    "age": 45,
    "gender": "男",
    ...
  },
  "labTests": {
    "totalCholesterol": 5.8,      // 可选，null时默认为低风险
    "ldlc": 3.2,                   // 可选，null时默认为低风险
    "hdlc": 1.2,                   // 可选，null时默认为低风险
    "triglycerides": 1.5,           // 可选，null时默认为低风险
    "apoa1": 1.1,                  // 可选，null时默认为低风险
    "apob": 0.85,                  // 可选，null时默认为低风险
    "apoa1ApobRatio": 1.29,        // 可选，null时默认为低风险
    "lpa": 25.0,                   // 可选，null时默认为低风险
    "systolicBloodPressure": 130,  // 可选，null时默认为低风险
    "diastolicBloodPressure": 80,  // 可选，null时默认为低风险
    "fastingGlucose": 5.5,         // 可选，null时默认为低风险
    "randomGlucose": 6.0,          // 可选，null时默认为低风险
    "postprandialGlucose": 7.5,    // 可选，null时默认为低风险
    "hba1c": 5.8,                  // 可选，null时默认为低风险
    "troponinT": 0.05,             // 可选，null时默认为低风险
    "troponinI": null,             // 可选，null时默认为低风险
    "ckMb": 4.0,                   // 可选，null时默认为低风险
    "ckMbPercentage": null,        // 可选，null时默认为低风险
    "hsCrp": 2.5,                  // 可选，null时默认为低风险
    "ast": 30.0,                   // 可选，null时默认为低风险
    "uricAcid": 350.0,             // 可选，null时默认为低风险
    "homocysteine": 10.0,          // 可选，null时默认为低风险
    "lvef": 60.0,                  // 可选，null时默认为低风险
    "bmi": 22.5,                   // 可选，null时默认为低风险
    "rbc": 4.5,                    // 可选，null时默认为低风险
    "wbc": 6.5,                    // 可选，null时默认为低风险
    "creatinine": 75.0,            // 可选，null时默认为低风险
    "egfr": 95.0,                  // 可选，null时默认为低风险
    "fibrinogen": 2.8,             // 可选，null时默认为低风险
    "stenosisPercentage": 20,      // 可选，null时默认为低风险
    "ecgResult": "正常",            // 可选
    "coronaryImagingResult": "轻度狭窄"  // 可选
  },
  "coronaryLesion": {
    "diseasedBranches": 1,
    "syntaxScore": 10.5,
    ...
  },
  ...
}
```

**重要说明：**
- `labTests` 对象本身可以为 `null`，此时所有实验室检查指标均视为低风险
- `labTests` 对象内的各个字段可以为 `null` 或省略，每个字段为 `null` 时单独视为低风险
- 前端可以**选择性提交**部分实验室检查指标，未提交的指标将自动视为低风险

**响应示例：**
```json
{
  "code": 200,
  "message": "问卷提交成功",
  "data": {
    "questionnaireId": "uuid-string",
    "riskScore": 45,
    "riskLevel": "中等风险",
    "recommendations": [...],
    "nextAssessmentDate": "2024-12-31"
  },
  "timestamp": 1234567890
}
```

---

### 2. 获取风险分析报告接口

**接口路径：** `GET /api/analysis/report/{questionnaireId}`

**请求头：**
- `X-User-Id`: 用户ID（必填）

**说明：**
- 该接口返回的风险报告会基于已提交的实验室检查指标进行计算
- 如果某些指标在提交时为空，报告中不会显示这些指标，但评分已按低风险处理

---

### 3. 获取个性化建议接口

**接口路径：** `GET /api/analysis/recommendations/{questionnaireId}`

**请求头：**
- `X-User-Id`: 用户ID（必填）

**说明：**
- 建议会根据实际提交的指标生成
- 未提交的指标不会出现在建议中

---

## 二、前端需要修改的内容

### 1. 问卷提交逻辑

**修改前：**
- 前端可能要求所有实验室检查指标必填
- 空值可能导致验证错误或评分异常

**修改后：**
- **允许部分指标为空**：前端可以只提交用户已完成的检查项目
- **空值处理**：前端可以安全地提交 `null` 值或省略字段
- **用户体验优化**：可以显示"未检查"状态，而不是强制要求填写

**示例代码（JavaScript/TypeScript）：**
```javascript
// 修改前：可能要求所有字段必填
const labTests = {
  totalCholesterol: formData.totalCholesterol,  // 必填
  ldlc: formData.ldlc,                        // 必填
  // ...
};

// 修改后：允许部分字段为空
const labTests = {
  // 只提交用户已填写的字段
  ...(formData.totalCholesterol && { totalCholesterol: formData.totalCholesterol }),
  ...(formData.ldlc && { ldlc: formData.ldlc }),
  // 或者明确设置为 null
  ...(formData.hdlc === undefined ? { hdlc: null } : { hdlc: formData.hdlc }),
  // ...
};

// 如果所有指标都未填写，可以提交 null
const requestBody = {
  basicInfo: { ... },
  labTests: hasAnyLabTest ? labTests : null,  // 允许整个 labTests 为 null
  // ...
};
```

---

### 2. 表单验证规则

**修改前：**
```javascript
// 可能要求所有实验室检查指标必填
const validationRules = {
  totalCholesterol: { required: true, message: '总胆固醇不能为空' },
  ldlc: { required: true, message: 'LDL-C不能为空' },
  // ...
};
```

**修改后：**
```javascript
// 所有实验室检查指标改为可选
const validationRules = {
  totalCholesterol: { required: false },  // 改为可选
  ldlc: { required: false },              // 改为可选
  // 或者完全移除这些验证规则
  // ...
};
```

---

### 3. UI/UX 调整建议

#### 3.1 表单显示

- **标记可选字段**：在实验室检查指标字段旁标注"可选"或"未检查时视为正常"
- **显示状态**：对于未填写的字段，可以显示"未检查"或"暂未提供"
- **进度提示**：可以显示"已填写 X/Y 项检查指标"

#### 3.2 提交按钮逻辑

```javascript
// 允许在部分指标为空时提交
const canSubmit = () => {
  // 基本信息必须填写
  if (!basicInfo.age || !basicInfo.gender) {
    return false;
  }
  
  // 实验室检查指标可以全部为空
  // 只要有基本信息就可以提交
  return true;
};
```

#### 3.3 结果展示

- **风险评分说明**：在结果页面可以提示"部分指标未提供，已按低风险处理"
- **建议生成**：建议中只包含已提交指标的相关内容

---

### 4. 数据提交格式

**推荐格式（只提交有值的字段）：**
```json
{
  "labTests": {
    "totalCholesterol": 5.8,
    "ldlc": 3.2,
    "hdlc": null,  // 明确设置为 null
    // 其他未填写的字段可以省略
  }
}
```

**或者（省略空字段）：**
```json
{
  "labTests": {
    "totalCholesterol": 5.8,
    "ldlc": 3.2
    // 未填写的字段直接省略
  }
}
```

**两种方式后端都会正确处理：**
- 字段为 `null`：视为低风险
- 字段省略：视为低风险

---

## 三、后端处理逻辑说明

### 1. 空值处理规则

对于每个实验室检查指标：

1. **字段为 `null`**：不参与评分，但会按低风险分数计入总分
2. **字段省略**：等同于 `null`，按低风险处理
3. **`labTests` 对象为 `null`**：所有指标均按低风险处理

### 2. 低风险分数示例

- **总胆固醇（TC）**：`null` → 1分（低风险）
- **LDL-C**：`null` → 3分（低风险，一般人群）
- **HDL-C**：`null` → 0分（不增加风险）
- **甘油三酯（TG）**：`null` → 0.5分（正常）
- **血压**：`null` → 0.5分（正常）
- **血糖相关**：`null` → 0.5分（正常）
- **其他指标**：`null` → 对应低风险分数

---

## 四、测试建议

### 1. 测试场景

1. **全部指标为空**：提交 `labTests: null`
2. **部分指标为空**：只提交部分指标，其他为 `null` 或省略
3. **全部指标填写**：正常提交所有指标
4. **混合情况**：部分指标有值，部分为 `null`，部分省略

### 2. 验证点

- ✅ 提交成功，返回风险评分
- ✅ 空值不影响评分计算
- ✅ 风险等级正确（基于实际提交的指标）
- ✅ 建议生成正确（只包含已提交指标）

---

## 五、注意事项

1. **数据完整性**：虽然允许空值，但建议前端提示用户尽可能填写完整的检查数据，以获得更准确的风险评估
2. **向后兼容**：此修改向后兼容，现有前端代码如果要求所有字段必填，仍然可以正常工作
3. **API 版本**：如果前端需要区分新旧行为，可以考虑在请求头中添加版本标识（当前不需要）

---

## 六、示例：完整请求体

```json
{
  "predictionType": "self",
  "basicInfo": {
    "age": 45,
    "gender": "男",
    "race": "汉族",
    "marital": "已婚",
    "education": "本科",
    "income": "5000-10000",
    "children": 1,
    "rent": false
  },
  "labTests": {
    "totalCholesterol": 5.8,
    "ldlc": 3.2,
    "hdlc": null,
    "triglycerides": 1.5,
    "systolicBloodPressure": 130,
    "diastolicBloodPressure": 80,
    "fastingGlucose": 5.5
    // 其他字段省略，将按低风险处理
  },
  "coronaryLesion": null
}
```

---

## 总结

**主要变更：**
1. ✅ 实验室检查指标字段全部改为**可选**
2. ✅ 空值（`null`）或省略字段将按**低风险**处理
3. ✅ 前端可以**灵活提交**部分检查数据
4. ✅ **向后兼容**，不影响现有功能

**前端需要修改：**
1. 移除实验室检查指标的必填验证
2. 允许部分字段为空或省略
3. 优化 UI 提示，说明未填写字段的处理方式
4. 测试各种空值场景

