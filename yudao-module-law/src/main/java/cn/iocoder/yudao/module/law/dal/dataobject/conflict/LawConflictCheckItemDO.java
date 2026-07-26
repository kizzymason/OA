package cn.iocoder.yudao.module.law.dal.dataobject.conflict;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictLevelEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictRuleTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 利益冲突命中明细 DO
 *
 * 每一条记录描述"本次某个主体"与"历史某个案件的某个主体"之间的一次命中，
 * 是利冲审查报告的正文，也是日后合规检查的证据。
 *
 * @author 芋道源码
 */
@TableName("law_conflict_check_item")
@KeySequence("law_conflict_check_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawConflictCheckItemDO extends TenantBaseDO {

    /**
     * 明细编号
     */
    @TableId
    private Long id;
    /**
     * 利冲审查单编号
     */
    private Long checkId;
    /**
     * 命中规则类型
     *
     * 枚举 {@link LawConflictRuleTypeEnum}
     */
    private Integer ruleType;
    /**
     * 规则名称（快照）
     */
    private String ruleName;
    /**
     * 风险等级
     *
     * 枚举 {@link LawConflictLevelEnum}
     */
    private Integer riskLevel;
    /**
     * 匹配方式：1-证件号精确匹配 2-名称完全一致 3-归一化名称一致 4-名称包含
     */
    private Integer matchType;
    /**
     * 匹配度（0-100），用于排序与人工复核优先级
     */
    private Integer matchScore;

    // ========== 本次案件方 ==========
    /**
     * 本次主体名称
     */
    private String sourceName;
    /**
     * 本次主体角色
     *
     * 枚举 {@link cn.iocoder.yudao.module.law.enums.conflict.LawPartyRoleEnum}
     */
    private Integer sourceRole;
    /**
     * 本次主体的当事人编号
     */
    private Long sourcePartyId;

    // ========== 历史命中方 ==========
    /**
     * 命中的历史当事人编号
     */
    private Long targetPartyId;
    /**
     * 命中的历史主体名称
     */
    private String targetName;
    /**
     * 命中的历史主体角色
     */
    private Integer targetRole;
    /**
     * 命中的历史案件编号
     */
    private Long targetCaseId;
    /**
     * 命中的历史案件流水号
     */
    private String targetCaseNo;
    /**
     * 命中的历史案件名称
     */
    private String targetCaseName;
    /**
     * 命中的历史案件状态
     */
    private Integer targetCaseStatus;
    /**
     * 命中的历史案件所属分所编号
     */
    private Long targetOfficeId;
    /**
     * 命中的历史案件所属分所名称
     */
    private String targetOfficeName;
    /**
     * 命中的历史案件主办律师用户编号
     */
    private Long targetLeaderUserId;
    /**
     * 冲突说明（自动生成的结论性描述）
     */
    private String description;
    /**
     * 人工复核结果：1-确认冲突 2-排除（同名不同人） 3-已豁免
     */
    private Integer reviewResult;
    /**
     * 人工复核说明
     */
    private String reviewRemark;
    /**
     * 复核人用户编号
     */
    private Long reviewUserId;

}
