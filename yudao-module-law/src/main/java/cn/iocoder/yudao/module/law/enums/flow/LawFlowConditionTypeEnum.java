package cn.iocoder.yudao.module.law.enums.flow;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 审批节点条件类型枚举
 *
 * 用于"多级流程自定义"：例如报销金额 &lt; 5000 只需部门负责人审批；
 * 5000 ~ 20000 增加分所主任；&gt; 20000 再增加总所财务负责人与主任。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFlowConditionTypeEnum implements ArrayValuable<Integer> {

    /**
     * 无条件，节点始终执行
     */
    ALWAYS(0, "始终执行"),
    /**
     * 金额区间：使用节点的 amountMin / amountMax 判断流程变量 amount
     */
    AMOUNT_RANGE(1, "按金额区间"),
    /**
     * 表达式：Spring EL 表达式，基于流程变量求值，例如 #amount > 10000 and #urgent == true
     */
    EXPRESSION(2, "按表达式");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFlowConditionTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isAmountRange(Integer type) {
        return ObjUtil.equal(AMOUNT_RANGE.type, type);
    }

    public static boolean isExpression(Integer type) {
        return ObjUtil.equal(EXPRESSION.type, type);
    }

}
