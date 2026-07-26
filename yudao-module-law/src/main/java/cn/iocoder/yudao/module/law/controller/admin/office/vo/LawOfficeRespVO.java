package cn.iocoder.yudao.module.law.controller.admin.office.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 分所 Response VO")
@Data
@ExcelIgnoreUnannotated
public class LawOfficeRespVO {

    @Schema(description = "分所编号", example = "1024")
    @ExcelProperty("分所编号")
    private Long id;

    @Schema(description = "上级分所编号", example = "0")
    private Long parentId;

    @Schema(description = "分所名称", example = "上海分所")
    @ExcelProperty("分所名称")
    private String name;

    @Schema(description = "分所编码", example = "SH")
    @ExcelProperty("分所编码")
    private String code;

    @Schema(description = "分所类型", example = "2")
    private Integer type;

    @Schema(description = "分所主任的用户编号", example = "1024")
    private Long leaderUserId;

    @Schema(description = "分所主任姓名", example = "张三")
    @ExcelProperty("分所主任")
    private String leaderUserName;

    @Schema(description = "执业许可证号")
    private String licenseNo;

    @Schema(description = "统一社会信用代码")
    private String creditCode;

    @Schema(description = "联系电话")
    @ExcelProperty("联系电话")
    private String phone;

    @Schema(description = "通讯地址")
    private String address;

    @Schema(description = "所在城市", example = "上海")
    @ExcelProperty("所在城市")
    private String city;

    @Schema(description = "成立日期")
    private LocalDate establishDate;

    @Schema(description = "人员数量", example = "38")
    @ExcelProperty("人员数量")
    private Long staffCount;

    @Schema(description = "显示顺序", example = "1")
    private Integer sort;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
