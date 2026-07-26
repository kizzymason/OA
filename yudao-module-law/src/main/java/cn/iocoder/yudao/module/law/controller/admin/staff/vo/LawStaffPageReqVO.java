package cn.iocoder.yudao.module.law.controller.admin.staff.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Schema(description = "管理后台 - 人事档案分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawStaffPageReqVO extends PageParam {

    @Schema(description = "姓名", example = "张三")
    private String name;

    @Schema(description = "工号", example = "L0001")
    private String staffNo;

    @Schema(description = "执业证号")
    private String licenseNo;

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "职级", example = "7")
    private Integer title;

    @Schema(description = "在职状态", example = "2")
    private Integer staffStatus;

    @Schema(description = "专业领域", example = "劳动争议")
    private String practiceArea;

    @Schema(description = "入所日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate[] entryDate;

}
