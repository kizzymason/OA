package cn.iocoder.yudao.module.law.dal.dataobject.flow;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowTaskResultEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 审批任务 DO
 *
 * 流程实例流转到某个节点时，为该节点解析出的每一位审批人生成一条待办任务。
 *
 * <p>该表刻意不做分所隔离：总所主任需要审批各分所上报的单据，
 * 若按分所过滤，跨分所的上报审批将无法进行。任务的可见性由 assignee_user_id 保证。
 *
 * @author 芋道源码
 */
@TableName("law_flow_task")
@KeySequence("law_flow_task_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFlowTaskDO extends TenantBaseDO {

    /**
     * 任务编号
     */
    @TableId
    private Long id;
    /**
     * 流程实例编号
     *
     * 关联 {@link LawFlowInstanceDO#getId()}
     */
    private Long instanceId;
    /**
     * 节点编号
     *
     * 关联 {@link LawFlowNodeDO#getId()}
     */
    private Long nodeId;
    /**
     * 节点名称（快照）
     */
    private String nodeName;
    /**
     * 节点顺序（快照）
     */
    private Integer nodeSort;
    /**
     * 审批人用户编号
     */
    private Long assigneeUserId;
    /**
     * 审批结果
     *
     * 枚举 {@link LawFlowTaskResultEnum}
     */
    private Integer result;
    /**
     * 审批意见
     */
    private String opinion;
    /**
     * 审批附件 URL（多个以逗号分隔）
     */
    private String attachments;
    /**
     * 电子签名图片 URL
     */
    private String signatureUrl;
    /**
     * 任务创建（送达）时间
     */
    private LocalDateTime createTimeReal;
    /**
     * 审批完成时间
     */
    private LocalDateTime endTime;
    /**
     * 超时时间点，到达后按节点配置的超时策略处理
     */
    private LocalDateTime timeoutTime;
    /**
     * 转办来源用户编号：由谁转办给我
     */
    private Long transferFromUserId;
    /**
     * 加签来源任务编号：由哪条任务加签产生
     */
    private Long addSignFromTaskId;
    /**
     * 依次审批时的序号，用于顺序控制
     */
    private Integer sequenceOrder;

}
