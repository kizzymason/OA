package cn.iocoder.yudao.module.law.enums.doc;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 文档权限级别枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawDocPermissionEnum implements ArrayValuable<Integer> {

    READ(1, "只读"),
    DOWNLOAD(2, "可下载"),
    WRITE(3, "可编辑"),
    OWNER(4, "完全控制");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawDocPermissionEnum::getLevel).toArray(Integer[]::new);

    private final Integer level;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    /**
     * 判断持有的权限是否满足所需权限
     *
     * @param owned    持有的权限
     * @param required 所需权限
     * @return 是否满足
     */
    public static boolean satisfy(Integer owned, Integer required) {
        return owned != null && required != null && owned >= required;
    }

    public static String getNameByLevel(Integer level) {
        return Arrays.stream(values()).filter(item -> item.getLevel().equals(level))
                .map(LawDocPermissionEnum::getName).findFirst().orElse(String.valueOf(level));
    }

}
