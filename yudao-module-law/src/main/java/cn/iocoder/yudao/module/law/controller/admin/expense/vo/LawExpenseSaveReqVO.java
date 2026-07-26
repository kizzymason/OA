package cn.iocoder.yudao.module.law.controller.admin.expense.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 报销单新增/修改 Request VO")
@Data
public class LawExpenseSaveReqVO {

    @Schema(description = "报销单编号", example = "1024")
    private Long id;

    @Schema(description = "报销事由", requiredMode = Schema.RequiredMode.REQUIRED, example = "上海出差差旅费报销")
    @NotEmpty(message = "报销事由不能为空")
    private String title;

    @Schema(description = "申请日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "申请日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate applyDate;

    @Schema(description = "关联案件编号", example = "666")
    private Long caseId;

    @Schema(description = "关联客户编号", example = "512")
    private Long clientId;

    @Schema(description = "是否可向客户转嫁（代垫费用）", example = "false")
    private Boolean chargeToClient;

    @Schema(description = "报销总金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "3200.00")
    @NotNull(message = "报销总金额不能为空")
    private BigDecimal totalAmount;

    @Schema(description = "收款账户名")
    private String payeeName;

    @Schema(description = "收款账号")
    private String payeeAccount;

    @Schema(description = "开户行")
    private String payeeBank;

    @Schema(description = "附件 URL，多个以逗号分隔")
    private String attachments;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "报销明细列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "请至少录入一条报销明细")
    @Valid
    private List<LawExpenseItemSaveReqVO> items;

}
