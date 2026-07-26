package cn.iocoder.yudao.module.law.service.doc;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge.LawKnowledgeArticlePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge.LawKnowledgeArticleSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawKnowledgeArticleDO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawKnowledgeCategoryDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 律所知识库 Service 接口
 *
 * @author 芋道源码
 */
public interface LawKnowledgeService {

    Long createCategory(@Valid LawKnowledgeCategoryDO category);

    void updateCategory(@Valid LawKnowledgeCategoryDO category);

    void deleteCategory(Long id);

    List<LawKnowledgeCategoryDO> getCategoryList(String name, Integer status);

    Long createArticle(@Valid LawKnowledgeArticleSaveReqVO createReqVO, Long userId);

    void updateArticle(@Valid LawKnowledgeArticleSaveReqVO updateReqVO);

    void deleteArticle(Long id);

    /**
     * 发布 / 下架文章
     */
    void updateArticleStatus(Long id, Integer status);

    /**
     * 获得文章详情，同时累计浏览量
     */
    LawKnowledgeArticleDO getArticle(Long id, boolean addViewCount);

    PageResult<LawKnowledgeArticleDO> getArticlePage(LawKnowledgeArticlePageReqVO pageReqVO);

}
