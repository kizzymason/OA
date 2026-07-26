package cn.iocoder.yudao.module.law.enums.office;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 律所数据范围枚举
 *
 * 用于总分所架构下的数据可见范围控制，作用于全部 law_* 业务表的 office_id 字段。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawDataScopeEnum implements ArrayValuable<Integer> {

    ALL(1, "全所（总所视角，可查看所有分所数据）"),
    OFFICE_AND_CHILD(2, "本所及下属分所"),
    OFFICE(3, "本分所"),
    SELF(4, "仅本人");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawDataScopeEnum::getScope).toArray(Integer[]::new);

    private final Integer scope;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isAll(Integer scope) {
        return ObjUtil.equal(ALL.scope, scope);
    }

    public static boolean isSelf(Integer scope) {
        return ObjUtil.equal(SELF.scope, scope);
    }

}
