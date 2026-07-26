package cn.iocoder.yudao.module.law.dal.dataobject.doc;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 律所知识库文章 DO
 *
 * @author 芋道源码
 */
@TableName("law_knowledge_article")
@KeySequence("law_knowledge_article_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawKnowledgeArticleDO extends LawOfficeBaseDO {

    /**
     * 文章编号
     */
    @TableId
    private Long id;
    /**
     * 分类编号
     */
    private Long categoryId;
    /**
     * 标题
     */
    private String title;
    /**
     * 摘要
     */
    private String summary;
    /**
     * 正文（HTML）
     */
    private String content;
    /**
     * 关键词/标签（多个以逗号分隔）
     */
    private String tags;
    /**
     * 业务领域，例如 公司法、劳动争议、刑事辩护
     */
    private String practiceArea;
    /**
     * 来源：1-原创 2-转载 3-内部整理
     */
    private Integer source;
    /**
     * 来源说明/原文链接
     */
    private String sourceUrl;
    /**
     * 附件 URL（多个以逗号分隔）
     */
    private String attachments;
    /**
     * 作者用户编号
     */
    private Long authorUserId;
    /**
     * 可见范围：1-全所 2-本分所 3-指定角色
     */
    private Integer visibleScope;
    /**
     * 可见角色编号（多个以逗号分隔）
     */
    private String visibleRoleIds;
    /**
     * 浏览量
     */
    private Integer viewCount;
    /**
     * 点赞数
     */
    private Integer likeCount;
    /**
     * 收藏数
     */
    private Integer collectCount;
    /**
     * 是否置顶
     */
    private Boolean topFlag;
    /**
     * 是否精华
     */
    private Boolean essenceFlag;
    /**
     * 状态：0-草稿 1-已发布 2-已下架
     */
    private Integer status;
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

}
