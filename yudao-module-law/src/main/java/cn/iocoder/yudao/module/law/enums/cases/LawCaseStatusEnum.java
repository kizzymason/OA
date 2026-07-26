package cn.iocoder.yudao.module.law.enums.cases;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 案件状态枚举（案件全生命周期）
 *
 * 登记 → 利冲审查 → 立案审批 → 办理中 → 结案 → 归档
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawCaseStatusEnum implements ArrayValuable<Integer> {

    DRAFT(0, "登记草稿"),
    CONFLICT_CHECKING(1, "利冲审查中"),
    CONFLICT_REJECTED(2, "利冲未通过"),
    FILING(3, "立案审批中"),
    PROCESSING(4, "办理中"),
    SUSPENDED(5, "已中止"),
    CLOSED(6, "已结案"),
    ARCHIVED(7, "已归档"),
    TERMINATED(8, "已终止/解除委托");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawCaseStatusEnum::getStatus).toArray(Integer[]::new);

    private final Integer status;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isDraft(Integer status) {
        return ObjUtil.equal(DRAFT.status, status);
    }

    public static boolean isProcessing(Integer status) {
        return ObjUtil.equal(PROCESSING.status, status);
    }

    public static boolean isClosed(Integer status) {
        return ObjUtil.equal(CLOSED.status, status);
    }

    /**
     * 是否为"在办"状态：立案审批通过后至结案前
     */
    public static boolean isRunning(Integer status) {
        return ObjUtil.equal(PROCESSING.status, status) || ObjUtil.equal(SUSPENDED.status, status);
    }

}
