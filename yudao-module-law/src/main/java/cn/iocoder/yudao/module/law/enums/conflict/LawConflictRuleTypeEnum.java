package cn.iocoder.yudao.module.law.enums.conflict;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 利益冲突规则类型枚举
 *
 * 每条规则描述一种"本次案件主体 × 历史案件主体"的交叉命中场景，
 * 规则的默认风险等级可在 law_conflict_rule 中由律所按自身合规标准调整。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawConflictRuleTypeEnum implements ArrayValuable<Integer> {

    /**
     * 本次我方当事人，是历史案件的对方当事人 —— 典型的"反目"冲突
     */
    OURS_WAS_OPPOSITE(1, "我方当事人曾是本所案件的对方当事人",
            LawPartyRoleEnum.OURS, LawPartyRoleEnum.OPPOSITE, LawConflictLevelEnum.PROHIBITED),
    /**
     * 本次对方当事人，是本所历史/在办案件的委托人 —— 不得代理与现有客户对抗
     */
    OPPOSITE_IS_CLIENT(2, "对方当事人是本所现有或历史委托人",
            LawPartyRoleEnum.OPPOSITE, LawPartyRoleEnum.OURS, LawConflictLevelEnum.PROHIBITED),
    /**
     * 本次对方当事人，也是其他在办案件的对方当事人 —— 通常无冲突，仅作提示
     */
    OPPOSITE_WAS_OPPOSITE(3, "对方当事人在本所其他案件中同为对方当事人",
            LawPartyRoleEnum.OPPOSITE, LawPartyRoleEnum.OPPOSITE, LawConflictLevelEnum.LOW),
    /**
     * 老客户再次委托
     */
    REPEAT_CLIENT(4, "我方当事人是本所老客户（再次委托）",
            LawPartyRoleEnum.OURS, LawPartyRoleEnum.OURS, LawConflictLevelEnum.NONE),
    /**
     * 关联方冲突：本次关联方命中历史案件对方
     */
    RELATED_VS_OPPOSITE(5, "我方关联方是本所案件的对方当事人",
            LawPartyRoleEnum.RELATED, LawPartyRoleEnum.OPPOSITE, LawConflictLevelEnum.HIGH),
    /**
     * 对方关联方命中我方委托人
     */
    OPPOSITE_RELATED_IS_CLIENT(6, "对方关联方是本所委托人",
            LawPartyRoleEnum.RELATED, LawPartyRoleEnum.OURS, LawConflictLevelEnum.MEDIUM),
    /**
     * 第三人冲突
     */
    THIRD_VS_CLIENT(7, "案件第三人是本所委托人",
            LawPartyRoleEnum.THIRD, LawPartyRoleEnum.OURS, LawConflictLevelEnum.MEDIUM),
    /**
     * 同一案号，本所已代理另一方 —— 同案双方代理，绝对禁止
     */
    SAME_CASE_BOTH_SIDE(8, "同一案件本所已代理另一方当事人",
            LawPartyRoleEnum.OURS, LawPartyRoleEnum.OPPOSITE, LawConflictLevelEnum.PROHIBITED),
    /**
     * 承办律师个人冲突：拟承办律师曾在其他案件中代理过本案对方
     */
    LAWYER_SERVED_OPPOSITE(9, "拟承办律师曾代理本案对方当事人",
            LawPartyRoleEnum.OPPOSITE, LawPartyRoleEnum.OURS, LawConflictLevelEnum.HIGH),
    /**
     * 黑名单客户
     */
    CLIENT_BLACKLIST(10, "当事人处于律所黑名单",
            LawPartyRoleEnum.OURS, LawPartyRoleEnum.OURS, LawConflictLevelEnum.HIGH);

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawConflictRuleTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;
    /**
     * 本次案件中被检索主体的角色
     */
    private final LawPartyRoleEnum sourceRole;
    /**
     * 历史案件中被命中主体的角色
     */
    private final LawPartyRoleEnum targetRole;
    /**
     * 默认风险等级（可被 law_conflict_rule 配置覆盖）
     */
    private final LawConflictLevelEnum defaultLevel;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static LawConflictRuleTypeEnum valueOfType(Integer type) {
        return Arrays.stream(values()).filter(item -> ObjUtil.equal(item.getType(), type))
                .findFirst().orElse(null);
    }

}
