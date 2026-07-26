package cn.iocoder.yudao.module.law.enums.expense;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 报销费用类型枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawExpenseTypeEnum implements ArrayValuable<Integer> {

    TRAVEL(1, "差旅费"),
    TRANSPORT(2, "交通费"),
    ACCOMMODATION(3, "住宿费"),
    MEAL(4, "餐饮招待费"),
    LITIGATION(5, "诉讼费/仲裁费"),
    NOTARY(6, "公证/鉴定费"),
    COPY(7, "复印档案调取费"),
    OFFICE(8, "办公用品费"),
    COMMUNICATION(9, "通讯费"),
    TRAINING(10, "培训学习费"),
    OTHER(99, "其他费用");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawExpenseTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
