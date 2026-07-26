package cn.iocoder.yudao.module.law.enums.cases;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 律师费收费方式枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawChargeTypeEnum implements ArrayValuable<Integer> {

    FIXED(1, "固定收费"),
    HOURLY(2, "计时收费"),
    RATIO(3, "按标的比例收费"),
    RISK(4, "风险代理"),
    HALF_RISK(5, "半风险代理"),
    ANNUAL(6, "常年法律顾问"),
    FREE(7, "法律援助/免费");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawChargeTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
