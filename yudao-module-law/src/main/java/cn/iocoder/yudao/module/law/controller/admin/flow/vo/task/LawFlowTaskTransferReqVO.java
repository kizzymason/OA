package cn.iocoder.yudao.module.law.controller.admin.flow.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 审批任务转办 Request VO")
@Data
public class LawFlowTaskTransferReqVO {

    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "任务编号不能为空")
    private Long id;

    @Schema(description = "接收人用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2048")
    @NotNull(message = "接收人不能为空")
    private Long targetUserId;

    @Schema(description = "转办说明", example = "本人出差，委托王五代为审批")
    private String opinion;

}
