package cn.iocoder.yudao.module.law.enums.cases;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 案件任务状态枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawCaseTaskStatusEnum implements ArrayValuable<Integer> {

    TODO(1, "待处理"),
    DOING(2, "进行中"),
    DONE(3, "已完成"),
    CANCEL(4, "已取消");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawCaseTaskStatusEnum::getStatus).toArray(Integer[]::new);

    private final Integer status;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isDone(Integer status) {
        return ObjUtil.equal(DONE.status, status);
    }

}
