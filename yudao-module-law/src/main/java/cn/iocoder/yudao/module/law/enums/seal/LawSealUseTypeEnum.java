package cn.iocoder.yudao.module.law.enums.seal;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 用章方式枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawSealUseTypeEnum implements ArrayValuable<Integer> {

    /**
     * 现场用章：保管人现场监督加盖实体印章
     */
    ON_SITE(1, "现场用印"),
    /**
     * 在线盖章：系统将电子印章图片合成到电子文件指定位置，生成带防伪码的用印记录
     */
    ONLINE(2, "在线电子盖章"),
    /**
     * 外带用章：印章需带离律所（风险最高，通常需更高级别审批）
     */
    TAKE_OUT(3, "印章外带");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawSealUseTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isOnline(Integer type) {
        return ObjUtil.equal(ONLINE.type, type);
    }

    public static boolean isTakeOut(Integer type) {
        return ObjUtil.equal(TAKE_OUT.type, type);
    }

}
