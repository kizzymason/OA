package cn.iocoder.yudao.module.law.controller.admin.doc.vo.file;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 卷宗文档新增/修改 Request VO")
@Data
public class LawDocFileSaveReqVO {

    @Schema(description = "文档编号", example = "1024")
    private Long id;

    @Schema(description = "所属目录编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @NotNull(message = "所属目录不能为空")
    private Long folderId;

    @Schema(description = "归属类型", example = "1")
    private Integer bizType;

    @Schema(description = "归属业务编号", example = "666")
    private Long bizId;

    @Schema(description = "文档名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "民事起诉状.docx")
    @NotEmpty(message = "文档名称不能为空")
    private String name;

    @Schema(description = "文档类型", example = "1")
    private Integer docType;

    @Schema(description = "文件后缀", example = "docx")
    private String suffix;

    @Schema(description = "文件大小（字节）", example = "102400")
    private Long size;

    @Schema(description = "文件访问 URL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "文件 URL 不能为空")
    private String url;

    @Schema(description = "文件 MD5")
    private String fileHash;

    @Schema(description = "密级", example = "2")
    private Integer secretLevel;

    @Schema(description = "标签，多个以逗号分隔", example = "证据,一审")
    private String tags;

    @Schema(description = "版本说明")
    private String changeLog;

    @Schema(description = "备注/摘要")
    private String remark;

}
