package cn.iocoder.yudao.module.law.enums.flow;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 审批任务结果枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFlowTaskResultEnum implements ArrayValuable<Integer> {

    RUNNING(1, "待审批"),
    APPROVE(2, "已同意"),
    REJECT(3, "已驳回"),
    CANCEL(4, "已取消"),
    TRANSFER(5, "已转办"),
    ADD_SIGN(6, "已加签"),
    COPY(7, "已抄送");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFlowTaskResultEnum::getResult).toArray(Integer[]::new);

    private final Integer result;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isRunning(Integer result) {
        return ObjUtil.equal(RUNNING.result, result);
    }

    public static boolean isApprove(Integer result) {
        return ObjUtil.equal(APPROVE.result, result);
    }

    public static boolean isReject(Integer result) {
        return ObjUtil.equal(REJECT.result, result);
    }

}
