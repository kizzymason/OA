package cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.cases.LawScheduleTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 案件日程新增/修改 Request VO")
@Data
public class LawCaseScheduleSaveReqVO {

    @Schema(description = "日程编号", example = "1024")
    private Long id;

    @Schema(description = "案件编号", example = "666")
    private Long caseId;

    @Schema(description = "日程类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "日程类型不能为空")
    @InEnum(LawScheduleTypeEnum.class)
    private Integer scheduleType;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "第一次开庭")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "内容说明")
    private String content;

    @Schema(description = "地点", example = "北京市朝阳区人民法院第五法庭")
    private String location;

    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "开始时间不能为空")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime startTime;

    @Schema(description = "结束时间/截止时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime endTime;

    @Schema(description = "负责人用户编号", example = "1024")
    private Long ownerUserId;

    @Schema(description = "参与人用户编号，多个以逗号分隔")
    private String participantUserIds;

    @Schema(description = "提前提醒天数", example = "3")
    private Integer remindDays;

    @Schema(description = "是否关键期限", example = "true")
    private Boolean critical;

    @Schema(description = "状态：1-待办 2-已完成 3-已取消", example = "1")
    private Integer status;

}
