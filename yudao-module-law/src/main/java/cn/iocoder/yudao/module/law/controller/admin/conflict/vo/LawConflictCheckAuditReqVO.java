package cn.iocoder.yudao.module.law.controller.admin.conflict.vo;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictResultEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 利益冲突审查结论 Request VO")
@Data
public class LawConflictCheckAuditReqVO {

    @Schema(description = "审查单编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "审查单编号不能为空")
    private Long id;

    @Schema(description = "审查结论", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "审查结论不能为空")
    @InEnum(LawConflictResultEnum.class)
    private Integer checkResult;

    @Schema(description = "审批意见/豁免理由", example = "对方当事人虽为本所老客户，但业务领域不同，已取得双方书面同意")
    private String conclusion;

    @Schema(description = "隔离措施说明", example = "本案团队与原团队物理隔离，卷宗权限单独授权")
    private String isolationMeasure;

    @Schema(description = "当事人书面同意函 URL")
    private String consentFileUrl;

}
