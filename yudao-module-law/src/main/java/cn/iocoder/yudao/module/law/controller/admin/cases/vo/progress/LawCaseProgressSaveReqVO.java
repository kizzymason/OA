package cn.iocoder.yudao.module.law.controller.admin.cases.vo.progress;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 办案进展新增/修改 Request VO")
@Data
public class LawCaseProgressSaveReqVO {

    @Schema(description = "进展编号", example = "1024")
    private Long id;

    @Schema(description = "案件编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "666")
    @NotNull(message = "案件编号不能为空")
    private Long caseId;

    @Schema(description = "进展类型：1-办案进展 2-团队讨论", example = "1")
    private Integer progressType;

    @Schema(description = "进展节点", example = "已开庭")
    private String node;

    @Schema(description = "进展内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "进展内容不能为空")
    private String content;

    @Schema(description = "发生时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime happenTime;

    @Schema(description = "附件 URL，多个以逗号分隔")
    private String attachments;

    @Schema(description = "@ 提醒的用户编号，多个以逗号分隔")
    private String mentionUserIds;

    @Schema(description = "父级进展编号（回复）", example = "1023")
    private Long parentId;

    @Schema(description = "是否对客户可见", example = "false")
    private Boolean clientVisible;

}
