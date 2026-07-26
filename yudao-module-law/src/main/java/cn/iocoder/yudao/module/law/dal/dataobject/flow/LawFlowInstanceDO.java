package cn.iocoder.yudao.module.law.dal.dataobject.flow;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 审批流程实例 DO
 *
 * 一张业务单据（报销单 / 用章申请 / 请假单 ...）提交审批后，生成一条流程实例。
 *
 * @author 芋道源码
 */
@TableName("law_flow_instance")
@KeySequence("law_flow_instance_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFlowInstanceDO extends LawOfficeBaseDO {

    /**
     * 流程实例编号
     */
    @TableId
    private Long id;
    /**
     * 流程定义编号
     *
     * 关联 {@link LawFlowDefinitionDO#getId()}
     */
    private Long definitionId;
    /**
     * 流程定义名称（冗余，避免流程定义修改后历史记录展示错乱）
     */
    private String definitionName;
    /**
     * 流程定义版本（快照）
     */
    private Integer definitionVersion;
    /**
     * 业务类型
     *
     * 枚举 {@link LawFlowBizTypeEnum}
     */
    private Integer bizType;
    /**
     * 业务单据编号
     */
    private Long bizId;
    /**
     * 业务单据标题，用于待办列表展示，例如"张三的差旅费报销 ¥3,200"
     */
    private String bizTitle;
    /**
     * 业务金额，用于金额区间条件路由与统计
     */
    private BigDecimal amount;
    /**
     * 发起人用户编号
     */
    private Long startUserId;
    /**
     * 发起人所属部门编号
     */
    private Long startDeptId;
    /**
     * 当前节点编号
     *
     * 关联 {@link LawFlowNodeDO#getId()}；流程结束后为空
     */
    private Long currentNodeId;
    /**
     * 当前节点名称
     */
    private String currentNodeName;
    /**
     * 当前节点顺序
     */
    private Integer currentNodeSort;
    /**
     * 审批状态
     *
     * 枚举 {@link LawAuditStatusEnum}
     */
    private Integer status;
    /**
     * 流程变量（JSON 字符串）
     *
     * 供条件表达式求值使用，例如 {"amount":3200,"days":3,"sealType":1}
     */
    private String variables;
    /**
     * 结束原因（驳回意见 / 撤销原因）
     */
    private String reason;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;

}
