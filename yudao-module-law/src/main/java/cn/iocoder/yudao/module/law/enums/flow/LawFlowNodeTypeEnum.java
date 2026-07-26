package cn.iocoder.yudao.module.law.enums.flow;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 审批节点类型枚举（多人审批时的通过规则）
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFlowNodeTypeEnum implements ArrayValuable<Integer> {

    /**
     * 单人审批：节点仅一名审批人
     */
    SINGLE(1, "单人审批"),
    /**
     * 会签：节点内所有审批人都同意，节点才通过；任一人驳回，节点即驳回
     */
    AND_SIGN(2, "会签（全部通过）"),
    /**
     * 或签：节点内任一审批人同意，节点即通过
     */
    OR_SIGN(3, "或签（一人通过即可）"),
    /**
     * 依次审批：节点内审批人按配置顺序逐个审批
     */
    SEQUENTIAL(4, "依次审批"),
    /**
     * 抄送：无需审批，仅通知知会
     */
    COPY(5, "抄送");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFlowNodeTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isCopy(Integer type) {
        return ObjUtil.equal(COPY.type, type);
    }

    public static boolean isOrSign(Integer type) {
        return ObjUtil.equal(OR_SIGN.type, type) || ObjUtil.equal(SINGLE.type, type);
    }

    public static boolean isSequential(Integer type) {
        return ObjUtil.equal(SEQUENTIAL.type, type);
    }

}
