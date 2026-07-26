package cn.iocoder.yudao.module.law.controller.admin.flow.vo.instance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 审批流程实例分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawFlowInstancePageReqVO extends PageParam {

    @Schema(description = "单据标题", example = "差旅费报销")
    private String bizTitle;

    @Schema(description = "业务类型", example = "20")
    private Integer bizType;

    @Schema(description = "审批状态", example = "1")
    private Integer status;

    @Schema(description = "发起人用户编号", example = "1024")
    private Long startUserId;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
