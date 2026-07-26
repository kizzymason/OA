package cn.iocoder.yudao.module.law.enums.finance;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 会计凭证状态枚举
 *
 * 制单 → 审核 → 入账（记账），已入账凭证不可修改，只能通过红冲处理。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFinVoucherStatusEnum implements ArrayValuable<Integer> {

    DRAFT(0, "暂存"),
    AUDITED(1, "已审核"),
    POSTED(2, "已入账"),
    REVERSED(3, "已红冲");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFinVoucherStatusEnum::getStatus).toArray(Integer[]::new);

    private final Integer status;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isPosted(Integer status) {
        return ObjUtil.equal(POSTED.status, status);
    }

    public static boolean isDraft(Integer status) {
        return ObjUtil.equal(DRAFT.status, status);
    }

}
