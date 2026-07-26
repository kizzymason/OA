package cn.iocoder.yudao.module.law.enums.admin;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 人员在职状态枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawStaffStatusEnum implements ArrayValuable<Integer> {

    PROBATION(1, "试用期"),
    REGULAR(2, "正式"),
    LEAVE_OF_ABSENCE(3, "停薪留职"),
    RESIGNED(4, "已离职");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawStaffStatusEnum::getStatus).toArray(Integer[]::new);

    private final Integer status;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isResigned(Integer status) {
        return ObjUtil.equal(RESIGNED.status, status);
    }

}
