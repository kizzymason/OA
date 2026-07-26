package cn.iocoder.yudao.module.law.controller.admin.doc.vo.file;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 卷宗文档分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawDocFilePageReqVO extends PageParam {

    @Schema(description = "文档名称", example = "起诉状")
    private String name;

    @Schema(description = "标签", example = "证据")
    private String tags;

    @Schema(description = "目录编号", example = "10")
    private Long folderId;

    @Schema(description = "归属类型：1-案件卷宗 2-客户档案 3-公共文档 4-个人文档", example = "1")
    private Integer bizType;

    @Schema(description = "归属业务编号", example = "666")
    private Long bizId;

    @Schema(description = "文档类型", example = "1")
    private Integer docType;

    @Schema(description = "密级", example = "2")
    private Integer secretLevel;

    @Schema(description = "归属人用户编号", example = "1024")
    private Long ownerUserId;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
