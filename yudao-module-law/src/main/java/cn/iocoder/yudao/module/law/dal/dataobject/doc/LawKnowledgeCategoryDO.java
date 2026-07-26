package cn.iocoder.yudao.module.law.dal.dataobject.doc;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 律所知识库分类 DO
 *
 * 例如：法律法规、司法解释、类案裁判观点、业务模板、内部培训、专业研究。
 *
 * @author 芋道源码
 */
@TableName("law_knowledge_category")
@KeySequence("law_knowledge_category_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawKnowledgeCategoryDO extends TenantBaseDO {

    public static final Long PARENT_ID_ROOT = 0L;

    /**
     * 分类编号
     */
    @TableId
    private Long id;
    /**
     * 上级分类编号
     */
    private Long parentId;
    /**
     * 分类名称
     */
    private String name;
    /**
     * 分类编码
     */
    private String code;
    /**
     * 图标
     */
    private String icon;
    /**
     * 文章数量（统计回写）
     */
    private Integer articleCount;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 状态
     */
    private Integer status;

}
