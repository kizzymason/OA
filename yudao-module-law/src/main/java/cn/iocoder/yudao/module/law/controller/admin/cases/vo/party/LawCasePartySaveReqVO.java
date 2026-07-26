package cn.iocoder.yudao.module.law.controller.admin.cases.vo.party;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawPartyRoleEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawPartyTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 案件当事人新增/修改 Request VO")
@Data
public class LawCasePartySaveReqVO {

    @Schema(description = "当事人编号", example = "1024")
    private Long id;

    @Schema(description = "当事人角色", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "当事人角色不能为空")
    @InEnum(LawPartyRoleEnum.class)
    private Integer partyRole;

    @Schema(description = "主体类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "主体类型不能为空")
    @InEnum(LawPartyTypeEnum.class)
    private Integer partyType;

    @Schema(description = "当事人名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "当事人名称不能为空")
    private String name;

    @Schema(description = "证件类型", example = "1")
    private Integer idType;

    @Schema(description = "证件号码", example = "110101199001011234")
    private String idNumber;

    @Schema(description = "统一社会信用代码")
    private String creditCode;

    @Schema(description = "法定代表人")
    private String legalPerson;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "诉讼地位", example = "原告")
    private String litigationStatus;

    @Schema(description = "关联主体的当事人编号", example = "1023")
    private Long relatedPartyId;

    @Schema(description = "关联关系说明", example = "控股股东")
    private String relationship;

    @Schema(description = "备注")
    private String remark;

}
