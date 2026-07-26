package cn.iocoder.yudao.module.law.controller.admin.cases.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 案件任务新增/修改 Request VO")
@Data
public class LawCaseTaskSaveReqVO {

    @Schema(description = "任务编号", example = "1024")
    private Long id;

    @Schema(description = "案件编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "666")
    @NotNull(message = "案件编号不能为空")
    private Long caseId;

    @Schema(description = "任务标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "起草起诉状")
    @NotEmpty(message = "任务标题不能为空")
    private String title;

    @Schema(description = "任务内容")
    private String content;

    @Schema(description = "负责人用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "负责人不能为空")
    private Long assigneeUserId;

    @Schema(description = "优先级：1-低 2-中 3-高 4-紧急", example = "2")
    private Integer priority;

    @Schema(description = "计划完成时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime planEndTime;

    @Schema(description = "任务状态", example = "1")
    private Integer status;

    @Schema(description = "完成说明")
    private String result;

    @Schema(description = "附件 URL")
    private String attachments;

}
