package cn.iocoder.yudao.module.law.enums.finance;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 会计科目类别枚举
 *
 * 决定科目的余额方向：资产/成本/费用为借方，负债/权益/收入为贷方。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFinSubjectTypeEnum implements ArrayValuable<Integer> {

    ASSET(1, "资产", true),
    LIABILITY(2, "负债", false),
    EQUITY(3, "所有者权益", false),
    COST(4, "成本", true),
    REVENUE(5, "收入", false),
    EXPENSE(6, "费用", true);

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFinSubjectTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;
    /**
     * 余额方向是否为借方
     */
    private final Boolean debitDirection;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isRevenue(Integer type) {
        return ObjUtil.equal(REVENUE.type, type);
    }

    public static boolean isExpenseOrCost(Integer type) {
        return ObjUtil.equal(EXPENSE.type, type) || ObjUtil.equal(COST.type, type);
    }

}
