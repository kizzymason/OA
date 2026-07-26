package cn.iocoder.yudao.module.law.controller.admin.flow.vo.task;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.Collection;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 审批任务分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawFlowTaskPageReqVO extends PageParam {

    @Schema(description = "业务类型", example = "20")
    private Integer bizType;

    @Schema(description = "单据标题", example = "差旅费")
    private String bizTitle;

    /**
     * 由 Service 依据 bizType / bizTitle 先行筛选出的流程实例编号，供 Mapper 使用
     */
    @Schema(description = "流程实例编号数组（内部使用）", hidden = true)
    private Collection<Long> instanceIds;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
