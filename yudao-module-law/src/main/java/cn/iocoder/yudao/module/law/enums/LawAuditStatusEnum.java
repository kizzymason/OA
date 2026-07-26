package cn.iocoder.yudao.module.law.enums;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 通用审批状态枚举
 *
 * 所有需要审批的业务单据（报销、用章、请假、出差、付款、利冲审查等）共用该状态。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawAuditStatusEnum implements ArrayValuable<Integer> {

    DRAFT(0, "草稿"),
    PROCESS(1, "审批中"),
    APPROVE(2, "审批通过"),
    REJECT(3, "审批不通过"),
    CANCEL(4, "已撤销");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawAuditStatusEnum::getStatus).toArray(Integer[]::new);

    private final Integer status;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isDraft(Integer status) {
        return ObjUtil.equal(DRAFT.status, status);
    }

    public static boolean isProcess(Integer status) {
        return ObjUtil.equal(PROCESS.status, status);
    }

    public static boolean isApprove(Integer status) {
        return ObjUtil.equal(APPROVE.status, status);
    }

    /**
     * 判断是否为结束状态（通过、不通过、撤销）
     *
     * @param status 状态
     * @return 是否结束
     */
    public static boolean isEnd(Integer status) {
        return ObjUtil.equal(APPROVE.status, status)
                || ObjUtil.equal(REJECT.status, status)
                || ObjUtil.equal(CANCEL.status, status);
    }

}
