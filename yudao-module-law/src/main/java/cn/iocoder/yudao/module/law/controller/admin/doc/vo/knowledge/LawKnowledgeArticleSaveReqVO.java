package cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Schema(description = "管理后台 - 知识库文章新增/修改 Request VO")
@Data
public class LawKnowledgeArticleSaveReqVO {

    @Schema(description = "文章编号", example = "1024")
    private Long id;

    @Schema(description = "分类编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED, example = "劳动争议中经济补偿金的计算规则")
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "摘要")
    private String summary;

    @Schema(description = "正文（HTML）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "正文不能为空")
    private String content;

    @Schema(description = "关键词/标签，多个以逗号分隔", example = "劳动争议,经济补偿金")
    private String tags;

    @Schema(description = "业务领域", example = "劳动争议")
    private String practiceArea;

    @Schema(description = "来源：1-原创 2-转载 3-内部整理", example = "1")
    private Integer source;

    @Schema(description = "来源说明/原文链接")
    private String sourceUrl;

    @Schema(description = "附件 URL，多个以逗号分隔")
    private String attachments;

    @Schema(description = "可见范围：1-全所 2-本分所 3-指定角色", example = "1")
    private Integer visibleScope;

    @Schema(description = "可见角色编号，多个以逗号分隔")
    private String visibleRoleIds;

    @Schema(description = "是否置顶", example = "false")
    private Boolean topFlag;

    @Schema(description = "是否精华", example = "false")
    private Boolean essenceFlag;

    @Schema(description = "状态：0-草稿 1-已发布 2-已下架", example = "1")
    private Integer status;

}
