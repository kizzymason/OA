package cn.iocoder.yudao.module.law.controller.admin.cases.vo.member;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseMemberRoleEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Schema(description = "管理后台 - 案件团队成员新增/修改 Request VO")
@Data
public class LawCaseMemberSaveReqVO {

    @Schema(description = "编号", example = "1024")
    private Long id;

    @Schema(description = "案件编号", example = "666")
    private Long caseId;

    @Schema(description = "成员用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "成员不能为空")
    private Long userId;

    @Schema(description = "办案角色", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "办案角色不能为空")
    @InEnum(LawCaseMemberRoleEnum.class)
    private Integer memberRole;

    @Schema(description = "是否可编辑案件", example = "true")
    private Boolean writePermission;

    @Schema(description = "创收分配比例（%）", example = "30")
    private BigDecimal shareRatio;

    @Schema(description = "备注")
    private String remark;

}
