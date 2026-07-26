package cn.iocoder.yudao.module.law.enums.conflict;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 当事人主体类型枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawPartyTypeEnum implements ArrayValuable<Integer> {

    PERSON(1, "自然人"),
    COMPANY(2, "法人/企业"),
    ORGANIZATION(3, "非法人组织"),
    GOVERNMENT(4, "机关/事业单位");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawPartyTypeEnum::getType).toArray(Integer[]::new);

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
