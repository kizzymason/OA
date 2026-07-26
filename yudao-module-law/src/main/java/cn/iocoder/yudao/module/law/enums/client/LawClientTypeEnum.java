package cn.iocoder.yudao.module.law.enums.client;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 客户主体类型枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawClientTypeEnum implements ArrayValuable<Integer> {

    PERSON(1, "个人客户"),
    COMPANY(2, "企业客户"),
    ORGANIZATION(3, "社会组织"),
    GOVERNMENT(4, "政府/事业单位");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawClientTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isPerson(Integer type) {
        return ObjUtil.equal(PERSON.type, type);
    }

}
