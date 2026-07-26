package cn.iocoder.yudao.module.law.controller.admin.client.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 客户分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawClientPageReqVO extends PageParam {

    @Schema(description = "客户名称", example = "星辰科技")
    private String name;

    @Schema(description = "客户编码", example = "KH20260001")
    private String clientNo;

    @Schema(description = "联系电话")
    private String phone;

    @Schema(description = "客户类型", example = "2")
    private Integer clientType;

    @Schema(description = "客户等级", example = "1")
    private Integer level;

    @Schema(description = "客户来源", example = "1")
    private Integer source;

    @Schema(description = "负责人用户编号", example = "1024")
    private Long ownerUserId;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "是否黑名单", example = "false")
    private Boolean blacklist;

    @Schema(description = "所属行业", example = "互联网")
    private String industry;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
