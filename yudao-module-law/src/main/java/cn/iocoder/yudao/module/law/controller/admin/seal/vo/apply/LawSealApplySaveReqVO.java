package cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.seal.LawSealUseTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 用章申请新增/修改 Request VO")
@Data
public class LawSealApplySaveReqVO {

    @Schema(description = "申请编号", example = "1024")
    private Long id;

    @Schema(description = "印章编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "印章不能为空")
    private Long sealId;

    @Schema(description = "用章方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "用章方式不能为空")
    @InEnum(LawSealUseTypeEnum.class)
    private Integer useType;

    @Schema(description = "文件名称/用章事项", requiredMode = Schema.RequiredMode.REQUIRED, example = "与星辰科技的法律服务合同")
    @NotEmpty(message = "文件名称不能为空")
    private String fileName;

    @Schema(description = "用章用途说明", requiredMode = Schema.RequiredMode.REQUIRED, example = "签署常年法律顾问合同")
    @NotEmpty(message = "用章用途不能为空")
    private String purpose;

    @Schema(description = "关联案件编号", example = "666")
    private Long caseId;

    @Schema(description = "关联客户编号", example = "512")
    private Long clientId;

    @Schema(description = "文件份数", example = "2")
    private Integer copies;

    @Schema(description = "用章次数上限", example = "2")
    private Integer applyTimes;

    @Schema(description = "计划用章时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime planUseTime;

    @Schema(description = "外带归还时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime planReturnTime;

    @Schema(description = "外带去向")
    private String takeOutPlace;

    @Schema(description = "是否紧急", example = "false")
    private Boolean urgent;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "待盖章文件列表")
    @Valid
    private List<LawSealApplyFileSaveReqVO> files;

}
