package cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Schema(description = "管理后台 - 知识库文章分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawKnowledgeArticlePageReqVO extends PageParam {

    @Schema(description = "标题", example = "劳动争议")
    private String title;

    @Schema(description = "标签", example = "裁判要旨")
    private String tags;

    @Schema(description = "业务领域", example = "劳动争议")
    private String practiceArea;

    @Schema(description = "分类编号", example = "3")
    private Long categoryId;

    @Schema(description = "作者用户编号", example = "1024")
    private Long authorUserId;

    @Schema(description = "状态：0-草稿 1-已发布 2-已下架", example = "1")
    private Integer status;

    @Schema(description = "是否精华", example = "true")
    private Boolean essenceFlag;

}
