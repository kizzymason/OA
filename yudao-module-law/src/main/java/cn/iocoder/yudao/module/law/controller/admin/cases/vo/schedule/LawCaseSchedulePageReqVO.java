package cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 案件日程分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawCaseSchedulePageReqVO extends PageParam {

    @Schema(description = "标题", example = "开庭")
    private String title;

    @Schema(description = "案件编号", example = "666")
    private Long caseId;

    @Schema(description = "日程类型", example = "1")
    private Integer scheduleType;

    @Schema(description = "负责人用户编号", example = "1024")
    private Long ownerUserId;

    @Schema(description = "状态：1-待办 2-已完成 3-已取消", example = "1")
    private Integer status;

    @Schema(description = "是否关键期限", example = "true")
    private Boolean critical;

    @Schema(description = "开始时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] startTime;

}
