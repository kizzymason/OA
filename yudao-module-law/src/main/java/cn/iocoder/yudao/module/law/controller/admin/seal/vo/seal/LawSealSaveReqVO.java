package cn.iocoder.yudao.module.law.controller.admin.seal.vo.seal;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.seal.LawSealTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Schema(description = "管理后台 - 印章新增/修改 Request VO")
@Data
public class LawSealSaveReqVO {

    @Schema(description = "印章编号", example = "1024")
    private Long id;

    @Schema(description = "印章名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "上海分所合同专用章")
    @NotEmpty(message = "印章名称不能为空")
    private String name;

    @Schema(description = "印章编码", example = "SH-HT-001")
    private String code;

    @Schema(description = "印章类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "印章类型不能为空")
    @InEnum(LawSealTypeEnum.class)
    private Integer sealType;

    @Schema(description = "电子印章图片 URL")
    private String imageUrl;

    @Schema(description = "保管人用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "保管人不能为空")
    private Long keeperUserId;

    @Schema(description = "备用保管人用户编号", example = "1025")
    private Long backupKeeperUserId;

    @Schema(description = "存放位置", example = "行政部保险柜")
    private String storageLocation;

    @Schema(description = "启用日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate enableDate;

    @Schema(description = "刻制备案号")
    private String recordNo;

    @Schema(description = "是否允许在线电子盖章", example = "true")
    private Boolean allowOnline;

    @Schema(description = "是否允许外带", example = "false")
    private Boolean allowTakeOut;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "0")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

}
