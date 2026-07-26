package cn.iocoder.yudao.module.law.enums.client;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 客户等级枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawClientLevelEnum implements ArrayValuable<Integer> {

    VIP(1, "战略客户"),
    IMPORTANT(2, "重要客户"),
    NORMAL(3, "普通客户"),
    POTENTIAL(4, "潜在客户"),
    BLACKLIST(9, "黑名单");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawClientLevelEnum::getLevel).toArray(Integer[]::new);

    private final Integer level;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
