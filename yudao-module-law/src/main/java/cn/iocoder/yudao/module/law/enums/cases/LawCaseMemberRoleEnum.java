package cn.iocoder.yudao.module.law.enums.cases;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 办案团队角色枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawCaseMemberRoleEnum implements ArrayValuable<Integer> {

    LEADER(1, "主办律师", true, true),
    CO_LAWYER(2, "协办律师", true, true),
    ASSISTANT(3, "律师助理", true, false),
    PARALEGAL(4, "实习律师", true, false),
    SUPERVISOR(5, "督办/合伙人", true, false),
    CLERK(6, "行政辅助", false, false);

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawCaseMemberRoleEnum::getRole).toArray(Integer[]::new);

    private final Integer role;
    private final String name;
    /**
     * 默认是否可编辑案件
     */
    private final Boolean defaultWrite;
    /**
     * 默认是否参与创收分配
     */
    private final Boolean defaultShare;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isLeader(Integer role) {
        return ObjUtil.equal(LEADER.role, role);
    }

}
