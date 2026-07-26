package cn.iocoder.yudao.module.law.controller.admin.conflict.vo;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictLevelEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictRuleTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 利益冲突规则新增/修改 Request VO")
@Data
public class LawConflictRuleSaveReqVO {

    @Schema(description = "规则编号", example = "1024")
    private Long id;

    @Schema(description = "规则类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "规则类型不能为空")
    @InEnum(LawConflictRuleTypeEnum.class)
    private Integer ruleType;

    @Schema(description = "规则名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "规则名称不能为空")
    private String name;

    @Schema(description = "规则说明/依据条款")
    private String description;

    @Schema(description = "风险等级", requiredMode = Schema.RequiredMode.REQUIRED, example = "4")
    @NotNull(message = "风险等级不能为空")
    @InEnum(LawConflictLevelEnum.class)
    private Integer riskLevel;

    @Schema(description = "是否强制拦截", example = "true")
    private Boolean blocking;

    @Schema(description = "是否允许豁免", example = "false")
    private Boolean allowExempt;

    @Schema(description = "检索历史案件的时间范围（月），为空不限", example = "60")
    private Integer scanMonths;

    @Schema(description = "是否检索已结案案件", example = "true")
    private Boolean includeClosed;

    @Schema(description = "名称最小匹配长度", example = "3")
    private Integer minNameLength;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "排序", example = "1")
    private Integer sort;

}
