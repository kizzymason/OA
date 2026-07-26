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
 * 出差申请 DO
 *
 * @author 芋道源码
 */
@TableName("law_travel")
@KeySequence("law_travel_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawTravelDO extends LawOfficeBaseDO {

    /**
     * 出差编号
     */
    @TableId
    private Long id;
    /**
     * 单号
     */
    private String travelNo;
    /**
     * 申请人用户编号
     */
    private Long applyUserId;
    /**
     * 申请人部门编号
     */
    private Long applyDeptId;
    /**
     * 出发地
     */
    private String departure;
    /**
     * 目的地
     */
    private String destination;
    /**
     * 交通工具：1-飞机 2-高铁 3-火车 4-汽车 5-自驾 6-其他
     */
    private Integer transport;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 出差天数
     */
    private BigDecimal days;
    /**
     * 出差事由
     */
    private String reason;
    /**
     * 关联案件编号
     */
    private Long caseId;
    /**
     * 同行人员用户编号（多个以逗号分隔）
     */
    private String companionUserIds;
    /**
     * 预算金额
     */
    private BigDecimal budgetAmount;
    /**
     * 实际报销金额（关联报销单后回写）
     */
    private BigDecimal actualAmount;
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
     * 备注
     */
    private String remark;

}
