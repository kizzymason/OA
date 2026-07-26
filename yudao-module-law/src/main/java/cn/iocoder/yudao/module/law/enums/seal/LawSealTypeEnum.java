package cn.iocoder.yudao.module.law.enums.seal;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 印章类型枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawSealTypeEnum implements ArrayValuable<Integer> {

    OFFICIAL(1, "律所公章"),
    CONTRACT(2, "合同专用章"),
    FINANCE(3, "财务专用章"),
    INVOICE(4, "发票专用章"),
    LEGAL_PERSON(5, "法定代表人章"),
    BRANCH(6, "分所章"),
    CASE(7, "案件专用章"),
    LAWYER(8, "律师执业章");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawSealTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
