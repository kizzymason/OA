package cn.iocoder.yudao.module.law.controller.admin.staff.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 人事档案 Response VO")
@Data
@ExcelIgnoreUnannotated
public class LawStaffRespVO {

    @Schema(description = "档案编号", example = "1024")
    private Long id;

    @Schema(description = "系统用户编号", example = "1024")
    private Long userId;

    @Schema(description = "所属分所编号", example = "2")
    private Long officeId;

    @Schema(description = "所属分所名称", example = "上海分所")
    @ExcelProperty("所属分所")
    private String officeName;

    @Schema(description = "工号", example = "L0001")
    @ExcelProperty("工号")
    private String staffNo;

    @Schema(description = "姓名", example = "张三")
    @ExcelProperty("姓名")
    private String name;

    @Schema(description = "性别", example = "1")
    private Integer sex;

    @Schema(description = "出生日期")
    private LocalDate birthday;

    @Schema(description = "身份证号")
    private String idNumber;

    @Schema(description = "手机号")
    @ExcelProperty("手机号")
    private String mobile;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "职级", example = "7")
    private Integer title;

    @Schema(description = "律师执业证号")
    @ExcelProperty("执业证号")
    private String licenseNo;

    @Schema(description = "执业证发证日期")
    private LocalDate licenseDate;

    @Schema(description = "执业年限", example = "8")
    @ExcelProperty("执业年限")
    private Integer practiceYears;

    @Schema(description = "专业领域")
    @ExcelProperty("专业领域")
    private String practiceAreas;

    @Schema(description = "学历")
    private String education;

    @Schema(description = "毕业院校")
    private String school;

    @Schema(description = "入所日期")
    @ExcelProperty("入所日期")
    private LocalDate entryDate;

    @Schema(description = "转正日期")
    private LocalDate regularDate;

    @Schema(description = "离职日期")
    private LocalDate resignDate;

    @Schema(description = "在职状态", example = "2")
    private Integer staffStatus;

    @Schema(description = "数据可见范围", example = "3")
    private Integer dataScope;

    @Schema(description = "提成比例（%）")
    private BigDecimal commissionRatio;

    @Schema(description = "案源提成比例（%）")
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

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
