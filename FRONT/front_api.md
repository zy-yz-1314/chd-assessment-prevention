# 前端接口修改说明

## 概述

根据风险评估系统的优化，前端需要更新以下接口以支持新增的关键指标字段。这些字段基于临床研究数据，对风险评估的准确性至关重要。

---

## 📋 需要修改的接口列表

### 1. ⚠️ **必须修改** - 问卷提交接口

**接口地址**: `POST /api/questionnaire/submit`

**修改原因**: 新增了两个关键指标字段，用于更准确的风险评估

---

## 🔧 详细修改说明

### 接口1: 提交问卷数据

**接口地址**: `POST /api/questionnaire/submit`

#### 请求参数修改

需要在现有的请求体中**新增**以下两个字段（均为可选字段）：

#### 1. 实验室检查指标 (labTests)

```typescript
// 新增字段 - 可选
labTests?: {
  ldlc?: number;              // LDL-C (低密度脂蛋白胆固醇) mmol/L
  hdlc?: number;              // HDL-C (高密度脂蛋白胆固醇) mmol/L
  ldlcHdlcRatio?: number;    // LDL-C/HDL-C 比值（可自动计算）
  totalCholesterol?: number; // 总胆固醇 mmol/L (可选)
  triglycerides?: number;    // 三酰甘油 mmol/L (可选)
  hba1c?: number;           // 糖化血红蛋白 % (可选)
  fastingGlucose?: number;   // 空腹血糖 mmol/L (可选)
}
```

**字段说明**:
- `ldlc`: **关键指标**，非MACCE组均值1.93，MACCE组均值3.25 (P<0.001)
- `hdlc`: 用于计算LDL-C/HDL-C比值
- `ldlcHdlcRatio`: **关键指标**，非MACCE组均值1.82，MACCE组均值3.31 (P<0.001)
  - 如果未提供但提供了ldlc和hdlc，后端会自动计算
- 其他字段为可选，用于更全面的评估

**数据范围建议**:
- LDL-C: 0.5 - 10.0 mmol/L
- HDL-C: 0.3 - 3.0 mmol/L
- LDL-C/HDL-C比值: 0.5 - 10.0
- HbA1c: 4.0 - 15.0 %
- 空腹血糖: 3.0 - 20.0 mmol/L

#### 2. 冠状动脉病变信息 (coronaryLesion)

```typescript
// 新增字段 - 可选
coronaryLesion?: {
  diseasedBranches?: number;  // 冠状动脉病变支数 (关键指标)
  syntaxScore?: number;       // SYNTAX 评分 (关键指标)
  targetLesions?: number;    // 靶病变数量 (可选)
  leftMainLesion?: boolean;  // 左主干病变 (可选)
  threeVesselDisease?: boolean; // 三支病变 (可选)
}
```

**字段说明**:
- `diseasedBranches`: **关键指标**，非MACCE组均值1.43，MACCE组均值2.15 (P<0.001)
  - 取值范围: 0, 1, 2, 3
- `syntaxScore`: **关键指标**，非MACCE组均值11.09，MACCE组均值13.85 (P<0.001)
  - 取值范围: 0 - 100
- `threeVesselDisease`: 如果为true，会额外增加风险评分

#### 完整的请求示例

```json
{
  "basicInfo": {
    "age": 45,
    "gender": "男"
  },
  "lifestyle": {
    "smoking": "从不"
  },
  "diet": {
    "type": "中等"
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
  // ========== 新增字段 ==========
  "labTests": {
    "ldlc": 3.25,
    "hdlc": 1.01,
    "ldlcHdlcRatio": 3.22,
    "hba1c": 6.31
  },
  "coronaryLesion": {
    "diseasedBranches": 2,
    "syntaxScore": 13.5,
    "threeVesselDisease": false
  },
  // ============================
  "predictionType": "self"
}
```

---

## 💻 TypeScript 类型定义

### 更新接口类型定义

如果使用 TypeScript，需要更新类型定义：

```typescript
// 在 src/api/types.ts 或类似文件中
export interface QuestionnaireRequest {
  basicInfo: BasicInfo;
  maleSpecific?: MaleSpecific;
  femaleSpecific?: FemaleSpecific;
  hypertension?: Hypertension;
  otherConditions?: OtherConditions;
  lifestyle?: Lifestyle;
  diet?: Diet;
  exercise?: Exercise;
  sleep?: Sleep;
  occupation?: Occupation;
  smoking?: Smoking;
  drinking?: Drinking;
  stress?: Stress;
  weight?: Weight;
  
  // ========== 新增字段 ==========
  labTests?: LabTests;
  coronaryLesion?: CoronaryLesion;
  // ============================
  
  predictionType: 'self' | 'other';
  targetInfo?: TargetInfo;
}

// 新增类型定义
export interface LabTests {
  ldlc?: number;              // LDL-C (mmol/L)
  hdlc?: number;              // HDL-C (mmol/L)
  ldlcHdlcRatio?: number;     // LDL-C/HDL-C 比值
  totalCholesterol?: number;  // 总胆固醇 (mmol/L)
  triglycerides?: number;     // 三酰甘油 (mmol/L)
  hba1c?: number;            // 糖化血红蛋白 (%)
  fastingGlucose?: number;   // 空腹血糖 (mmol/L)
}

export interface CoronaryLesion {
  diseasedBranches?: number;  // 冠状动脉病变支数 (0-3)
  syntaxScore?: number;       // SYNTAX 评分 (0-100)
  targetLesions?: number;     // 靶病变数量
  leftMainLesion?: boolean;   // 左主干病变
  threeVesselDisease?: boolean; // 三支病变
}
```

---

## 📝 前端实现建议

### 1. 表单字段添加

在问卷页面 (`src/pages/form/index.vue` 或类似文件) 中添加新的表单字段：

#### 实验室检查指标部分

```vue
<template>
  <!-- 实验室检查指标部分 -->
  <view class="section">
    <view class="section-title">实验室检查指标（可选，但建议填写以提高评估准确性）</view>
    
    <!-- LDL-C -->
    <view class="form-item">
      <text class="label">LDL-C (低密度脂蛋白胆固醇) mmol/L *</text>
      <input 
        type="digit" 
        v-model="formData.labTests.ldlc"
        placeholder="请输入LDL-C值，如：3.25"
        :maxlength="5"
      />
      <text class="hint">参考值：正常 <2.6，高风险 ≥3.0</text>
    </view>
    
    <!-- HDL-C -->
    <view class="form-item">
      <text class="label">HDL-C (高密度脂蛋白胆固醇) mmol/L</text>
      <input 
        type="digit" 
        v-model="formData.labTests.hdlc"
        placeholder="请输入HDL-C值，如：1.01"
        :maxlength="5"
      />
    </view>
    
    <!-- LDL-C/HDL-C 比值（自动计算或手动输入） -->
    <view class="form-item">
      <text class="label">LDL-C/HDL-C 比值</text>
      <input 
        type="digit" 
        v-model="formData.labTests.ldlcHdlcRatio"
        placeholder="自动计算或手动输入"
        :maxlength="5"
        :disabled="autoCalculateRatio"
      />
      <text class="hint">参考值：正常 <2.0，高风险 ≥3.0</text>
    </view>
    
    <!-- 糖化血红蛋白（可选） -->
    <view class="form-item">
      <text class="label">糖化血红蛋白 (%)</text>
      <input 
        type="digit" 
        v-model="formData.labTests.hba1c"
        placeholder="请输入HbA1c值，如：6.31"
        :maxlength="5"
      />
    </view>
  </view>
  
  <!-- 冠状动脉病变信息部分 -->
  <view class="section">
    <view class="section-title">冠状动脉病变信息（如有检查报告，建议填写）</view>
    
    <!-- 病变支数 -->
    <view class="form-item">
      <text class="label">冠状动脉病变支数 *</text>
      <picker 
        :range="[0, 1, 2, 3]" 
        :range-key="['无', '1支', '2支', '3支']"
        v-model="formData.coronaryLesion.diseasedBranches"
      >
        <view>{{ getBranchesText(formData.coronaryLesion.diseasedBranches) }}</view>
      </picker>
    </view>
    
    <!-- SYNTAX评分 -->
    <view class="form-item">
      <text class="label">SYNTAX 评分 *</text>
      <input 
        type="digit" 
        v-model="formData.coronaryLesion.syntaxScore"
        placeholder="请输入SYNTAX评分，如：13.5"
        :maxlength="5"
      />
      <text class="hint">参考值：正常 <11，高风险 ≥15</text>
    </view>
    
    <!-- 三支病变 -->
    <view class="form-item">
      <checkbox-group>
        <label>
          <checkbox 
            v-model="formData.coronaryLesion.threeVesselDisease"
            value="true"
          />
          <text>三支病变</text>
        </label>
      </checkbox-group>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, watch } from 'vue'

const formData = ref({
  // ... 其他字段
  labTests: {
    ldlc: null,
    hdlc: null,
    ldlcHdlcRatio: null,
    hba1c: null
  },
  coronaryLesion: {
    diseasedBranches: null,
    syntaxScore: null,
    threeVesselDisease: false
  }
})

// 自动计算LDL-C/HDL-C比值
const autoCalculateRatio = computed(() => {
  return formData.value.labTests.ldlc && formData.value.labTests.hdlc && formData.value.labTests.hdlc > 0
})

watch([() => formData.value.labTests.ldlc, () => formData.value.labTests.hdlc], 
  ([ldlc, hdlc]) => {
    if (ldlc && hdlc && hdlc > 0 && !formData.value.labTests.ldlcHdlcRatio) {
      formData.value.labTests.ldlcHdlcRatio = parseFloat((ldlc / hdlc).toFixed(2))
    }
  }
)

function getBranchesText(branches) {
  const texts = ['无', '1支', '2支', '3支']
  return texts[branches] || '请选择'
}
</script>
```

### 2. 数据验证

添加前端验证逻辑：

```typescript
// 验证函数
function validateLabTests(labTests?: LabTests): string | null {
  if (!labTests) return null // 可选字段
  
  if (labTests.ldlc !== undefined) {
    if (labTests.ldlc < 0.5 || labTests.ldlc > 10.0) {
      return 'LDL-C值应在0.5-10.0 mmol/L范围内'
    }
  }
  
  if (labTests.hdlc !== undefined) {
    if (labTests.hdlc < 0.3 || labTests.hdlc > 3.0) {
      return 'HDL-C值应在0.3-3.0 mmol/L范围内'
    }
  }
  
  if (labTests.ldlcHdlcRatio !== undefined) {
    if (labTests.ldlcHdlcRatio < 0.5 || labTests.ldlcHdlcRatio > 10.0) {
      return 'LDL-C/HDL-C比值应在0.5-10.0范围内'
    }
  }
  
  if (labTests.hba1c !== undefined) {
    if (labTests.hba1c < 4.0 || labTests.hba1c > 15.0) {
      return '糖化血红蛋白应在4.0-15.0%范围内'
    }
  }
  
  if (labTests.fastingGlucose !== undefined) {
    if (labTests.fastingGlucose < 3.0 || labTests.fastingGlucose > 20.0) {
      return '空腹血糖应在3.0-20.0 mmol/L范围内'
    }
  }
  
  return null
}

function validateCoronaryLesion(lesion?: CoronaryLesion): string | null {
  if (!lesion) return null // 可选字段
  
  if (lesion.diseasedBranches !== undefined) {
    if (![0, 1, 2, 3].includes(lesion.diseasedBranches)) {
      return '病变支数应为0-3之间的整数'
    }
  }
  
  if (lesion.syntaxScore !== undefined) {
    if (lesion.syntaxScore < 0 || lesion.syntaxScore > 100) {
      return 'SYNTAX评分应在0-100范围内'
    }
  }
  
  if (lesion.targetLesions !== undefined) {
    if (lesion.targetLesions < 0) {
      return '靶病变数量不能为负数'
    }
  }
  
  return null
}
```

### 3. API调用更新

更新API调用代码：

```typescript
// src/api/questionnaire.ts
export async function submitQuestionnaire(data: QuestionnaireRequest) {
  // 验证新字段
  const labTestsError = validateLabTests(data.labTests)
  if (labTestsError) {
    throw new Error(labTestsError)
  }
  
  const coronaryError = validateCoronaryLesion(data.coronaryLesion)
  if (coronaryError) {
    throw new Error(coronaryError)
  }
  
  // 如果提供了ldlc和hdlc但未提供比值，自动计算
  if (data.labTests && data.labTests.ldlc && data.labTests.hdlc && 
      data.labTests.hdlc > 0 && !data.labTests.ldlcHdlcRatio) {
    