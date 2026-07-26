package cn.iocoder.yudao.module.law.dal.dataobject.cases;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseTaskStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 案件任务 DO
 *
 * @author 芋道源码
 */
@TableName("law_case_task")
@KeySequence("law_case_task_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawCaseTaskDO extends LawOfficeBaseDO {

    /**
     * 任务编号
     */
    @TableId
    private Long id;
    /**
     * 案件编号
     */
    private Long caseId;
    /**
     * 任务标题
     */
    private String title;
    /**
     * 任务内容
     */
    private String content;
    /**
     * 负责人用户编号
     */
    private Long assigneeUserId;
    /**
     * 指派人用户编号
     */
    private Long assignerUserId;
    /**
     * 优先级：1-低 2-中 3-高 4-紧急
     */
    private Integer priority;
    /**
     * 计划完成时间
     */
    private LocalDateTime planEndTime;
    /**
     * 实际完成时间
     */
    private LocalDateTime finishTime;
    /**
     * 任务状态
     *
     * 枚举 {@link LawCaseTaskStatusEnum}
     */
    private Integer status;
    /**
     * 完成说明
     */
    private String result;
    /**
     * 附件 URL（多个以逗号分隔）
     */
    private String attachments;

}
