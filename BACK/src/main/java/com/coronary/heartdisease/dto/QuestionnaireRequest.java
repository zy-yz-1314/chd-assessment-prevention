package com.coronary.heartdisease.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

/**
 * 问卷提交请求DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class QuestionnaireRequest {

    @Valid
    @NotNull(message = "基本信息不能为空")
    private BasicInfo basicInfo;

    private MaleSpecific maleSpecific;
    private FemaleSpecific femaleSpecific;
    private Hypertension hypertension;
    private OtherConditions otherConditions;
    private Lifestyle lifestyle;
    
    // 新增字段
    private Diet diet;
    private Exercise exercise;
    private Sleep sleep;
    private Occupation occupation;
    private Smoking smoking;
    private Drinking drinking;
    private Stress stress;
    private Weight weight;

    // 实验室检查指标（基于表格数据的关键指标）
    private LabTests labTests;
    
    // 冠状动脉病变信息（基于表格数据的关键指标）
    private CoronaryLesion coronaryLesion;

    @NotNull(message = "预测类型不能为空")
    private String predictionType;

    private TargetInfo targetInfo;

    /**
     * 基本信息
     */
    @Data
    public static class BasicInfo {
        @NotNull(message = "年龄不能为空")
        private Integer age;
        private String race;
        @NotNull(message = "性别不能为空")
        private String gender;
        private String marital;
        private String education;
        private String income;
        private Integer children;
        private Boolean rent;
    }

    /**
     * 男性特定信息
     */
    @Data
    public static class MaleSpecific {
        private String prostateHealth;
        private String testosterone;
        private String workStress;
    }

    /**
     * 女性特定信息
     */
    @Data
    public static class FemaleSpecific {
        private String menstrualCycle;
        private String pregnancyHistory;
        private String breastfeeding;
        private String hormoneLevel;
    }

    /**
     * 高血压信息
     */
    @Data
    public static class Hypertension {
        private Boolean told;
        private Boolean gestational;
        private Boolean prehypertension;
        private Boolean medication;
    }

    /**
     * 其他疾病信息
     */
    @Data
    public static class OtherConditions {
        private Boolean hyperlipidemia;
        private Boolean diabetes;
        private Boolean prediabetes;
    }

    /**
     * 生活方式信息
     */
    @Data
    public static class Lifestyle {
        private String smoking;
        private Boolean drink30days;
        private Boolean heavyDrinking;
        private Boolean bingeDrinking;
    }

    /**
     * 饮食习惯
     */
    @Data
    public static class Diet {
        @NotNull(message = "饮食类型不能为空")
        private String type;
        private String[] foods;
    }

    /**
     * 体育锻炼
     */
    @Data
    public static class Exercise {
        @NotNull(message = "锻炼水平不能为空")
        private String level;
        @NotNull(message = "锻炼频率不能为空")
        private String frequency;
    }

    /**
     * 睡眠质量
     */
    @Data
    public static class Sleep {
        @NotNull(message = "睡眠质量不能为空")
        private String quality;
    }

    /**
     * 职业工作
     */
    @Data
    public static class Occupation {
        @NotNull(message = "职业类型不能为空")
        private String type;
        @NotNull(message = "工作时间不能为空")
        private String workHours;
    }

    /**
     * 吸烟情况
     */
    @Data
    public static class Smoking {
        @NotNull(message = "吸烟习惯不能为空")
        private String habit;
        private String years;
        private String dailyAmount;
    }

    /**
     * 饮酒情况
     */
    @Data
    public static class Drinking {
        @NotNull(message = "饮酒频率不能为空")
        private String frequency;
    }

    /**
     * 压力评估
     */
    @Data
    public static class Stress {
        @NotNull(message = "工作压力不能为空")
        private String workStress;
        @NotNull(message = "焦虑水平不能为空")
        private String anxietyLevel;
    }

    /**
     * 体重状况
     */
    @Data
    public static class Weight {
        @NotNull(message = "体重状态不能为空")
        private String status;
    }

    /**
     * 实验室检查指标
     * 包含血脂、血糖、血压、心肌损伤标志物等二级问卷指标
     */
    @Data
    public static class LabTests {
        // ========== 血脂相关指标 ==========
        
        // 总胆固醇（TC）mmol/L
        // 正常范围：<5.2mmol/L（200mg/dL）
        // 冠心病患者需控制在更低水平（如<4.5mmol/L）
        private Double totalCholesterol;
        
        // 低密度脂蛋白胆固醇（LDL-C）mmol/L
        // 正常范围：<3.4mmol/L（130mg/dL）
        // 高危人群（如已确诊冠心病）需<2.6mmol/L（100mg/dL）
        // 极高危人群需<1.8mmol/L（70mg/dL）
        private Double ldlc;
        
        // 高密度脂蛋白胆固醇（HDL-C）mmol/L
        // 正常范围：男性≥1.0mmol/L（40mg/dL），女性≥1.3mmol/L（50mg/dL）
        private Double hdlc;
        
        // LDL-C/HDL-C 比值（自动计算或手动输入）
        private Double ldlcHdlcRatio;
        
        // 甘油三酯（TG）mmol/L
        // 正常范围：<1.7mmol/L（150mg/dL）
        private Double triglycerides;
        
        // 载脂蛋白A1（ApoA1）g/L
        // 正常范围：1.0-1.6g/L
        private Double apoa1;
        
        // 载脂蛋白B（ApoB）g/L
        // 正常范围：<0.90g/L（一般人群）
        private Double apob;
        
        // 载脂蛋白A1/B 比值（自动计算或手动输入）
        private Double apoa1ApobRatio;
        
        // 脂蛋白(a)（Lp(a)）mg/dL
        // 正常范围：<30mg/dL（300mg/L）
        private Double lpa;
        
        // ========== 血压与血糖 ==========
        
        // 收缩压（SBP）mmHg
        // 正常范围：<140mmHg；合并糖尿病或肾病者需<130mmHg
        private Integer systolicBloodPressure;
        
        // 舒张压（DBP）mmHg
        // 正常范围：<90mmHg；合并糖尿病或肾病者需<80mmHg
        private Integer diastolicBloodPressure;
        
        // 空腹血糖（FBG）mmol/L
        // 正常范围：<6.1mmol/L（110mg/dL）
        private Double fastingGlucose;
        
        // 餐后2小时血糖 mmol/L
        // 正常范围：<7.8mmol/L
        private Double postprandialGlucose;
        
        // 糖化血红蛋白（HbA1c）%
        private Double hba1c;
        
        // 随机血糖（Random Blood Glucose）mmol/L
        // 正常范围：<7.8mmol/L（非空腹状态）
        private Double randomGlucose;
        
        // ========== 心肌损伤标志物 ==========
        
        // 肌钙蛋白T（cTnT）ng/mL
        // 正常值：<0.1ng/mL
        private Double troponinT;
        
        // 肌钙蛋白I（cTnI）ng/mL
        // 正常值：通常低于检测上限
        private Double troponinI;
        
        // 肌酸激酶同工酶（CK-MB）U/L
        // 正常范围：<5U/L或占总CK活性<5%
        private Double ckMb;
        
        // CK-MB占总CK活性百分比 %
        private Double ckMbPercentage;
        
        // ========== 其他相关指标 ==========
        
        // 超敏C反应蛋白（hs-CRP）mg/L
        // 正常范围：<3mg/L；理想值<1mg/L
        private Double hsCrp;
        
        // 天冬氨酸氨基转移酶（AST）U/L
        // 正常范围：男性8-40 U/L，女性6-34 U/L
        private Double ast;
        
        // 尿酸（Uric Acid）µmol/L
        // 正常范围：男性<420µmol/L，女性<360µmol/L
        private Double uricAcid;
        
        // 同型半胱氨酸（Homocysteine, Hcy）µmol/L
        // 正常范围：<15µmol/L（理想值<10µmol/L）
        private Double homocysteine;
        
        // 左心室射血分数（LVEF）%
        // 正常范围：≥55%
        private Double lvef;
        
        // 体重指数（BMI）kg/m²
        // 正常范围：18.5-23.9 kg/m²（中国标准）
        private Double bmi;
        
        // 红细胞计数（RBC）×10¹²/L
        // 正常范围：男性4.0-5.5×10¹²/L，女性3.5-5.0×10¹²/L
        private Double rbc;
        
        // 白细胞计数（WBC）×10⁹/L
        // 正常范围：3.5-9.5×10⁹/L
        private Double wbc;
        
        // 肌酐（Creatinine）µmol/L
        // 正常范围：男性53-106µmol/L，女性44-97µmol/L
        private Double creatinine;
        
        // 肾小球滤过率（eGFR）ml/min/1.73m²
        // 正常范围：≥90 ml/min/1.73m²
        private Double egfr;
        
        // 纤维蛋白原（Fibrinogen）g/L
        // 正常范围：<3.0 g/L
        private Double fibrinogen;
        
        // 心电图结果描述（可选）
        // 正常：无ST段压低或抬高、T波倒置等缺血表现
        private String ecgResult;
        
        // 冠脉CTA/造影结果（可选）
        // 血管狭窄<50%为轻度，≥50%需结合症状诊断冠心病
        private String coronaryImagingResult;
        
        // 血管狭窄程度 %（0-100）
        private Integer stenosisPercentage;
    }

    /**
     * 冠状动脉病变信息
     * 基于表格数据：病变支数和SYNTAX评分是MACCE的显著预测因子
     */
    @Data
    public static class CoronaryLesion {
        // 冠状动脉病变支数
        // 非MACCE组: 1.43 ± 0.62, MACCE组: 2.15 ± 0.80 (P<0.001)
        private Integer diseasedBranches;
        
        // SYNTAX 评分
        // 非MACCE组: 11.09 ± 1.97, MACCE组: 13.85 ± 2.39 (P<0.001)
        private Double syntaxScore;
        
        // 靶病变数量 (可选)
        private Integer targetLesions;
        
        // 左主干病变 (可选)
        private Boolean leftMainLesion;
        
        // 三支病变 (可选)
        private Boolean threeVesselDisease;
    }

    /**
     * 目标信息（他人预测时使用）
     */
    @Data
    public static class TargetInfo {
        private String name;
        private String relation;
        private String note;
    }
}
