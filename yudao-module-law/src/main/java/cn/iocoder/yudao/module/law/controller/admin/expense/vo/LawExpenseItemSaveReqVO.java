package cn.iocoder.yudao.module.law.controller.admin.expense.vo;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.expense.LawExpenseTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 报销明细新增/修改 Request VO")
@Data
public class LawExpenseItemSaveReqVO {

    @Schema(description = "明细编号", example = "1024")
    private Long id;

    @Schema(description = "费用类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "费用类型不能为空")
    @InEnum(LawExpenseTypeEnum.class)
    private Integer expenseType;

    @Schema(description = "会计科目编号", example = "6601")
    private Long subjectId;

    @Schema(description = "费用发生日期", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "费用发生日期不能为空")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate expenseDate;

    @Schema(description = "费用说明", example = "北京-上海往返高铁")
    private String description;

    @Schema(description = "金额", requiredMode = Schema.RequiredMode.REQUIRED, example = "1200.00")
    @NotNull(message = "金额不能为空")
    private BigDecimal amount;

    @Schema(description = "税额", example = "0")
    private BigDecimal taxAmount;

    @Schema(description = "发票号码")
    private String invoiceNo;

    @Schema(description = "发票张数", example = "2")
    private Integer invoiceCount;

    @Schema(description = "票据附件 URL")
    private String attachments;

    @Schema(description = "备注")
    private String remark;

}
