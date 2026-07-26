package cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用章申请分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawSealApplyPageReqVO extends PageParam {

    @Schema(description = "申请单号", example = "YZ20260726000001")
    private String applyNo;

    @Schema(description = "文件名称", example = "法律服务合同")
    private String fileName;

    @Schema(description = "印章编号", example = "1")
    private Long sealId;

    @Schema(description = "用章方式", example = "1")
    private Integer useType;

    @Schema(description = "审批状态", example = "1")
    private Integer status;

    @Schema(description = "用印状态", example = "0")
    private Integer useStatus;

    @Schema(description = "申请人用户编号", example = "1024")
    private Long applyUserId;

    @Schema(description = "关联案件编号", example = "666")
    private Long caseId;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "申请时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] applyTime;

}
