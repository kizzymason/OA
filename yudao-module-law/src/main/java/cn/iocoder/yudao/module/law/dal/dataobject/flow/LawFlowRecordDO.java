package cn.iocoder.yudao.module.law.dal.dataobject.flow;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 审批流转记录 DO
 *
 * 完整记录流程的每一次动作，用于审批轨迹可视化与合规留痕，仅追加不修改。
 *
 * @author 芋道源码
 */
@TableName("law_flow_record")
@KeySequence("law_flow_record_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFlowRecordDO extends TenantBaseDO {

    /**
     * 记录编号
     */
    @TableId
    private Long id;
    /**
     * 流程实例编号
     */
    private Long instanceId;
    /**
     * 任务编号，可能为空（发起、撤回等实例级动作）
     */
    private Long taskId;
    /**
     * 节点名称
     */
    private String nodeName;
    /**
     * 操作人用户编号
     */
    private Long operateUserId;
    /**
     * 操作人姓名（快照，避免人员离职后无法展示）
     */
    private String operateUserName;
    /**
     * 动作：1-发起 2-同意 3-驳回 4-撤回 5-转办 6-加签 7-抄送 8-自动通过 9-超时处理
     */
    private Integer operateType;
    /**
     * 动作说明，例如"同意（金额在授权范围内）"
     */
    private String operateName;
    /**
     * 审批意见
     */
    private String opinion;

}
