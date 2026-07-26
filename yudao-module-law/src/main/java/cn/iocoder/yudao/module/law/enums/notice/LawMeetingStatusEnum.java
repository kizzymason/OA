package cn.iocoder.yudao.module.law.enums.notice;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 会议状态枚举
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawMeetingStatusEnum implements ArrayValuable<Integer> {

    DRAFT(0, "草稿"),
    PUBLISHED(1, "已发布"),
    SIGNING(2, "签到中"),
    PROCESSING(3, "进行中"),
    FINISHED(4, "已结束"),
    CANCELED(5, "已取消");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawMeetingStatusEnum::getStatus).toArray(Integer[]::new);

    private final Integer status;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

    public static boolean isDraft(Integer status) {
        return ObjUtil.equal(DRAFT.status, status);
    }

    /**
     * 是否允许签到：已发布 / 签到中 / 进行中
     */
    public static boolean canSign(Integer status) {
        return ObjUtil.equal(PUBLISHED.status, status)
                || ObjUtil.equal(SIGNING.status, status)
                || ObjUtil.equal(PROCESSING.status, status);
    }

}
