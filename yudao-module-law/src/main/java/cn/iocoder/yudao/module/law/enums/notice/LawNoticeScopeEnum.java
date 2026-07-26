package cn.iocoder.yudao.module.law.enums.notice;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 通知发布范围枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawNoticeScopeEnum implements ArrayValuable<Integer> {

    ALL(1, "全所（含所有分所）"),
    OFFICE(2, "指定分所"),
    DEPT(3, "指定部门"),
    USER(4, "指定人员"),
    ROLE(5, "指定角色");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawNoticeScopeEnum::getScope).toArray(Integer[]::new);

    private final Integer scope;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isAll(Integer scope) {
        return ObjUtil.equal(ALL.scope, scope);
    }

}
