package cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 审批流程定义新增/修改 Request VO")
@Data
public class LawFlowDefinitionSaveReqVO {

    @Schema(description = "流程编号", example = "1024")
    private Long id;

    @Schema(description = "流程标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "expense_normal")
    @NotEmpty(message = "流程标识不能为空")
    private String code;

    @Schema(description = "流程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "费用报销审批流程（标准）")
    @NotEmpty(message = "流程名称不能为空")
    private String name;

    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "20")
    @NotNull(message = "业务类型不能为空")
    @InEnum(LawFlowBizTypeEnum.class)
    private Integer bizType;

    @Schema(description = "适用分所编号数组，为空表示全所通用")
    private List<Long> officeIds;

    @Schema(description = "匹配优先级，越小越优先", example = "10")
    private Integer priority;

    @Schema(description = "流程说明")
    private String description;

    @Schema(description = "是否允许撤回", example = "true")
    private Boolean allowWithdraw;

    @Schema(description = "是否允许加签", example = "true")
    private Boolean allowAddSign;

    @Schema(description = "是否允许转办", example = "true")
    private Boolean allowTransfer;

    @Schema(description = "驳回处理方式：1-回到发起人 2-回到上一节点", example = "1")
    private Integer rejectHandleType;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "审批节点列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "审批节点不能为空")
    @Valid
    private List<LawFlowNodeSaveReqVO> nodes;

}
