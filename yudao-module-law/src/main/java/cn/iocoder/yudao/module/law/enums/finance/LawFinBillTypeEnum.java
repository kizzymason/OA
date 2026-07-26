package cn.iocoder.yudao.module.law.enums.finance;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 收付款单据业务类型枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFinBillTypeEnum implements ArrayValuable<Integer> {

    // ========== 收款 ==========
    LAWYER_FEE(1, "律师代理费", true),
    CONSULT_FEE(2, "法律顾问费", true),
    RISK_FEE(3, "风险代理分成", true),
    AGENCY_RECEIPT(4, "代收当事人款项", true),
    OTHER_INCOME(9, "其他收入", true),

    // ========== 付款 ==========
    EXPENSE_REIMBURSE(11, "费用报销付款", false),
    LAWYER_SETTLEMENT(12, "律师提成结算", false),
    SALARY(13, "工资薪酬", false),
    OFFICE_COST(14, "办公运营支出", false),
    AGENCY_PAYMENT(15, "代付当事人款项", false),
    TAX(16, "税费缴纳", false),
    OTHER_PAYMENT(19, "其他支出", false);

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFinBillTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;
    /**
     * true = 收款，false = 付款
     */
    private final Boolean income;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
