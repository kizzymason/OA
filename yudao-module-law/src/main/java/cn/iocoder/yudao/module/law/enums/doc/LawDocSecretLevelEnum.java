package cn.iocoder.yudao.module.law.enums.doc;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 文档密级枚举
 *
 * 律师业务档案涉及当事人隐私与商业秘密，按密级控制可见范围与下载权限。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawDocSecretLevelEnum implements ArrayValuable<Integer> {

    PUBLIC(1, "公开（全所可见）"),
    INTERNAL(2, "内部（本分所可见）"),
    CONFIDENTIAL(3, "秘密（办案团队可见）"),
    TOP_SECRET(4, "机密（授权人可见，下载需审批）");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawDocSecretLevelEnum::getLevel).toArray(Integer[]::new);

    private final Integer level;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isTopSecret(Integer level) {
        return ObjUtil.equal(TOP_SECRET.level, level);
    }

}
