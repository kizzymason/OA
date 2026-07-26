package cn.iocoder.yudao.module.law.controller.admin.client.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 客户 Response VO")
@Data
@ExcelIgnoreUnannotated
public class LawClientRespVO {

    @Schema(description = "客户编号", example = "1024")
    private Long id;

    @Schema(description = "客户编码")
    @ExcelProperty("客户编码")
    private String clientNo;

    @Schema(description = "客户名称", example = "北京星辰科技有限公司")
    @ExcelProperty("客户名称")
    private String name;

    @Schema(description = "客户类型", example = "2")
    private Integer clientType;

    @Schema(description = "客户等级", example = "1")
    private Integer level;

    @Schema(description = "客户来源", example = "1")
    private Integer source;

    @Schema(description = "介绍人")
    private String referrer;

    @Schema(description = "所属行业")
    @ExcelProperty("所属行业")
    private String industry;

    @Schema(description = "证件类型")
    private Integer idType;

    @Schema(description = "证件号码")
    private String idNumber;

    @Schema(description = "统一社会信用代码")
    private String creditCode;

    @Schema(description = "法定代表人")
    private String legalPerson;

    @Schema(description = "联系电话")
    @ExcelProperty("联系电话")
    private String phone;

    @Schema(description = "电子邮箱")
    private String email;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "负责人用户编号", example = "1024")
    private Long ownerUserId;

    @Schema(description = "负责人姓名")
    @ExcelProperty("负责人")
    private String ownerUserName;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "分所名称")
    @ExcelProperty("所属分所")
    private String officeName;

    @Schema(description = "累计案件数")
    @ExcelProperty("案件数")
    private Integer caseCount;

    @Schema(description = "累计合同金额")
    @ExcelProperty("合同总额")
    private BigDecimal totalContractAmount;

    @Schema(description = "累计已收金额")
    @ExcelProperty("已收总额")
    private BigDecimal totalReceivedAmount;

    @Schema(description = "最后跟进时间")
    private LocalDateTime lastFollowTime;

    @Schema(description = "是否黑名单")
    private Boolean blacklist;

    @Schema(description = "黑名单原因")
    private String blacklistReason;

    @Schema(description = "信用评级")
    private Integer creditLevel;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
