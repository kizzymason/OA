package cn.iocoder.yudao.module.law.enums.flow;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 审批业务类型枚举
 *
 * 每一种业务单据对应一个业务类型，流程定义按业务类型匹配，实现"一类单据、多套流程、按条件路由"。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFlowBizTypeEnum implements ArrayValuable<Integer> {

    CONFLICT_CHECK(10, "利益冲突审查", "law_conflict_check"),
    CASE_FILING(11, "案件立案", "law_case"),
    CASE_CLOSE(12, "案件结案", "law_case"),
    EXPENSE(20, "费用报销", "law_expense"),
    PAYMENT(21, "付款申请", "law_fin_payment"),
    INVOICE(22, "开票申请", "law_fin_invoice"),
    SETTLEMENT(23, "律师提成结算", "law_fin_settlement"),
    SEAL_APPLY(30, "用章申请", "law_seal_apply"),
    LEAVE(40, "请假申请", "law_leave"),
    TRAVEL(41, "出差申请", "law_travel"),
    DOC_BORROW(50, "卷宗借阅", "law_doc_file");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFlowBizTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;
    /**
     * 业务表名，便于前端展示与流程配置时定位
     */
    private final String tableName;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static LawFlowBizTypeEnum valueOfType(Integer type) {
        return Arrays.stream(values()).filter(item -> ObjUtil.equal(item.getType(), type))
                .findFirst().orElse(null);
    }

    public static String getNameByType(Integer type) {
        LawFlowBizTypeEnum bizType = valueOfType(type);
        return bizType == null ? String.valueOf(type) : bizType.getName();
    }

}
