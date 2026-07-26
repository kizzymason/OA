package cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 执行盖章 Request VO")
@Data
public class LawSealStampReqVO {

    @Schema(description = "用章申请编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "用章申请编号不能为空")
    private Long applyId;

    @Schema(description = "申请附件编号（在线盖章时指定具体文件）", example = "2048")
    private Long fileId;

    @Schema(description = "盖章后文件 URL（在线盖章由前端合成后回传，现场用印可留空）")
    private String sealedFileUrl;

    @Schema(description = "本次用章份数", example = "1")
    private Integer copies;

    @Schema(description = "监督人用户编号", example = "1025")
    private Long supervisorUserId;

    @Schema(description = "用印现场照片 URL，多个以逗号分隔")
    private String photos;

    @Schema(description = "备注")
    private String remark;

}
