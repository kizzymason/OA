package cn.iocoder.yudao.module.law.enums.flow;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 审批人类型枚举
 *
 * 决定节点在运行时如何解析出真实的审批人，是"流程可自定义"的核心配置项。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawFlowApproverTypeEnum implements ArrayValuable<Integer> {

    USER(1, "指定用户"),
    ROLE(2, "指定角色"),
    POST(3, "指定岗位"),
    DEPT_LEADER(4, "发起人部门负责人"),
    OFFICE_LEADER(5, "发起人所属分所主任"),
    HEAD_OFFICE_LEADER(6, "总所主任"),
    START_USER_SELECT(7, "发起人自选"),
    START_USER(8, "发起人本人"),
    CASE_LEADER(9, "案件主办律师"),
    SEAL_KEEPER(10, "印章保管人");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawFlowApproverTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isStartUserSelect(Integer type) {
        return ObjUtil.equal(START_USER_SELECT.type, type);
    }

    public static LawFlowApproverTypeEnum valueOfType(Integer type) {
        return Arrays.stream(values()).filter(item -> ObjUtil.equal(item.getType(), type))
                .findFirst().orElse(null);
    }

}
