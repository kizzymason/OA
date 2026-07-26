package cn.iocoder.yudao.module.law.controller.admin.client.vo;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.client.LawClientTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 客户新增/修改 Request VO")
@Data
public class LawClientSaveReqVO {

    @Schema(description = "客户编号", example = "1024")
    private Long id;

    @Schema(description = "客户名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "北京星辰科技有限公司")
    @NotEmpty(message = "客户名称不能为空")
    private String name;

    @Schema(description = "客户类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "客户类型不能为空")
    @InEnum(LawClientTypeEnum.class)
    private Integer clientType;

    @Schema(description = "客户等级", example = "3")
    private Integer level;

    @Schema(description = "客户来源", example = "1")
    private Integer source;

    @Schema(description = "介绍人/转介绍来源")
    private String referrer;

    @Schema(description = "所属行业", example = "互联网")
    private String industry;

    @Schema(description = "证件类型", example = "1")
    private Integer idType;

    @Schema(description = "证件号码")
    private String idNumber;

    @Schema(description = "统一社会信用代码")
    private String creditCode;

    @Schema(description = "法定代表人")
    private String legalPerson;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "电子邮箱")
    private String email;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "负责人用户编号", example = "1024")
    private Long ownerUserId;

    @Schema(description = "信用评级：1-优 2-良 3-中 4-差", example = "1")
    private Integer creditLevel;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

}
