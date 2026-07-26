package cn.iocoder.yudao.module.law.controller.admin.expense.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Schema(description = "管理后台 - 报销单分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawExpensePageReqVO extends PageParam {

    @Schema(description = "报销单号", example = "BX20260726000001")
    private String expenseNo;

    @Schema(description = "报销事由", example = "差旅费")
    private String title;

    @Schema(description = "申请人用户编号", example = "1024")
    private Long applyUserId;

    @Schema(description = "审批状态", example = "1")
    private Integer status;

    @Schema(description = "是否已付款", example = "false")
    private Boolean paid;

    @Schema(description = "关联案件编号", example = "666")
    private Long caseId;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "申请日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate[] applyDate;

}
