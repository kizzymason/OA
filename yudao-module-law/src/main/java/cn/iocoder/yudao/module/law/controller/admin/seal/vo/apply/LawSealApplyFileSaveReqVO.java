package cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 用章申请附件 Request VO")
@Data
public class LawSealApplyFileSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "文件名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "法律服务合同.pdf")
    @NotEmpty(message = "文件名称不能为空")
    private String name;

    @Schema(description = "文件 URL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "文件 URL 不能为空")
    private String url;

    @Schema(description = "文件大小（字节）", example = "102400")
    private Long size;

    @Schema(description = "盖章页码", example = "3")
    private Integer sealPage;

    @Schema(description = "盖章位置 X（页面宽度百分比 0-100）", example = "70.5")
    private BigDecimal sealX;

    @Schema(description = "盖章位置 Y（页面高度百分比 0-100）", example = "85.0")
    private BigDecimal sealY;

    @Schema(description = "印章缩放比例（%）", example = "100")
    private Integer sealScale;

    @Schema(description = "是否骑缝章", example = "false")
    private Boolean acrossPage;

}
