package cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "管理后台 - 案件结案 Request VO")
@Data
public class LawCaseCloseReqVO {

    @Schema(description = "案件编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "案件编号不能为空")
    private Long id;

    @Schema(description = "结案日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "结案日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate closeDate;

    @Schema(description = "结案方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "判决")
    @NotEmpty(message = "结案方式不能为空")
    private String closeType;

    @Schema(description = "结案结果说明", example = "一审判决支持我方全部诉请")
    private String closeResult;

}
