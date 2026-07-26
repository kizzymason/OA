package cn.iocoder.yudao.module.law.enums.conflict;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 利益冲突审查结论枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawConflictResultEnum implements ArrayValuable<Integer> {

    PASS(1, "通过（无冲突）"),
    PASS_WITH_CONDITION(2, "有条件通过（需信息隔离/书面同意）"),
    REJECT(3, "不通过"),
    PROHIBITED(4, "系统拦截（禁止级冲突）");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawConflictResultEnum::getResult).toArray(Integer[]::new);

    private final Integer result;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isPass(Integer result) {
        return ObjUtil.equal(PASS.result, result) || ObjUtil.equal(PASS_WITH_CONDITION.result, result);
    }

}
