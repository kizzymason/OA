package cn.iocoder.yudao.module.law.enums.office;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 分所类型枚举
 *
 * 总分所架构：一个租户（律所集团）内，有且仅有一个【总所】，其余为【分所】/【办公室】。
 * 总所可查看全所数据；分所仅可查看本所数据，相对独立运营。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawOfficeTypeEnum implements ArrayValuable<Integer> {

    HEAD(1, "总所"),
    BRANCH(2, "分所"),
    DEPARTMENT(3, "办公室/团队");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawOfficeTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isHead(Integer type) {
        return ObjUtil.equal(HEAD.type, type);
    }

}
