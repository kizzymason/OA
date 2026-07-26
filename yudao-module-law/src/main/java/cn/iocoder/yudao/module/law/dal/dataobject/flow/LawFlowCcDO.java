package cn.iocoder.yudao.module.law.dal.dataobject.flow;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 审批抄送 DO
 *
 * @author 芋道源码
 */
@TableName("law_flow_cc")
@KeySequence("law_flow_cc_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFlowCcDO extends TenantBaseDO {

    /**
     * 抄送编号
     */
    @TableId
    private Long id;
    /**
     * 流程实例编号
     */
    private Long instanceId;
    /**
     * 节点编号
     */
    private Long nodeId;
    /**
     * 被抄送人用户编号
     */
    private Long userId;
    /**
     * 是否已读
     */
    private Boolean readStatus;
    /**
     * 阅读时间
     */
    private LocalDateTime readTime;

}
