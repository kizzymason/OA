package cn.iocoder.yudao.module.law.dal.dataobject.cases;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseStatusEnum;
import cn.iocoder.yudao.module.law.enums.cases.LawChargeTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 案件 DO
 *
 * 覆盖案件全生命周期：登记 → 利冲审查 → 立案审批 → 办理 → 结案 → 归档。
 *
 * @author 芋道源码
 */
@TableName("law_case")
@KeySequence("law_case_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawCaseDO extends LawOfficeBaseDO {

    /**
     * 案件编号
     */
    @TableId
    private Long id;
    /**
     * 案件流水号，例如 BJ-2026-MS-0001（分所编码-年度-案件类型-流水）
     */
    private String caseNo;
    /**
     * 案件名称，例如"张三诉李四民间借贷纠纷"
     */
    private String name;
    /**
     * 客户编号
     *
     * 关联 LawClientDO 的 id 字段
     */
    private Long clientId;
    /**
     * 案件类型：民事/刑事/行政/仲裁/非诉/顾问 等，对应字典 law_case_type
     */
    private Integer caseType;
    /**
     * 案由，对应字典 law_case_cause
     */
    private String cause;
    /**
     * 诉讼阶段：一审/二审/再审/执行/仲裁 等
     */
    private String stage;
    /**
     * 法院/仲裁机构名称
     */
    private String courtName;
    /**
     * 法院案号，例如（2026）京0105民初1234号
     *
     * 用于"同一案件本所已代理另一方"这一禁止级利冲的精确判定
     */
    private String courtCaseNo;
    /**
     * 承办法官/仲裁员
     */
    private String judgeName;
    /**
     * 主办律师用户编号
     */
    private Long leaderUserId;
    /**
     * 案源律师用户编号（案源提成的分配依据）
     */
    private Long sourceUserId;
    /**
     * 案源来源，对应字典 law_case_source
     */
    private Integer sourceType;
    /**
     * 标的额
     */
    private BigDecimal targetAmount;
    /**
     * 收费方式
     *
     * 枚举 {@link LawChargeTypeEnum}
     */
    private Integer chargeType;
    /**
     * 合同约定律师费
     */
    private BigDecimal contractAmount;
    /**
     * 已收律师费（由收款单汇总回写）
     */
    private BigDecimal receivedAmount;
    /**
     * 风险代理比例（%）
     */
    private BigDecimal riskRatio;
    /**
     * 计时单价（元/小时）
     */
    private BigDecimal hourlyRate;
    /**
     * 委托日期
     */
    private LocalDate entrustDate;
    /**
     * 委托合同编号
     */
    private String contractNo;
    /**
     * 立案日期
     */
    private LocalDate filingDate;
    /**
     * 结案日期
     */
    private LocalDate closeDate;
    /**
     * 结案方式：判决/调解/撤诉/和解/裁定 等
     */
    private String closeType;
    /**
     * 结案结果说明
     */
    private String closeResult;
    /**
     * 案件状态
     *
     * 枚举 {@link LawCaseStatusEnum}
     */
    private Integer status;
    /**
     * 利冲审查单编号
     *
     * 关联 LawConflictCheckDO 的 id 字段
     */
    private Long conflictCheckId;
    /**
     * 利冲审查结论
     *
     * 枚举 {@link cn.iocoder.yudao.module.law.enums.conflict.LawConflictResultEnum}
     */
    private Integer conflictResult;
    /**
     * 立案审批的流程实例编号
     */
    private Long flowInstanceId;
    /**
     * 保密等级：等级越高，可见范围越小
     */
    private Integer secretLevel;
    /**
     * 是否重大疑难案件
     */
    private Boolean important;
    /**
     * 最后一次进展更新时间，用于"久未更新案件"预警
     */
    private LocalDateTime lastProgressTime;
    /**
     * 归档号
     */
    private String archiveNo;
    /**
     * 归档时间
     */
    private LocalDateTime archiveTime;
    /**
     * 案件简介/事实概要
     */
    private String description;
    /**
     * 备注
     */
    private String remark;

}
