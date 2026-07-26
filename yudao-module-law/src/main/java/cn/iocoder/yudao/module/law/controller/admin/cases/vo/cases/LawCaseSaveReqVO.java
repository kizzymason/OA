package cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.member.LawCaseMemberSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.party.LawCasePartySaveReqVO;
import cn.iocoder.yudao.module.law.enums.cases.LawChargeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "管理后台 - 案件新增/修改 Request VO")
@Data
public class LawCaseSaveReqVO {

    @Schema(description = "案件编号", example = "1024")
    private Long id;

    @Schema(description = "案件名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三诉李四民间借贷纠纷")
    @NotEmpty(message = "案件名称不能为空")
    private String name;

    @Schema(description = "客户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "512")
    @NotNull(message = "客户不能为空")
    private Long clientId;

    @Schema(description = "案件类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "案件类型不能为空")
    private Integer caseType;

    @Schema(description = "案由", example = "民间借贷纠纷")
    private String cause;

    @Schema(description = "诉讼阶段", example = "一审")
    private String stage;

    @Schema(description = "法院/仲裁机构名称")
    private String courtName;

    @Schema(description = "法院案号", example = "（2026）京0105民初1234号")
    private String courtCaseNo;

    @Schema(description = "承办法官")
    private String judgeName;

    @Schema(description = "主办律师用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "主办律师不能为空")
    private Long leaderUserId;

    @Schema(description = "案源律师用户编号", example = "1024")
    private Long sourceUserId;

    @Schema(description = "案源来源", example = "1")
    private Integer sourceType;

    @Schema(description = "标的额", example = "1000000")
    private BigDecimal targetAmount;

    @Schema(description = "收费方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "收费方式不能为空")
    @InEnum(LawChargeTypeEnum.class)
    private Integer chargeType;

    @Schema(description = "合同约定律师费", example = "50000")
    private BigDecimal contractAmount;

    @Schema(description = "风险代理比例（%）", example = "20")
    private BigDecimal riskRatio;

    @Schema(description = "计时单价（元/小时）", example = "2000")
    private BigDecimal hourlyRate;

    @Schema(description = "委托日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate entrustDate;

    @Schema(description = "委托合同编号")
    private String contractNo;

    @Schema(description = "利冲审查单编号", example = "88")
    private Long conflictCheckId;

    @Schema(description = "保密等级", example = "2")
    private Integer secretLevel;

    @Schema(description = "是否重大疑难案件", example = "false")
    private Boolean important;

    @Schema(description = "案件简介")
    private String description;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "当事人列表")
    @Valid
    private List<LawCasePartySaveReqVO> parties;

    @Schema(description = "办案团队成员列表")
    @Valid
    private List<LawCaseMemberSaveReqVO> members;

}
