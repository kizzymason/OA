package cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowApproverTypeEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowConditionTypeEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowNodeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - 审批流程节点新增/修改 Request VO")
@Data
public class LawFlowNodeSaveReqVO {

    @Schema(description = "节点编号", example = "1024")
    private Long id;

    @Schema(description = "节点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "分所主任审批")
    @NotEmpty(message = "节点名称不能为空")
    private String name;

    @Schema(description = "节点顺序", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "节点顺序不能为空")
    private Integer sort;

    @Schema(description = "节点类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "节点类型不能为空")
    @InEnum(LawFlowNodeTypeEnum.class)
    private Integer nodeType;

    @Schema(description = "审批人类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "5")
    @NotNull(message = "审批人类型不能为空")
    @InEnum(LawFlowApproverTypeEnum.class)
    private Integer approverType;

    @Schema(description = "审批人编号数组")
    private List<Long> approverIds;

    @Schema(description = "条件类型", example = "1")
    @InEnum(LawFlowConditionTypeEnum.class)
    private Integer conditionType;

    @Schema(description = "金额下限（含）", example = "5000")
    private BigDecimal amountMin;

    @Schema(description = "金额上限（不含）", example = "20000")
    private BigDecimal amountMax;

    @Schema(description = "条件表达式", example = "#amount > 10000")
    private String conditionExpression;

    @Schema(description = "审批人为空时的处理方式：1-自动通过 2-转上级 3-中止", example = "1")
    private Integer emptyHandleType;

    @Schema(description = "超时时间（小时）", example = "24")
    private Integer timeoutHours;

    @Schema(description = "超时处理方式：1-提醒 2-自动通过 3-转上级", example = "1")
    private Integer timeoutHandleType;

    @Schema(description = "是否允许驳回", example = "true")
    private Boolean allowReject;

    @Schema(description = "备注")
    private String remark;

}
