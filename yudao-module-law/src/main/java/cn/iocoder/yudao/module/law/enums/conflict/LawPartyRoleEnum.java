package cn.iocoder.yudao.module.law.enums.conflict;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 当事人角色枚举
 *
 * 利益冲突检索的基础维度：我方（委托人）/ 对方 / 第三人 / 关联方。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawPartyRoleEnum implements ArrayValuable<Integer> {

    /**
     * 我方当事人（委托人），即本所代理的一方
     */
    OURS(1, "我方当事人（委托人）"),
    /**
     * 对方当事人，即与委托人存在对抗关系的一方
     */
    OPPOSITE(2, "对方当事人"),
    /**
     * 第三人：与案件有法律上利害关系，但非直接对抗方
     */
    THIRD(3, "第三人"),
    /**
     * 关联方：委托人的股东、法定代表人、关联企业、近亲属等
     */
    RELATED(4, "关联方");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawPartyRoleEnum::getRole).toArray(Integer[]::new);

    private final Integer role;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isOurs(Integer role) {
        return ObjUtil.equal(OURS.role, role);
    }

    public static boolean isOpposite(Integer role) {
        return ObjUtil.equal(OPPOSITE.role, role);
    }

    public static String getNameByRole(Integer role) {
        return Arrays.stream(values()).filter(item -> ObjUtil.equal(item.getRole(), role))
                .map(LawPartyRoleEnum::getName).findFirst().orElse(String.valueOf(role));
    }

}
