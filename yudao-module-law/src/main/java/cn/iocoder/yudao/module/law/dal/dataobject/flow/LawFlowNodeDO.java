package cn.iocoder.yudao.module.law.dal.dataobject.flow;

import cn.iocoder.yudao.framework.mybatis.core.type.LongListTypeHandler;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowApproverTypeEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowConditionTypeEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowNodeTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 审批流程节点 DO
 *
 * 一个流程定义由若干节点按 sort 顺序串联，每个节点可配置：
 * 审批人来源、多人审批规则（会签/或签/依次）、执行条件（金额区间/表达式）、超时处理。
 *
 * @author 芋道源码
 */
@TableName(value = "law_flow_node", autoResultMap = true)
@KeySequence("law_flow_node_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFlowNodeDO extends TenantBaseDO {

    /**
     * 节点编号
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
     * 节点名称，例如"部门负责人审批""分所主任审批"
     */
    private String name;
    /**
     * 节点顺序，从 1 开始
     */
    private Integer sort;
    /**
     * 节点类型（多人审批规则）
     *
     * 枚举 {@link LawFlowNodeTypeEnum}
     */
    private Integer nodeType;
    /**
     * 审批人类型
     *
     * 枚举 {@link LawFlowApproverTypeEnum}
     */
    private Integer approverType;
    /**
     * 审批人编号数组
     *
     * 含义随 {@link #approverType} 变化：指定用户时为用户编号；指定角色时为角色编号；指定岗位时为岗位编号。
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> approverIds;
    /**
     * 条件类型
     *
     * 枚举 {@link LawFlowConditionTypeEnum}
     */
    private Integer conditionType;
    /**
     * 金额下限（含），条件类型为金额区间时生效
     */
    private BigDecimal amountMin;
    /**
     * 金额上限（不含），条件类型为金额区间时生效；为空表示无上限
     */
    private BigDecimal amountMax;
    /**
     * 条件表达式（Spring EL），条件类型为表达式时生效
     *
     * 可引用流程变量，例如：#amount &gt; 10000 and #urgent == true
     */
    private String conditionExpression;
    /**
     * 审批人为空时的处理方式：1-自动通过；2-转交给上级节点审批人；3-流程报错中止
     */
    private Integer emptyHandleType;
    /**
     * 超时时间（小时），为空表示不限制
     */
    private Integer timeoutHours;
    /**
     * 超时处理方式：1-仅提醒；2-自动通过；3-自动转交上级
     */
    private Integer timeoutHandleType;
    /**
     * 是否允许驳回
     */
    private Boolean allowReject;
    /**
     * 备注
     */
    private String remark;

}
