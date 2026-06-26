# 测试数据使用指南

本文档提供了三组不同风险等级的测试数据，用于测试问卷提交和风险评估功能。

## 📋 测试数据文件

1. **test_data_low_risk.json** - 低风险用户数据
2. **test_data_medium_risk.json** - 中等风险用户数据
3. **test_data_high_risk.json** - 高风险用户数据

## 🔵 低风险用户数据说明

### 基本信息
- **年龄**: 35岁（年轻）
- **性别**: 女（女性风险相对较低）
- **教育**: 本科
- **收入**: 10k-20k/月

### 生活方式
- ✅ **不吸烟**
- ✅ **不饮酒**
- ✅ **经常锻炼**（每天1小时）
- ✅ **睡眠质量良好**
- ✅ **低盐低脂肪饮食**
- ✅ **工作压力不大**
- ✅ **体重正常**

### 实验室指标（全部正常）
- **总胆固醇**: 4.2 mmol/L（<5.2，正常）
- **LDL-C**: 2.3 mmol/L（<3.4，正常）
- **HDL-C**: 1.4 mmol/L（女性≥1.3，正常）
- **甘油三酯**: 1.2 mmol/L（<1.7，正常）
- **血压**: 118/75 mmHg（<140/90，正常）
- **空腹血糖**: 5.2 mmol/L（<6.1，正常）
- **餐后血糖**: 6.5 mmol/L（<7.8，正常）
- **HbA1c**: 5.4%（<6.0%，正常）
- **肌钙蛋白**: 0.01 ng/mL（<0.1，正常）
- **CK-MB**: 3.2 U/L（<5，正常）
- **hs-CRP**: 0.8 mg/L（<1，理想值）
- **血管狭窄**: 0%（正常）

### 预期风险分数
- **预计风险分数**: 15-25分
- **风险等级**: 低风险
- **说明**: 所有指标都在正常范围内，生活方式健康

---

## 🟡 中等风险用户数据说明

### 基本信息
- **年龄**: 48岁（中年）
- **性别**: 男
- **教育**: 大专
- **收入**: 5k-10k/月

### 生活方式
- ⚠️ **过去吸烟，已戒**
- ⚠️ **偶尔饮酒**
- ⚠️ **偶尔锻炼**（每周1次）
- ⚠️ **睡眠质量一般**
- ⚠️ **中等饮食**
- ⚠️ **工作压力较大**
- ⚠️ **体重超重**

### 健康状况
- ⚠️ **有高血压**（服药中）
- ⚠️ **有高脂血症**
- ⚠️ **糖尿病前期**

### 实验室指标（部分异常）
- **总胆固醇**: 5.8 mmol/L（略高）
- **LDL-C**: 3.6 mmol/L（>3.4，偏高）
- **HDL-C**: 0.9 mmol/L（男性<1.0，偏低）
- **甘油三酯**: 1.9 mmol/L（>1.7，偏高）
- **血压**: 142/88 mmHg（收缩压偏高）
- **空腹血糖**: 6.3 mmol/L（>6.1，糖尿病前期）
- **餐后血糖**: 8.2 mmol/L（>7.8，偏高）
- **HbA1c**: 6.2%（糖尿病前期）
- **肌钙蛋白**: 0.05 ng/mL（正常）
- **CK-MB**: 4.8 U/L（正常）
- **hs-CRP**: 2.8 mg/L（<3，正常但偏高）
- **血管狭窄**: 35%（轻度）

### 预期风险分数
- **预计风险分数**: 45-60分
- **风险等级**: 中等风险
- **说明**: 部分指标异常，需要改善生活方式

---

## 🔴 高风险用户数据说明

### 基本信息
- **年龄**: 62岁（老年）
- **性别**: 男
- **教育**: 高中及以下
- **收入**: <5k/月

### 生活方式
- ❌ **每天吸烟**（10年以上，20支以上/天）
- ❌ **每日饮酒**
- ❌ **不锻炼**
- ❌ **睡眠质量较差**
- ❌ **高盐高脂肪饮食**
- ❌ **工作压力非常大**
- ❌ **体重肥胖**

### 健康状况
- ❌ **有高血压**（服药中）
- ❌ **有高脂血症**
- ❌ **有糖尿病**

### 实验室指标（多项异常）
- **总胆固醇**: 6.8 mmol/L（>5.2，高风险）
- **LDL-C**: 4.5 mmol/L（>3.4，高风险）
- **HDL-C**: 0.8 mmol/L（<1.0，偏低）
- **甘油三酯**: 3.2 mmol/L（>1.7，高风险）
- **血压**: 158/102 mmHg（>140/90，高血压）
- **空腹血糖**: 7.8 mmol/L（>7.0，糖尿病）
- **餐后血糖**: 12.5 mmol/L（>11.1，糖尿病）
- **HbA1c**: 7.5%（>7.0，糖尿病控制不佳）
- **肌钙蛋白**: 0.08 ng/mL（正常但接近上限）
- **CK-MB**: 6.8 U/L（>5，偏高）
- **hs-CRP**: 8.5 mg/L（>3，高风险）
- **血管狭窄**: 65%（中度狭窄）
- **心电图**: ST段压低（异常）

### 预期风险分数
- **预计风险分数**: 75-90分
- **风险等级**: 高风险
- **说明**: 多项指标严重异常，需要立即医疗干预

---

## 🚀 使用方法

### 1. 使用 Postman 或 curl 测试

```bash
# 低风险用户测试
curl -X POST http://localhost:8080/api/questionnaire/submit \
  -H "Content-Type: application/json" \
  -H "X-User-Id: test-user-id" \
  -d @test_data_low_risk.json

# 中等风险用户测试
curl -X POST http://localhost:8080/api/questionnaire/submit \
  -H "Content-Type: application/json" \
  -H "X-User-Id: test-user-id" \
  -d @test_data_medium_risk.json

# 高风险用户测试
curl -X POST http://localhost:8080/api/questionnaire/submit \
  -H "Content-Type: application/json" \
  -H "X-User-Id: test-user-id" \
  -d @test_data_high_risk.json
```

### 2. 使用 JavaScript/Fetch

```javascript
// 读取测试数据
const testData = require('./test_data_low_risk.json');

// 提交问卷
fetch('http://localhost:8080/api/questionnaire/submit', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'X-User-Id': 'test-user-id'
  },
  body: JSON.stringify(testData)
})
.then(response => response.json())
.then(data => {
  console.log('问卷提交成功:', data);
  console.log('风险分数:', data.data.riskScore);
  console.log('风险等级:', data.data.riskLevel);
})
.catch(error => {
  console.error('提交失败:', error);
});
```

### 3. 查看风险报告

提交问卷后，使用返回的 `questionnaireId` 查看风险报告：

```bash
# 获取风险报告
curl -X GET http://localhost:8080/api/analysis/report/{questionnaireId} \
  -H "X-User-Id: test-user-id"

# 获取个性化建议
curl -X GET http://localhost:8080/api/analysis/recommendations/{questionnaireId} \
  -H "X-User-Id: test-user-id"
```

---

## 📊 预期结果对比

| 指标 | 低风险 | 中等风险 | 高风险 |
|------|--------|----------|--------|
| 风险分数 | 15-25 | 45-60 | 75-90 |
| 风险等级 | 低风险 | 中等风险 | 高风险 |
| 主要风险因子 | 无 | LDL-C偏高、血压偏高 | 多项指标异常 |
| 建议数量 | 较少 | 中等 | 较多 |
| 紧急程度 | 低 | 中 | 高 |

---

## ⚠️ 注意事项

1. **用户ID**: 测试时需要提供有效的 `X-User-Id` 请求头
2. **数据格式**: 确保 JSON 格式正确，所有必需字段都已填写
3. **单位**: 所有数值单位已在数据中标注，请勿修改
4. **数据库**: 确保数据库表已创建，特别是 `questionnaires` 和 `risk_reports` 表
5. **风险报告**: 提交问卷后会自动生成风险报告并保存到数据库

---

## 🔍 验证检查点

提交测试数据后，请检查：

1. ✅ 问卷是否成功保存到 `questionnaires` 表
2. ✅ 风险分数是否在预期范围内
3. ✅ 风险等级是否正确
4. ✅ 风险报告是否生成并保存到 `risk_reports` 表
5. ✅ 风险因子分析是否包含异常指标
6. ✅ 个性化建议是否针对异常指标生成

---

## 📝 自定义测试数据

如果需要创建自定义测试数据，可以参考以下关键指标的正常范围：

- **总胆固醇**: <5.2 mmol/L
- **LDL-C**: <3.4 mmol/L（一般人群）
- **HDL-C**: 男性≥1.0，女性≥1.3 mmol/L
- **甘油三酯**: <1.7 mmol/L
- **血压**: <140/90 mmHg
- **空腹血糖**: <6.1 mmol/L
- **餐后血糖**: <7.8 mmol/L
- **HbA1c**: <6.0%
- **肌钙蛋白**: <0.1 ng/mL
- **CK-MB**: <5 U/L
- **hs-CRP**: <3 mg/L（理想<1 mg/L）

调整这些指标的值可以创建不同风险等级的测试数据。

