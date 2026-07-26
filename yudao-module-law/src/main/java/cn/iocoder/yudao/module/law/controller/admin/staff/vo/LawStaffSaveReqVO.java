package cn.iocoder.yudao.module.law.controller.admin.staff.vo;

import cn.iocoder.yudao.framework.common.validation.InEnum;
import cn.iocoder.yudao.module.law.enums.admin.LawStaffStatusEnum;
import cn.iocoder.yudao.module.law.enums.office.LawDataScopeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "管理后台 - 人事档案新增/修改 Request VO")
@Data
public class LawStaffSaveReqVO {

    @Schema(description = "档案编号", example = "1024")
    private Long id;

    @Schema(description = "系统用户编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1024")
    @NotNull(message = "系统用户不能为空")
    private Long userId;

    @Schema(description = "所属分所编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "所属分所不能为空")
    private Long officeId;

    @Schema(description = "工号", example = "L0001")
    private String staffNo;

    @Schema(description = "姓名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "姓名不能为空")
    private String name;

    @Schema(description = "性别：1-男 2-女", example = "1")
    private Integer sex;

    @Schema(description = "出生日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthday;

    @Schema(description = "身份证号")
    private String idNumber;

    @Schema(description = "手机号", example = "13800138000")
    private String mobile;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "职级", example = "7")
    private Integer title;

    @Schema(description = "律师执业证号")
    private String licenseNo;

    @Schema(description = "执业证发证日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate licenseDate;

    @Schema(description = "执业年限", example = "8")
    private Integer practiceYears;

    @Schema(description = "专业领域，多个以逗号分隔", example = "公司并购,劳动争议")
    private String practiceAreas;

    @Schema(description = "学历")
    private String education;

    @Schema(description = "毕业院校")
    private String school;

    @Schema(description = "入所日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate entryDate;

    @Schema(description = "转正日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate regularDate;

    @Schema(description = "离职日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate resignDate;

    @Schema(description = "在职状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "在职状态不能为空")
    @InEnum(LawStaffStatusEnum.class)
    private Integer staffStatus;

    @Schema(description = "数据可见范围", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    @NotNull(message = "数据可见范围不能为空")
    @InEnum(LawDataScopeEnum.class)
    private Integer dataScope;

    @Schema(description = "提成比例（%）", example = "60")
    private BigDecimal commissionRatio;

    @Schema(description = "案源提成比例（%）", example = "10")
    private BigDecimal sourceCommissionRatio;

    @Schema(description = "基本工资")
    private BigDecimal baseSalary;

    @Schema(description = "年度创收目标")
    private BigDecimal yearTarget;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "个人简介")
    private String introduction;

    @Schema(description = "紧急联系人")
    private String emergencyContact;

    @Schema(description = "紧急联系电话")
    private String emergencyPhone;

    @Schema(description = "备注")
    private String remark;

}
