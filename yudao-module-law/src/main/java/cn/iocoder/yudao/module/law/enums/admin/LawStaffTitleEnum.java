package cn.iocoder.yudao.module.law.enums.admin;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 律所人员职级枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawStaffTitleEnum implements ArrayValuable<Integer> {

    DIRECTOR(1, "律所主任"),
    DEPUTY_DIRECTOR(2, "副主任"),
    EQUITY_PARTNER(3, "权益合伙人"),
    PARTNER(4, "合伙人"),
    OF_COUNSEL(5, "顾问律师"),
    SENIOR_LAWYER(6, "高级律师"),
    LAWYER(7, "执业律师"),
    TRAINEE(8, "实习律师"),
    ASSISTANT(9, "律师助理"),
    ADMIN_STAFF(10, "行政人员"),
    FINANCE_STAFF(11, "财务人员");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawStaffTitleEnum::getTitle).toArray(Integer[]::new);

    private final Integer title;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
