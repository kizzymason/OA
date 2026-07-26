package cn.iocoder.yudao.module.law.controller.admin.doc.vo.folder;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 卷宗目录新增/修改 Request VO")
@Data
public class LawDocFolderSaveReqVO {

    @Schema(description = "目录编号", example = "1024")
    private Long id;

    @Schema(description = "上级目录编号，根目录填 0", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "上级目录不能为空")
    private Long parentId;

    @Schema(description = "目录名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "证据材料")
    @NotEmpty(message = "目录名称不能为空")
    private String name;

    @Schema(description = "归属类型：1-案件卷宗 2-客户档案 3-公共文档 4-个人文档", example = "1")
    private Integer bizType;

    @Schema(description = "归属业务编号", example = "666")
    private Long bizId;

    @Schema(description = "密级", example = "2")
    private Integer secretLevel;

    @Schema(description = "排序", example = "1")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

}
