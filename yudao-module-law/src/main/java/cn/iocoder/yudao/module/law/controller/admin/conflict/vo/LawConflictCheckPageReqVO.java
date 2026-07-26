package cn.iocoder.yudao.module.law.controller.admin.conflict.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 利益冲突审查单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawConflictCheckPageReqVO extends PageParam {

    @Schema(description = "案件名称", example = "民间借贷")
    private String caseName;

    @Schema(description = "审查单号", example = "LC-2026-0001")
    private String checkNo;

    @Schema(description = "审批状态", example = "1")
    private Integer status;

    @Schema(description = "审查结论", example = "1")
    private Integer checkResult;

    @Schema(description = "风险等级", example = "4")
    private Integer riskLevel;

    @Schema(description = "申请人用户编号", example = "1024")
    private Long applyUserId;

    @Schema(description = "拟主办律师用户编号", example = "1024")
    private Long leaderUserId;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "申请时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] applyTime;

}
