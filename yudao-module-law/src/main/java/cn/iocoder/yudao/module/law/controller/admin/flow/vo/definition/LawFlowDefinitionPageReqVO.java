package cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 审批流程定义分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawFlowDefinitionPageReqVO extends PageParam {

    @Schema(description = "流程名称", example = "费用报销审批流程")
    private String name;

    @Schema(description = "流程标识", example = "expense_normal")
    private String code;

    @Schema(description = "业务类型", example = "20")
    private Integer bizType;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
