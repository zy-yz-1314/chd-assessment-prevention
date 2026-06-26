// API服务模块
import request from '@/utils/request'

// 用户认证相关接口（公开接口，不需要 X-User-Id）
export const authApi = {
  // 用户注册
  register(data: {
    username: string          // 用户名，3-16位
    email: string             // 邮箱，格式验证
    password: string          // 密码，至少6位
    confirmPassword?: string  // 确认密码（可选）
  }) {
    return request.post('/auth/register', data, { requireAuth: false })
  },

  // 用户登录
  login(data: {
    account: string
    password: string
  }) {
    return request.post('/auth/login', data, { requireAuth: false })
  },

  // 刷新Token
  refresh(data: {
    refreshToken: string
  }) {
    return request.post('/auth/refresh', data, { requireAuth: false })
  },

  // 忘记密码
  forgotPassword(data: {
    email: string
  }) {
    return request.post('/auth/forgot-password', data, { requireAuth: false })
  },

  // 重置密码
  resetPassword(data: {
    token: string
    newPassword: string
  }) {
    return request.post('/auth/reset-password', data, { requireAuth: false })
  }
}

// 用户资料管理相关接口
export const userApi = {
  // 获取用户资料
  getProfile() {
    return request.get('/user/profile')
  },

  // 更新用户资料
  updateProfile(data: {
    nickname?: string
    phone?: string
    email?: string
    gender?: string
    birth?: string
    region?: string
    address?: string
    preferences?: {
      msgNotification?: boolean
      emailSubscription?: boolean
      darkMode?: boolean
    }
  }) {
    return request.put('/user/profile', data)
  },

  // 上传头像
  uploadAvatar(filePath: string) {
    return request.upload('/user/avatar', filePath, 'avatar')
  },

  // 修改密码
  changePassword(data: {
    oldPassword: string
    newPassword: string
  }) {
    return request.put('/user/password', data)
  }
}

// 问卷数据收集相关接口
export const questionnaireApi = {
  // 提交问卷数据
  // 响应数据结构：
  // {
  //   code: 200,
  //   message: "问卷提交成功",
  //   data: {
  //     questionnaireId: string,       // 问卷ID（重要：用于后续获取报告）
  //     riskScore: number,            // 风险分数：0-100
  //     riskLevel: string,            // 风险等级："低风险" | "中等风险" | "高风险"
  //     recommendations: Array<{      // 建议列表
  //       category: string,           // 建议分类
  //       title: string,              // 建议标题
  //       description: string,        // 建议描述
  //       priority: string            // 优先级："高" | "中" | "低"
  //     }>,
  //     nextAssessmentDate: string     // 下次评估日期 YYYY-MM-DD
  //   }
  // }
  // 错误响应：
  // - code: 400, message: "年龄不能为空" | "性别不能为空" | "饮食类型不能为空" | ...
  // - code: 400, message: "用户ID不能为空"
  // - code: 500, message: "问卷提交失败: {具体错误信息}"
  submit(data: {
    basicInfo: {
      age: number              // 年龄（必需）
      gender: string           // 性别（必需）："男" | "女"
      race?: string            // 种族（可选）
      marital?: string         // 婚姻状况（可选）
      education?: string       // 教育程度（可选）
      income?: string          // 收入（可选）
      children?: number        // 子女数量（可选）
      rent?: boolean           // 是否租房（可选）
    }
    // 性别特定信息（可选）
    maleSpecific?: {
      prostateHealth?: string
      testosterone?: string
      workStress?: string
    }
    femaleSpecific?: {
      menstrualCycle?: string
      pregnancyHistory?: string
      breastfeeding?: string
      hormoneLevel?: string
    }
    // 疾病信息（可选）
    hypertension?: {
      told?: boolean           // 是否被告知有高血压
      gestational?: boolean    // 妊娠期高血压
      prehypertension?: boolean // 高血压前期
      medication?: boolean      // 是否服药
    }
    otherConditions?: {
      hyperlipidemia?: boolean  // 高血脂
      diabetes?: boolean        // 糖尿病
      prediabetes?: boolean     // 糖尿病前期
    }
    lifestyle?: {
      smoking?: string
      drink30days?: boolean
      heavyDrinking?: boolean
      bingeDrinking?: boolean
    }
    // ========== 必需字段 ==========
    diet: {                     // 必需：饮食信息
      type: string             // 饮食类型（必需）："高盐高脂肪" | "中等" | "低盐低脂肪"
      foods?: string[]         // 可选：食物列表
    }
    exercise: {                 // 必需：运动信息
      level: string            // 锻炼水平（必需）："不锻炼" | "偶尔锻炼" | "经常锻炼"
      frequency: string        // 锻炼频率（必需）：如 "每天坚持运动一小时左右"
    }
    sleep: {                   // 必需：睡眠信息
      quality: string          // 睡眠质量（必需）："较差" | "一般" | "良好"
    }
    occupation: {              // 必需：职业信息
      type: string             // 职业类型（必需）："脑力劳动" | "体力劳动" | "混合"
      workHours: string        // 工作时间（必需）："40小时以下" | "41-50小时" | "51-60小时" | "60小时以上"
    }
    smoking: {                 // 必需：吸烟信息
      habit: string            // 吸烟习惯（必需）："从来不吸烟" | "偶尔吸烟" | "每天吸烟"
      years?: string           // 可选：吸烟年限
      dailyAmount?: string     // 可选：每日吸烟量
    }
    drinking: {                // 必需：饮酒信息
      frequency: string        // 饮酒频率（必需）："从不饮酒" | "每月小于5次" | "每周1-2次" | "每周3次以上"
    }
    stress: {                  // 必需：压力信息
      workStress: string      // 工作压力（必需）："不大" | "较大" | "很大" | "非常大"
      anxietyLevel: string     // 焦虑水平（必需）："从不或偶尔" | "有时" | "经常" | "总是"
    }
    weight: {                  // 必需：体重信息
      status: string           // 体重状态（必需）："偏瘦" | "正常" | "超重" | "肥胖"
    }
    // ========== 实验室检查指标（可选，但强烈建议填写） ==========
    labTests?: {
      // ========== 血脂相关指标 ==========
      /** 总胆固醇（TC）mmol/L，正常<5.2，冠心病<4.5 */
      totalCholesterol?: number
      /** 低密度脂蛋白胆固醇（LDL-C）mmol/L，正常<3.4，高危<2.6，极高危<1.8 */
      ldlc?: number
      /** 高密度脂蛋白胆固醇（HDL-C）mmol/L，男性≥1.0，女性≥1.3 */
      hdlc?: number
      /** LDL-C/HDL-C 比值（自动计算或手动输入） */
      ldlcHdlcRatio?: number
      /** 甘油三酯（TG）mmol/L，正常<1.7 */
      triglycerides?: number
      
      // ========== 血压与血糖 ==========
      /** 收缩压（SBP）mmHg，正常<140，合并糖尿病<130 */
      systolicBloodPressure?: number
      /** 舒张压（DBP）mmHg，正常<90，合并糖尿病<80 */
      diastolicBloodPressure?: number
      /** 空腹血糖（FBG）mmol/L，正常<6.1 */
      fastingGlucose?: number
      /** 餐后2小时血糖 mmol/L，正常<7.8 */
      postprandialGlucose?: number
      /** 糖化血红蛋白（HbA1c）% */
      hba1c?: number
      
      // ========== 心肌损伤标志物 ==========
      /** 肌钙蛋白T（cTnT）ng/mL，正常<0.1 */
      troponinT?: number
      /** 肌钙蛋白I（cTnI）ng/mL，正常<0.1（与troponinT二选一） */
      troponinI?: number
      /** 肌酸激酶同工酶（CK-MB）U/L，正常<5 */
      ckMb?: number
      /** CK-MB占总CK活性百分比 %，正常<5 */
      ckMbPercentage?: number
      
      // ========== 其他相关指标 ==========
      /** 超敏C反应蛋白（hs-CRP）mg/L，正常<3，理想<1 */
      hsCrp?: number
      /** 心电图结果（文本描述） */
      ecgResult?: string
      /** 冠脉CTA/造影结果（文本描述） */
      coronaryImagingResult?: string
      /** 血管狭窄程度 0-100，0-30%正常，30-50%轻度，50-70%中度，≥70%重度 */
      stenosisPercentage?: number
    }
    // ========== 冠状动脉病变信息（可选，但强烈建议填写） ==========
    coronaryLesion?: {
      diseasedBranches?: number  // 病变支数：0-3（关键指标）
      syntaxScore?: number       // SYNTAX 评分：0-100（关键指标）
      targetLesions?: number     // 靶病变数量（可选）
      leftMainLesion?: boolean   // 左主干病变（可选）
      threeVesselDisease?: boolean // 三支病变（可选）
    }
    // ========== 他人预测时使用 ==========
    predictionType: string    // 必需：预测类型 "self" | "other"
    targetInfo?: {             // 他人预测时使用（可选）
      name?: string            // 被预测人姓名
      relation?: string        // 关系
      note?: string            // 备注
    }
  }) {
    return request.post('/questionnaire/submit', data)
  },

  // 获取问卷历史
  getHistory(params?: {
    page?: number      // 页码，默认1
    limit?: number     // 每页数量，默认10
    type?: string      // 问卷类型（可选）
  }) {
    let queryString = ''
    if (params) {
      const queryParts: string[] = []
      if (params.page) queryParts.push(`page=${params.page}`)
      if (params.limit) queryParts.push(`limit=${params.limit}`)
      if (params.type) queryParts.push(`type=${params.type}`)
      queryString = queryParts.length > 0 ? `?${queryParts.join('&')}` : ''
    }
    
    return request.get(`/questionnaire/history${queryString}`)
  },

  // 获取问卷详情
  getDetail(questionnaireId: string) {
    return request.get(`/questionnaire/${questionnaireId}`)
  },

  // 提交问卷二数据（基于实验室检查指标的风险评估）
  // 使用 /questionnaire/submit 接口，与问卷一使用相同接口
  // 响应数据结构：
  // {
  //   code: 200,
  //   message: "问卷提交成功",
  //   data: {
  //     questionnaireId: string,       // 问卷ID（重要：用于后续获取报告）
  //     riskScore: number,            // 风险分数：0-100
  //     riskLevel: string,            // 风险等级："低风险" | "中等风险" | "高风险"
  //     recommendations: Array<{      // 建议列表
  //       category: string,           // 建议分类
  //       title: string,              // 建议标题
  //       description: string,        // 建议描述
  //       priority: string            // 优先级："高" | "中" | "低"
  //     }>,
  //     nextAssessmentDate: string     // 下次评估日期 YYYY-MM-DD
  //   }
  // }
  // 注意：留空的字段不传或传 null，后端会默认按低风险得分处理
  submitQuestionnaire2(data: {
    predictionType: string              // 必需：预测类型 "self" | "other"
    basicInfo: {
      name?: string            // 姓名（可选）
      gender: string           // 性别（必需）："男" | "女"
      age: number              // 年龄（必需）
      address?: string         // 住址（可选）
      race?: string            // 种族（可选）
      marital?: string         // 婚姻状况（可选）
      education?: string       // 教育程度（可选）
      income?: string          // 收入（可选）
      children?: number        // 子女数量（可选）
      rent?: boolean           // 是否租房（可选）
    }
    // 独立危险因素（放在 otherConditions 中）
    otherConditions?: {
      hyperlipidemia?: boolean  // 高血脂
      diabetes?: boolean        // 糖尿病病史
      prediabetes?: boolean     // 糖尿病前期
    }
    // 高血压信息
    hypertension?: {
      told?: boolean           // 是否被告知有高血压（对应高血压病史）
      gestational?: boolean    // 妊娠期高血压
      prehypertension?: boolean // 高血压前期
      medication?: boolean      // 是否服药
    }
    // 实验室检查指标（所有字段可选，留空时后端默认低风险得分）
    labTests?: {
      // 血脂相关指标
      totalCholesterol?: number        // 总胆固醇（TC）mmol/L
      ldlc?: number                    // 低密度脂蛋白胆固醇（LDL-C）mmol/L
      hdlc?: number                    // 高密度脂蛋白胆固醇（HDL-C）mmol/L
      triglycerides?: number            // 甘油三酯（TG）mmol/L
      apoa1?: number                    // 载脂蛋白A1（ApoA1）g/L
      apob?: number                     // 载脂蛋白B（ApoB）g/L
      apoa1ApobRatio?: number          // 载脂蛋白A1/B比值
      lpa?: number                      // 脂蛋白(a)（Lp(a)）mg/dL
      
      // 血压与血糖
      systolicBloodPressure?: number   // 收缩压（SBP）mmHg
      diastolicBloodPressure?: number  // 舒张压（DBP）mmHg
      fastingGlucose?: number          // 空腹血糖（FBG）mmol/L
      postprandialGlucose?: number     // 餐后2小时血糖 mmol/L
      randomGlucose?: number            // 随机血糖 mmol/L
      hba1c?: number                    // 糖化血红蛋白（HbA1c）%
      
      // 心肌损伤标志物
      troponinT?: number               // 肌钙蛋白T（cTnT）ng/mL
      troponinI?: number                // 肌钙蛋白I（cTnI）ng/mL
      ckMb?: number                     // 肌酸激酶同工酶（CK-MB）U/L
      ckMbPercentage?: number           // CK-MB占总CK活性百分比 %
      
      // 其他相关指标
      ast?: number                      // 天冬氨酸氨基转移酶（AST）U/L
      uricAcid?: number                 // 尿酸 µmol/L
      homocysteine?: number             // 同型半胱氨酸（Hcy）µmol/L
      hsCrp?: number                    // 超敏C反应蛋白（hs-CRP）mg/L
      lvef?: number                     // 左心室射血分数（LVEF）%
      bmi?: number                      // 体重指数（BMI）kg/m²
      rbc?: number                      // 红细胞计数（RBC）×10¹²/L
      wbc?: number                      // 白细胞计数（WBC）×10⁹/L
      creatinine?: number                // 肌酐 µmol/L
      egfr?: number                     // 肾小球滤过率（eGFR）ml/min/1.73m²
      fibrinogen?: number               // 纤维蛋白原 g/L
      
      // 影像学检查
      ecgResult?: string                // 心电图结果（文本描述）
      coronaryImagingResult?: string    // 冠脉CTA/造影结果（文本描述）
      stenosisPercentage?: number       // 血管狭窄程度 0-100%
    }
    // 冠状动脉病变信息（可选）
    coronaryLesion?: {
      diseasedBranches?: number  // 病变支数：0-3（关键指标）
      syntaxScore?: number       // SYNTAX 评分：0-100（关键指标）
      targetLesions?: number     // 靶病变数量（可选）
      leftMainLesion?: boolean   // 左主干病变（可选）
      threeVesselDisease?: boolean // 三支病变（可选）
    }
    // 他人预测时使用
    targetInfo?: {
      name?: string            // 被预测人姓名
      relation?: string        // 关系
      note?: string            // 备注
    }
  }) {
    return request.post('/questionnaire/submit', data)
  }
}

// 风险评估分析相关接口
export const analysisApi = {
  // 获取风险分析报告
  // 响应数据结构：
  // {
  //   code: 200,
  //   message: string,
  //   data: {
  //     questionnaireId: string,
  //     overallRisk: {                    // 整体风险
  //       score: number,                  // 风险分数 0-100
  //       level: string,                  // 风险等级："低风险" | "中等风险" | "高风险"
  //       description: string             // 风险描述
  //     },
  //     riskFactors: Array<{             // 风险因子列表
  //       name: string,                   // 因子名称，如 "年龄"、"低密度脂蛋白胆固醇（LDL-C）"
  //       value: string,                  // 因子值，如 "45岁"、"3.5 mmol/L"
  //       riskLevel: string,              // 风险等级："低" | "中" | "高" | "极高"
  //       contribution: number,           // 贡献度（分数）
  //       standard?: string                // 正常值标准（可选）
  //     }>,
  //     recommendations: Array<{          // 建议列表
  //       category: string,               // 建议分类："医疗建议" | "生活方式" | "运动" | "血脂管理" | "血压管理" | "血糖管理" | "紧急医疗" | "炎症管理"
  //       title: string,                   // 建议标题
  //       description: string,             // 建议描述
  //       priority: string,                // 优先级："高" | "中" | "低" | "极高"
  //       actionable?: boolean,            // 是否可执行（可选）
  //       target?: string,                 // 目标值（可选）
  //       urgent?: boolean                 // 是否紧急（可选）
  //     }>,
  //     comparison: {                     // 对比分析
  //       ageGroup?: string,               // 年龄组对比
  //       genderGroup?: string,            // 性别组对比
  //       lifestyleGroup?: string         // 生活方式组对比
  //     },
  //     trends: {                         // 趋势分析
  //       previousScore?: number,           // 上次分数（首次评估为null）
  //       change?: number,                 // 分数变化
  //       trend?: string                   // 趋势："首次评估" | "改善" | "稳定" | "恶化"
  //     }
  //   }
  // }
  getReport(questionnaireId: string) {
    return request.get(`/analysis/report/${questionnaireId}`)
  },

  // 获取个性化建议
  getRecommendations(questionnaireId: string) {
    return request.get(`/analysis/recommendations/${questionnaireId}`)
  },

  // 获取历史风险评估报告列表
  // 响应数据结构：
  // {
  //   code: 200,
  //   message: string,
  //   data: {
  //     list: ReportItem[],      // 报告列表
  //     total: number,            // 总记录数
  //     page: number,             // 当前页码
  //     limit: number,            // 每页数量
  //     totalPages: number        // 总页数
  //   }
  // }
  // ReportItem: {
  //   questionnaireId: string,    // 问卷ID
  //   riskScore: number,          // 风险分数（0-100）
  //   riskLevel: string,          // 风险等级："低风险" | "中等风险" | "高风险"
  //   createdAt: string,          // 创建时间，格式：YYYY-MM-DD HH:mm:ss
  //   hasFullReport: boolean,     // 是否有完整报告
  //   overallRisk: {             // 整体风险信息
  //     score: number,
  //     level: string,
  //     description: string
  //   },
  //   mainRiskFactors: RiskFactor[] // 主要风险因子（前3个，按贡献度排序）
  // }
  getHistoryReports(params?: {
    page?: number      // 页码，默认1（从1开始）
    limit?: number     // 每页数量，默认10（最大50）
    sort?: string      // 排序方式，默认"desc"（"desc"降序或"asc"升序）
  }) {
    let queryString = ''
    if (params) {
      const queryParts: string[] = []
      if (params.page) queryParts.push(`page=${params.page}`)
      if (params.limit) queryParts.push(`limit=${params.limit}`)
      if (params.sort) queryParts.push(`sort=${params.sort}`)
      queryString = queryParts.length > 0 ? `?${queryParts.join('&')}` : ''
    }
    return request.get(`/analysis/reports/history${queryString}`)
  },

  // 获取报告统计信息
  // 响应数据结构：
  // {
  //   code: 200,
  //   message: string,
  //   data: {
  //     totalReports: number,              // 报告总数
  //     latestReport: ReportSummary | null, // 最近一次报告摘要
  //     previousReport: ReportSummary | null, // 上一次报告摘要（用于对比）
  //     trend: {                            // 趋势分析
  //       scoreChange: number,              // 分数变化（正数表示上升，负数表示下降）
  //       levelChange: string,              // 等级变化："improved" | "worsened" | "stable" | "no_change"
  //       description: string                // 趋势描述
  //     },
  //     averageRiskScore: number | null,    // 平均风险分数
  //     riskDistribution: {                 // 风险分布
  //       [key: string]: number              // key: "低风险" | "中等风险" | "高风险", value: 数量
  //     },
  //     lastAssessmentDate: string | null,   // 最近评估日期 YYYY-MM-DD
  //     nextAssessmentDate: string | null   // 下次评估日期 YYYY-MM-DD
  //   }
  // }
  getReportStatistics() {
    return request.get('/analysis/reports/statistics')
  },

  // 获取历史总体数据分析（问卷二相关指标统计）
  // 响应数据结构：
  // {
  //   code: 200,
  //   message: string,
  //   data: {
  //     totalCount: number,              // 总问卷数（筛选后）
  //     validCount: number,              // 有效问卷数（有实验室检查指标的）
  //     averageRiskScore: number,        // 平均风险分数
  //     labTests: {                      // 实验室检查指标统计
  //       totalCholesterol: IndicatorStats,
  //       ldlc: IndicatorStats,
  //       hdlc: IndicatorStats,
  //       triglycerides: IndicatorStats,
  //       fastingGlucose: IndicatorStats,
  //       hba1c: IndicatorStats
  //     },
  //     coronaryLesion: {                // 冠状动脉病变统计
  //       total: number,                  // 有病变数据的问卷数
  //       diseasedBranches: {             // 病变支数分布
  //         "0": number, "1": number, "2": number, "3": number
  //       },
  //       syntaxScore: {                 // SYNTAX评分统计
  //         average: number,              // 平均值
  //         min: number,                  // 最小值
  //         max: number                   // 最大值
  //       }
  //     }
  //   }
  // }
  // IndicatorStats: {
  //   average: number,                   // 平均值
  //   distribution: {                    // 正常/异常分布（百分比）
  //     normal: number,                   // 正常百分比
  //     abnormal: number                  // 异常百分比
  //   },
  //   riskDistribution: {                // 风险分布（百分比）
  //     low: number,                      // 低风险百分比
  //     medium: number,                   // 中等风险百分比
  //     high: number                      // 高风险百分比
  //   }
  // }
  getDataAnalysis(params?: {
    startDate?: string    // 开始日期，格式：YYYY-MM-DD
    endDate?: string      // 结束日期，格式：YYYY-MM-DD
    gender?: string       // 性别筛选："男" 或 "女"
    ageRange?: string     // 年龄范围，格式："20-30"（最小年龄-最大年龄）
  }) {
    let queryString = ''
    if (params) {
      const queryParts: string[] = []
      if (params.startDate) queryParts.push(`startDate=${params.startDate}`)
      if (params.endDate) queryParts.push(`endDate=${params.endDate}`)
      if (params.gender) queryParts.push(`gender=${params.gender}`)
      if (params.ageRange) queryParts.push(`ageRange=${params.ageRange}`)
      queryString = queryParts.length > 0 ? `?${queryParts.join('&')}` : ''
    }
    return request.get(`/analysis/data/statistics${queryString}`)
  }
}

// 健康助手相关接口
export const healthApi = {
  // 获取健康提醒
  getReminders(date?: string) {
    const url = date ? `/health/reminders?date=${date}` : '/health/reminders'
    return request.get(url)
  },

  // 更新提醒状态
  updateReminder(reminderId: string, data: { completed: boolean }) {
    return request.put(`/health/reminders/${reminderId}`, data)
  },

  // 获取生活习惯建议
  getHabits() {
    return request.get('/health/habits')
  },

  // 记录健康数据
  recordData(data: {
    type: string
    value: string
    unit?: string
    recordedAt?: string
    notes?: string
  }) {
    return request.post('/health/data', data)
  },

  // 获取健康数据历史
  getDataHistory(params?: {
    type?: string       // 数据类型（可选）
    page?: number       // 页码，默认1
    limit?: number      // 每页数量，默认10
  }) {
    let queryString = ''
    if (params) {
      const queryParts: string[] = []
      if (params.type) queryParts.push(`type=${params.type}`)
      if (params.page) queryParts.push(`page=${params.page}`)
      if (params.limit) queryParts.push(`limit=${params.limit}`)
      queryString = queryParts.length > 0 ? `?${queryParts.join('&')}` : ''
    }
    
    return request.get(`/health/data${queryString}`)
  },

  // 获取健康知识
  getKnowledge(params?: {
    category?: string
    page?: number
    limit?: number
  }) {
    let queryString = ''
    if (params) {
      const queryParts: string[] = []
      if (params.category) queryParts.push(`category=${params.category}`)
      if (params.page) queryParts.push(`page=${params.page}`)
      if (params.limit) queryParts.push(`limit=${params.limit}`)
      queryString = queryParts.length > 0 ? `?${queryParts.join('&')}` : ''
    }
    
    return request.get(`/health/knowledge${queryString}`)
  }
}

// 系统配置相关接口（公开接口，不需要 X-User-Id）
export const systemApi = {
  // 获取系统配置
  getConfig() {
    return request.get('/system/config', { 
      requireAuth: false,
      showLoading: false  // 系统配置加载失败不影响用户体验，不显示loading
    })
  },

  // 获取地区数据
  getRegions() {
    return request.get('/system/regions', { requireAuth: false })
  }
}

// 数据统计相关接口
export const statisticsApi = {
  // 获取用户统计
  getUserStats() {
    return request.get('/statistics/user')
  },

  // 获取风险分布统计
  getRiskDistribution() {
    return request.get('/statistics/risk-distribution')
  }
}

// AI聊天相关接口
export const chatApi = {
  // 发送消息到DeepSeek AI
  sendMessage(data: {
    message: string
    conversationId?: string
    context?: any
  }) {
    // AI请求需要更长的超时时间，特别是处理长文本时
    // 设置为60秒（60000毫秒）
    return request.post('/chat/message', data, {
      showLoading: false,
      timeout: 60000  // 60秒超时
    })
  },

  // 创建新对话
  createConversation(data?: {
    title?: string
    context?: any
  }) {
    return request.post('/chat/conversation', data || {})
  },

  // 获取对话历史
  getConversationHistory(conversationId: string) {
    return request.get(`/chat/conversation/${conversationId}`)
  },

  // 获取所有对话列表
  getConversations(params?: {
    page?: number
    limit?: number
  }) {
    let queryString = ''
    if (params) {
      const queryParts: string[] = []
      if (params.page) queryParts.push(`page=${params.page}`)
      if (params.limit) queryParts.push(`limit=${params.limit}`)
      queryString = queryParts.length > 0 ? `?${queryParts.join('&')}` : ''
    }
    return request.get(`/chat/conversations${queryString}`)
  }
}