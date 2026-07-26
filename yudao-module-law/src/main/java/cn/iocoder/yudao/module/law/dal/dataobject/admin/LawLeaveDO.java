package cn.iocoder.yudao.module.law.dal.dataobject.admin;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 请假申请 DO
 *
 * @author 芋道源码
 */
@TableName("law_leave")
@KeySequence("law_leave_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawLeaveDO extends LawOfficeBaseDO {

    /**
     * 请假编号
     */
    @TableId
    private Long id;
    /**
     * 单号
     */
    private String leaveNo;
    /**
     * 申请人用户编号
     */
    private Long applyUserId;
    /**
     * 申请人部门编号
     */
    private Long applyDeptId;
    /**
     * 请假类型，对应字典 law_leave_type：事假/病假/年假/婚假/产假/调休 等
     */
    private Integer leaveType;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 请假天数
     */
    private BigDecimal days;
    /**
     * 请假事由
     */
    private String reason;
    /**
     * 工作交接人用户编号
     *
     * 律师请假期间在办案件须有人接手，避免开庭、举证期限漏办
     */
    private Long handoverUserId;
    /**
     * 交接事项说明
     */
    private String handoverContent;
    /**
     * 请假期间的在办案件数（提交时快照，供审批人判断风险）
     */
    private Integer runningCaseCount;
    /**
     * 审批状态
     *
     * 枚举 {@link LawAuditStatusEnum}
     */
    private Integer status;
    /**
     * 流程实例编号
     */
    private Long flowInstanceId;
    /**
     * 附件 URL
     */
    private String attachments;

}
