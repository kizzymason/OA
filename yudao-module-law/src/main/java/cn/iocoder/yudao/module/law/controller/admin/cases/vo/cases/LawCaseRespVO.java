package cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseMemberDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 案件 Response VO")
@Data
@ExcelIgnoreUnannotated
public class LawCaseRespVO {

    @Schema(description = "案件编号", example = "1024")
    private Long id;

    @Schema(description = "案件流水号", example = "SH-2026-0001")
    @ExcelProperty("案件流水号")
    private String caseNo;

    @Schema(description = "案件名称", example = "张三诉李四民间借贷纠纷")
    @ExcelProperty("案件名称")
    private String name;

    @Schema(description = "客户编号", example = "512")
    private Long clientId;

    @Schema(description = "客户名称", example = "张三")
    @ExcelProperty("客户")
    private String clientName;

    @Schema(description = "案件类型", example = "1")
    private Integer caseType;

    @Schema(description = "案由", example = "民间借贷纠纷")
    @ExcelProperty("案由")
    private String cause;

    @Schema(description = "诉讼阶段", example = "一审")
    @ExcelProperty("诉讼阶段")
    private String stage;

    @Schema(description = "法院/仲裁机构名称")
    @ExcelProperty("受理机构")
    private String courtName;

    @Schema(description = "法院案号")
    @ExcelProperty("法院案号")
    private String courtCaseNo;

    @Schema(description = "承办法官")
    private String judgeName;

    @Schema(description = "主办律师用户编号", example = "1024")
    private Long leaderUserId;

    @Schema(description = "主办律师姓名", example = "王律师")
    @ExcelProperty("主办律师")
    private String leaderUserName;

    @Schema(description = "案源律师用户编号", example = "1024")
    private Long sourceUserId;

    @Schema(description = "案源律师姓名")
    private String sourceUserName;

    @Schema(description = "案源来源", example = "1")
    private Integer sourceType;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "分所名称", example = "上海分所")
    @ExcelProperty("所属分所")
    private String officeName;

    @Schema(description = "标的额")
    @ExcelProperty("标的额")
    private BigDecimal targetAmount;

    @Schema(description = "收费方式", example = "1")
    private Integer chargeType;

    @Schema(description = "合同约定律师费")
    @ExcelProperty("合同金额")
    private BigDecimal contractAmount;

    @Schema(description = "已收律师费")
    @ExcelProperty("已收金额")
    private BigDecimal receivedAmount;

    @Schema(description = "风险代理比例（%）")
    private BigDecimal riskRatio;

    @Schema(description = "计时单价")
    private BigDecimal hourlyRate;

    @Schema(description = "委托日期")
    @ExcelProperty("委托日期")
    private LocalDate entrustDate;

    @Schema(description = "委托合同编号")
    private String contractNo;

    @Schema(description = "立案日期")
    private LocalDate filingDate;

    @Schema(description = "结案日期")
    private LocalDate closeDate;

    @Schema(description = "结案方式")
    private String closeType;

    @Schema(description = "结案结果说明")
    private String closeResult;

    @Schema(description = "案件状态", example = "4")
    private Integer status;

    @Schema(description = "利冲审查单编号", example = "88")
    private Long conflictCheckId;

    @Schema(description = "利冲审查结论", example = "1")
    private Integer conflictResult;

    @Schema(description = "立案审批流程实例编号")
    private Long flowInstanceId;

    @Schema(description = "保密等级", example = "2")
    private Integer secretLevel;

    @Schema(description = "是否重大疑难案件")
    private Boolean important;

    @Schema(description = "最后进展时间")
    private LocalDateTime lastProgressTime;

    @Schema(description = "归档号")
    private String archiveNo;

    @Schema(description = "归档时间")
    private LocalDateTime archiveTime;

    @Schema(description = "案件简介")
    private String description;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "当事人列表")
    private List<LawCasePartyDO> parties;

    @Schema(description = "办案团队成员列表")
    private List<LawCaseMemberDO> members;

    @Schema(description = "团队成员姓名列表")
    private List<String> memberNames;

}
