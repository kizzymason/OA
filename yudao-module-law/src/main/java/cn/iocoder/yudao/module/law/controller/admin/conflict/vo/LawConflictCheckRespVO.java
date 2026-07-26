package cn.iocoder.yudao.module.law.controller.admin.conflict.vo;

import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckItemDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 利益冲突审查单 Response VO")
@Data
public class LawConflictCheckRespVO {

    @Schema(description = "审查单编号", example = "1024")
    private Long id;

    @Schema(description = "审查单号", example = "LC-2026-0001")
    private String checkNo;

    @Schema(description = "拟承办案件名称", example = "张三诉李四民间借贷纠纷")
    private String caseName;

    @Schema(description = "案件类型", example = "1")
    private Integer caseType;

    @Schema(description = "案由", example = "民间借贷纠纷")
    private String cause;

    @Schema(description = "法院案号")
    private String courtCaseNo;

    @Schema(description = "客户编号", example = "512")
    private Long clientId;

    @Schema(description = "客户名称", example = "张三")
    private String clientName;

    @Schema(description = "拟主办律师用户编号", example = "1024")
    private Long leaderUserId;

    @Schema(description = "拟主办律师姓名", example = "王律师")
    private String leaderUserName;

    @Schema(description = "标的额")
    private BigDecimal targetAmount;

    @Schema(description = "案件简介")
    private String description;

    @Schema(description = "申请人用户编号", example = "1024")
    private Long applyUserId;

    @Schema(description = "申请人姓名", example = "张三")
    private String applyUserName;

    @Schema(description = "申请时间")
    private LocalDateTime applyTime;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "分所名称", example = "上海分所")
    private String officeName;

    @Schema(description = "最高风险等级", example = "4")
    private Integer riskLevel;

    @Schema(description = "风险等级名称", example = "禁止级")
    private String riskLevelName;

    @Schema(description = "处置建议")
    private String riskSuggestion;

    @Schema(description = "命中冲突条数", example = "3")
    private Integer hitCount;

    @Schema(description = "检索时间")
    private LocalDateTime checkTime;

    @Schema(description = "检索耗时（毫秒）", example = "128")
    private Long checkCost;

    @Schema(description = "检索覆盖的历史当事人总数", example = "12580")
    private Integer scanCount;

    @Schema(description = "审查结论", example = "1")
    private Integer checkResult;

    @Schema(description = "审批意见/豁免理由")
    private String conclusion;

    @Schema(description = "隔离措施说明")
    private String isolationMeasure;

    @Schema(description = "当事人书面同意函 URL")
    private String consentFileUrl;

    @Schema(description = "审批状态", example = "1")
    private Integer status;

    @Schema(description = "流程实例编号", example = "88")
    private Long flowInstanceId;

    @Schema(description = "生成的案件编号", example = "666")
    private Long caseId;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "当事人列表")
    private List<LawCasePartyDO> parties;

    @Schema(description = "利冲命中明细")
    private List<LawConflictCheckItemDO> items;

}
