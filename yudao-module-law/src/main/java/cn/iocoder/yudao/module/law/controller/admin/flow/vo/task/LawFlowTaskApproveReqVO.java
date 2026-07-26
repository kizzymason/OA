package cn.iocoder.yudao.module.law.controller.admin.flow.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 审批任务处理 Request VO")
@Data
public class LawFlowTaskApproveReqVO {

    @Schema(description = "任务编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "任务编号不能为空")
    private Long id;

    @Schema(description = "审批意见", example = "同意，费用在预算范围内")
    private String opinion;

    @Schema(description = "附件 URL，多个以逗号分隔")
    private String attachments;

    @Schema(description = "电子签名图片 URL")
    private String signatureUrl;

}
