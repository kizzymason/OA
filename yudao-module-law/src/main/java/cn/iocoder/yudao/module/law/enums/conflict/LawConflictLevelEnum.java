package cn.iocoder.yudao.module.law.enums.conflict;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 利益冲突风险等级枚举
 *
 * 分级依据《律师执业行为规范》关于利益冲突的规定：
 * - 禁止级：法律法规明令禁止代理，不得通过豁免（如同一案件代理双方当事人）
 * - 高风险：原则上不得代理，须经全体合伙人/主任特别批准并取得双方书面同意
 * - 中风险：需说明情况并经审批，通常需设置"信息隔离墙"
 * - 低风险：提示性冲突，审批人知悉即可
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawConflictLevelEnum implements ArrayValuable<Integer> {

    NONE(0, "无冲突", "未检索到利益冲突"),
    LOW(1, "低风险", "提示性冲突，审批人知悉后可继续"),
    MEDIUM(2, "中风险", "需说明情况并经分所主任审批，建议设置信息隔离"),
    HIGH(3, "高风险", "原则上不得代理，须经总所主任特别批准并取得当事人书面同意"),
    PROHIBITED(4, "禁止级", "依据律师执业规范不得承办，系统强制拦截");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawConflictLevelEnum::getLevel).toArray(Integer[]::new);

    private final Integer level;
    private final String name;
    /**
     * 处置建议
     */
    private final String suggestion;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isProhibited(Integer level) {
        return ObjUtil.equal(PROHIBITED.level, level);
    }

    public static LawConflictLevelEnum valueOfLevel(Integer level) {
        return Arrays.stream(values()).filter(item -> ObjUtil.equal(item.getLevel(), level))
                .findFirst().orElse(NONE);
    }

    /**
     * 取两个风险等级中的较高者
     */
    public static Integer max(Integer a, Integer b) {
        int left = Objects.isNull(a) ? NONE.level : a;
        int right = Objects.isNull(b) ? NONE.level : b;
        return Math.max(left, right);
    }

}
