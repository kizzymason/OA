package cn.iocoder.yudao.module.law.dal.dataobject.conflict;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictLevelEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictRuleTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 利益冲突规则配置 DO
 *
 * 各律所的合规尺度不同，可在此调整每条规则的风险等级、是否强制拦截、是否可豁免，
 * 使利冲审查标准可按本所《利益冲突审查管理办法》自定义。
 *
 * @author 芋道源码
 */
@TableName("law_conflict_rule")
@KeySequence("law_conflict_rule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawConflictRuleDO extends TenantBaseDO {

    /**
     * 规则编号
     */
    @TableId
    private Long id;
    /**
     * 规则类型
     *
     * 枚举 {@link LawConflictRuleTypeEnum}
     */
    private Integer ruleType;
    /**
     * 规则名称
     */
    private String name;
    /**
     * 规则说明/依据条款
     */
    private String description;
    /**
     * 风险等级
     *
     * 枚举 {@link LawConflictLevelEnum}，可覆盖规则类型的默认等级
     */
    private Integer riskLevel;
    /**
     * 是否强制拦截：true 时命中即禁止提交，不可豁免
     */
    private Boolean blocking;
    /**
     * 是否允许豁免（需更高级别审批 + 书面同意）
     */
    private Boolean allowExempt;
    /**
     * 检索历史案件的时间范围（月），为空表示不限
     *
     * 例如设置 60，表示只检索最近 5 年结案的案件
     */
    private Integer scanMonths;
    /**
     * 是否将已归档/已结案案件纳入检索
     */
    private Boolean includeClosed;
    /**
     * 名称最小匹配长度，避免"李"这类过短名称产生海量误报
     */
    private Integer minNameLength;
    /**
     * 状态
     *
     * 枚举 {@link cn.iocoder.yudao.framework.common.enums.CommonStatusEnum}
     */
    private Integer status;
    /**
     * 排序
     */
    private Integer sort;

}
