package cn.iocoder.yudao.module.law.controller.admin.office.vo;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.office.LawOfficeTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "管理后台 - 分所新增/修改 Request VO")
@Data
public class LawOfficeSaveReqVO {

    @Schema(description = "分所编号", example = "1024")
    private Long id;

    @Schema(description = "上级分所编号，总所填 0", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "上级分所编号不能为空")
    private Long parentId;

    @Schema(description = "分所名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "上海分所")
    @NotEmpty(message = "分所名称不能为空")
    private String name;

    @Schema(description = "分所编码，用于单据编号前缀", requiredMode = Schema.RequiredMode.REQUIRED, example = "SH")
    @NotEmpty(message = "分所编码不能为空")
    private String code;

    @Schema(description = "分所类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "分所类型不能为空")
    @InEnum(LawOfficeTypeEnum.class)
    private Integer type;

    @Schema(description = "分所主任的用户编号", example = "1024")
    private Long leaderUserId;

    @Schema(description = "执业许可证号")
    private String licenseNo;

    @Schema(description = "统一社会信用代码")
    private String creditCode;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "通讯地址")
    private String address;

    @Schema(description = "所在城市", example = "上海")
    private String city;

    @Schema(description = "成立日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate establishDate;

    @Schema(description = "显示顺序", example = "1")
    private Integer sort;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

}
