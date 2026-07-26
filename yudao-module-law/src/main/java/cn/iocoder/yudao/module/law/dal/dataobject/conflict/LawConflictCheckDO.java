package cn.iocoder.yudao.module.law.dal.dataobject.conflict;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictLevelEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictResultEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 利益冲突审查单 DO
 *
 * 案件登记的第一道关口。系统自动跨分所检索全所历史案件当事人，
 * 生成命中明细与风险等级，再进入审批流程由主任/合规负责人做最终裁定。
 *
 * @author 芋道源码
 */
@TableName("law_conflict_check")
@KeySequence("law_conflict_check_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawConflictCheckDO extends LawOfficeBaseDO {

    /**
     * 审查单编号
     */
    @TableId
    private Long id;
    /**
     * 审查单流水号，例如 LC-2026-0001
     */
    private String checkNo;
    /**
     * 拟承办案件名称
     */
    private String caseName;
    /**
     * 案件类型
     */
    private Integer caseType;
    /**
     * 案由
     */
    private String cause;
    /**
     * 法院案号（若已知），用于"同案双方代理"的精确判定
     */
    private String courtCaseNo;
    /**
     * 客户编号（若为老客户）
     */
    private Long clientId;
    /**
     * 拟主办律师用户编号
     */
    private Long leaderUserId;
    /**
     * 标的额
     */
    private BigDecimal targetAmount;
    /**
     * 案件简介
     */
    private String description;
    /**
     * 申请人用户编号
     */
    private Long applyUserId;
    /**
     * 申请时间
     */
    private LocalDateTime applyTime;
    /**
     * 系统检索出的最高风险等级
     *
     * 枚举 {@link LawConflictLevelEnum}
     */
    private Integer riskLevel;
    /**
     * 命中冲突条数
     */
    private Integer hitCount;
    /**
     * 检索执行时间
     */
    private LocalDateTime checkTime;
    /**
     * 检索耗时（毫秒），用于性能观测
     */
    private Long checkCost;
    /**
     * 检索范围内的历史当事人总数（体现检索覆盖面，写入审查报告）
     */
    private Integer scanCount;
    /**
     * 审查结论
     *
     * 枚举 {@link LawConflictResultEnum}
     */
    private Integer checkResult;
    /**
     * 审批意见/豁免理由
     *
     * 有条件通过时，须记录隔离措施与当事人书面同意情况
     */
    private String conclusion;
    /**
     * 隔离措施说明（信息隔离墙）
     */
    private String isolationMeasure;
    /**
     * 当事人书面同意函文件 URL
     */
    private String consentFileUrl;
    /**
     * 审批状态
     *
     * 枚举 {@link LawAuditStatusEnum}
     */
    private Integer status;
    /**
     * 审批流程实例编号
     */
    private Long flowInstanceId;
    /**
     * 生成的案件编号（审查通过并立案后回写）
     */
    private Long caseId;

}
