package cn.iocoder.yudao.module.law.controller.admin.conflict.vo;

import cn.iocoder.yudao.module.law.controller.admin.cases.vo.party.LawCasePartySaveReqVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - 利益冲突审查单新增/修改 Request VO")
@Data
public class LawConflictCheckSaveReqVO {

    @Schema(description = "审查单编号", example = "1024")
    private Long id;

    @Schema(description = "拟承办案件名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三诉李四民间借贷纠纷")
    @NotEmpty(message = "案件名称不能为空")
    private String caseName;

    @Schema(description = "案件类型", example = "1")
    private Integer caseType;

    @Schema(description = "案由", example = "民间借贷纠纷")
    private String cause;

    @Schema(description = "法院案号", example = "（2026）京0105民初1234号")
    private String courtCaseNo;

    @Schema(description = "客户编号", example = "512")
    private Long clientId;

    @Schema(description = "拟主办律师用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "拟主办律师不能为空")
    private Long leaderUserId;

    @Schema(description = "标的额", example = "1000000")
    private BigDecimal targetAmount;

    @Schema(description = "案件简介")
    private String description;

    @Schema(description = "当事人列表", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "请至少录入一位当事人")
    @Valid
    private List<LawCasePartySaveReqVO> parties;

}
