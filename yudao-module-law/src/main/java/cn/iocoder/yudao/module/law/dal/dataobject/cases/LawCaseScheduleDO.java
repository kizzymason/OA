package cn.iocoder.yudao.module.law.dal.dataobject.cases;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.cases.LawScheduleTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 案件日程与法定期限 DO
 *
 * 开庭、举证期限、上诉期限等是律师执业中不可逾越的节点，
 * 系统按 remind_days 提前提醒，并在驾驶舱做超期预警。
 *
 * @author 芋道源码
 */
@TableName("law_case_schedule")
@KeySequence("law_case_schedule_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawCaseScheduleDO extends LawOfficeBaseDO {

    /**
     * 日程编号
     */
    @TableId
    private Long id;
    /**
     * 案件编号，可为空（非案件类日程）
     */
    private Long caseId;
    /**
     * 日程类型
     *
     * 枚举 {@link LawScheduleTypeEnum}
     */
    private Integer scheduleType;
    /**
     * 标题
     */
    private String title;
    /**
     * 内容说明
     */
    private String content;
    /**
     * 地点，例如"北京市朝阳区人民法院第五法庭"
     */
    private String location;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间/截止时间
     */
    private LocalDateTime endTime;
    /**
     * 负责人用户编号
     */
    private Long ownerUserId;
    /**
     * 参与人用户编号（多个以逗号分隔）
     */
    private String participantUserIds;
    /**
     * 提前提醒天数
     */
    private Integer remindDays;
    /**
     * 是否已提醒
     */
    private Boolean remindStatus;
    /**
     * 是否为关键期限（逾期将丧失实体权利）
     */
    private Boolean critical;
    /**
     * 状态：1-待办 2-已完成 3-已取消
     */
    private Integer status;
    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

}
