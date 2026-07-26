package cn.iocoder.yudao.module.law.enums.doc;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 文档操作类型枚举（用于卷宗借阅与操作留痕）
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawDocOperateTypeEnum implements ArrayValuable<Integer> {

    VIEW(1, "查看"),
    DOWNLOAD(2, "下载"),
    UPLOAD(3, "上传"),
    UPDATE(4, "更新版本"),
    RENAME(5, "重命名"),
    MOVE(6, "移动"),
    DELETE(7, "删除"),
    SHARE(8, "授权共享"),
    LOCK(9, "锁定"),
    UNLOCK(10, "解锁"),
    PRINT(11, "打印"),
    BORROW(12, "借阅");

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawDocOperateTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
