package cn.iocoder.yudao.module.law.enums.cases;

import cn.iocoder.yudao.framework.common.core.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 案件日程/期限类型枚举
 *
 * 律师业务中最关键的"不可逾越期限"，系统据此做到期提醒，避免超期风险。
 *
 * @author 芋道源码
 */
@Getter
@AllArgsConstructor
public enum LawScheduleTypeEnum implements ArrayValuable<Integer> {

    COURT_SESSION(1, "开庭", true),
    EVIDENCE_DEADLINE(2, "举证期限", true),
    APPEAL_DEADLINE(3, "上诉期限", true),
    DEFENSE_DEADLINE(4, "答辩期限", true),
    LIMITATION(5, "诉讼时效", true),
    EXECUTION_DEADLINE(6, "申请执行期限", true),
    MEETING(7, "会见/约谈", false),
    FILING(8, "立案/递交材料", false),
    OTHER(99, "其他事项", false);

    public static final Integer[] ARRAYS = Arrays.stream(values()).map(LawScheduleTypeEnum::getType).toArray(Integer[]::new);

    private final Integer type;
    private final String name;
    /**
     * 是否为关键期限（逾期将产生实体权利丧失风险，默认强提醒）
     */
    private final Boolean critical;

    @Override
    public Integer[] array() {
        return ARRAYS;
    }

}
