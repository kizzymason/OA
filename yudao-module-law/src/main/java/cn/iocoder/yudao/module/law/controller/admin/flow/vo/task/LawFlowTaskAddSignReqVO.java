package cn.iocoder.yudao.module.law.controller.admin.flow.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 审批任务加签 Request VO")
@Data
public class LawFlowTaskAddSignReqVO {

    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "任务编号不能为空")
    private Long id;

    @Schema(description = "加签人用户编号数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "加签人不能为空")
    private List<Long> userIds;

    @Schema(description = "加签说明", example = "需财务负责人一并确认")
    private String opinion;

}
