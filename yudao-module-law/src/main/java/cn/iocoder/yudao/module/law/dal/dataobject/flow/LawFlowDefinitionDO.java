package cn.iocoder.yudao.module.law.dal.dataobject.flow;

import cn.iocoder.yudao.framework.mybatis.core.type.LongListTypeHandler;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.util.List;

/**
 * 审批流程定义 DO
 *
 * "流程审批标准化可自定义"的核心：律所可为同一业务类型（如报销）配置多套流程，
 * 分别适用于不同分所、不同金额区间，运行时按优先级 + 条件自动匹配。
 *
 * @author 芋道源码
 */
@TableName(value = "law_flow_definition", autoResultMap = true)
@KeySequence("law_flow_definition_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFlowDefinitionDO extends TenantBaseDO {

    /**
     * 流程定义编号
     */
    @TableId
    private Long id;
    /**
     * 流程标识，租户内唯一，例如 expense_normal
     */
    private String code;
    /**
     * 流程名称，例如"费用报销审批流程（标准）"
     */
    private String name;
    /**
     * 业务类型
     *
     * 枚举 {@link LawFlowBizTypeEnum}
     */
    private Integer bizType;
    /**
     * 适用分所编号数组
     *
     * 为空表示全所通用；否则仅发起人所属分所在此列表中时才匹配该流程。
     * 这使得"分所相对独立"——各分所可拥有自己的审批链路。
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> officeIds;
    /**
     * 匹配优先级，值越小越优先
     *
     * 用于同一业务类型下多套流程的匹配顺序，例如"上海分所专用流程"优先于"全所通用流程"。
     */
    private Integer priority;
    /**
     * 表单/流程说明
     */
    private String description;
    /**
     * 是否允许发起人撤回
     */
    private Boolean allowWithdraw;
    /**
     * 是否允许审批人加签
     */
    private Boolean allowAddSign;
    /**
     * 是否允许审批人转办
     */
    private Boolean allowTransfer;
    /**
     * 驳回后的处理方式：1-回到发起人重新提交；2-回到上一节点
     */
    private Integer rejectHandleType;
    /**
     * 状态
     *
     * 枚举 {@link cn.iocoder.yudao.framework.common.enums.CommonStatusEnum}
     */
    private Integer status;
    /**
     * 版本号，每次修改节点自增，历史实例保留旧版本快照
     */
    private Integer version;

}
