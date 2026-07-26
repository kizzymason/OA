package cn.iocoder.yudao.module.law.enums.finance;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 财务账户类型枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFinAccountTypeEnum implements ArrayValuable<Integer> {

    BANK(1, "银行账户"),
    CASH(2, "库存现金"),
    ALIPAY(3, "支付宝"),
    WECHAT(4, "微信"),
    /**
     * 律师费专户/当事人款项专户：代收代付款项，须与律所自有资金严格分离
     */
    TRUST(5, "当事人款项专户");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFinAccountTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
