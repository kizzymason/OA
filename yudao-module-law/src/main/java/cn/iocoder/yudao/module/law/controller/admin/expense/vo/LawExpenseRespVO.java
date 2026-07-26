package cn.iocoder.yudao.module.law.controller.admin.expense.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseItemDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 报销单 Response VO")
@Data
@ExcelIgnoreUnannotated
public class LawExpenseRespVO {

    @Schema(description = "报销单编号", example = "1024")
    private Long id;

    @Schema(description = "报销单号")
    @ExcelProperty("报销单号")
    private String expenseNo;

    @Schema(description = "报销事由")
    @ExcelProperty("报销事由")
    private String title;

    @Schema(description = "申请人用户编号", example = "1024")
    private Long applyUserId;

    @Schema(description = "申请人姓名")
    @ExcelProperty("申请人")
    private String applyUserName;

    @Schema(description = "申请人部门编号")
    private Long applyDeptId;

    @Schema(description = "申请日期")
    @ExcelProperty("申请日期")
    private LocalDate applyDate;

    @Schema(description = "关联案件编号", example = "666")
    private Long caseId;

    @Schema(description = "关联案件名称")
    @ExcelProperty("关联案件")
    private String caseName;

    @Schema(description = "关联客户编号")
    private Long clientId;

    @Schema(description = "是否可向客户转嫁")
    private Boolean chargeToClient;

    @Schema(description = "报销总金额")
    @ExcelProperty("报销金额")
    private BigDecimal totalAmount;

    @Schema(description = "核定金额")
    private BigDecimal approvedAmount;

    @Schema(description = "收款账户名")
    private String payeeName;

    @Schema(description = "收款账号")
    private String payeeAccount;

    @Schema(description = "开户行")
    private String payeeBank;

    @Schema(description = "审批状态", example = "1")
    private Integer status;

    @Schema(description = "当前审批节点")
    private String currentNodeName;

    @Schema(description = "流程实例编号")
    private Long flowInstanceId;

    @Schema(description = "是否已付款")
    private Boolean paid;

    @Schema(description = "付款时间")
    private LocalDateTime payTime;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "分所名称")
    @ExcelProperty("所属分所")
    private String officeName;

    @Schema(description = "附件 URL")
    private String attachments;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "报销明细列表")
    private List<LawExpenseItemDO> items;

}
