package cn.iocoder.yudao.module.law.service.doc;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge.LawKnowledgeArticlePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge.LawKnowledgeArticleSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawKnowledgeArticleDO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawKnowledgeCategoryDO;
import cn.iocoder.yudao.module.law.dal.mysql.doc.LawKnowledgeArticleMapper;
import cn.iocoder.yudao.module.law.dal.mysql.doc.LawKnowledgeCategoryMapper;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 律所知识库 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LawKnowledgeServiceImpl implements LawKnowledgeService {

    /**
     * 文章状态：已发布
     */
    private static final Integer ARTICLE_STATUS_PUBLISHED = 1;

    @Resource
    private LawKnowledgeCategoryMapper categoryMapper;
    @Resource
    private LawKnowledgeArticleMapper articleMapper;
    @Resource
    private LawDataScopeProvider dataScopeProvider;

    @Override
    public Long createCategory(LawKnowledgeCategoryDO category) {
        category.setId(null);
        category.setArticleCount(0);
        categoryMapper.insert(category);
        return category.getId();
    }

    @Override
    public void updateCategory(LawKnowledgeCategoryDO category) {
        validateCategoryExists(category.getId());
        categoryMapper.updateById(category);
    }

    @Override
    public void deleteCategory(Long id) {
        validateCategoryExists(id);
        if (categoryMapper.selectCountByParentId(id) > 0) {
            throw exception(KNOWLEDGE_CATEGORY_EXITS_CHILDREN);
        }
        if (articleMapper.selectCountByCategoryId(id) > 0) {
            throw exception(KNOWLEDGE_CATEGORY_HAS_ARTICLE);
        }
        categoryMapper.deleteById(id);
    }

    private void validateCategoryExists(Long id) {
        if (categoryMapper.selectById(id) == null) {
            throw exception(KNOWLEDGE_CATEGORY_NOT_EXISTS);
        }
    }

    @Override
    public List<LawKnowledgeCategoryDO> getCategoryList(String name, Integer status) {
        return categoryMapper.selectList(name, status);
    }

    @Override
    public Long createArticle(LawKnowledgeArticleSaveReqVO createReqVO, Long userId) {
        validateCategoryExists(createReqVO.getCategoryId());
        LawKnowledgeArticleDO article = BeanUtils.toBean(createReqVO, LawKnowledgeArticleDO.class);
        article.setAuthorUserId(userId);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCollectCount(0);
        article.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        if (ARTICLE_STATUS_PUBLISHED.equals(createReqVO.getStatus())) {
            article.setPublishTime(LocalDateTime.now());
        }
        articleMapper.insert(article);
        refreshCategoryCount(createReqVO.getCategoryId());
        return article.getId();
    }

    @Override
    public void updateArticle(LawKnowledgeArticleSaveReqVO updateReqVO) {
        LawKnowledgeArticleDO old = validateArticleExists(updateReqVO.getId());
        LawKnowledgeArticleDO article = BeanUtils.toBean(updateReqVO, LawKnowledgeArticleDO.class);
        if (ARTICLE_STATUS_PUBLISHED.equals(updateReqVO.getStatus()) && old.getPublishTime() == null) {
            article.setPublishTime(LocalDateTime.now());
        }
        articleMapper.updateById(article);
        if (!ObjUtil.equal(old.getCategoryId(), updateReqVO.getCategoryId())) {
            refreshCategoryCount(old.getCategoryId());
            refreshCategoryCount(updateReqVO.getCategoryId());
        }
    }

    @Override
    public void deleteArticle(Long id) {
        LawKnowledgeArticleDO article = validateArticleExists(id);
        articleMapper.deleteById(id);
        refreshCategoryCount(article.getCategoryId());
    }

    @Override
    public void updateArticleStatus(Long id, Integer status) {
        LawKnowledgeArticleDO article = validateArticleExists(id);
        LawKnowledgeArticleDO update = new LawKnowledgeArticleDO().setId(id).setStatus(status);
        if (ARTICLE_STATUS_PUBLISHED.equals(status) && article.getPublishTime() == null) {
            update.setPublishTime(LocalDateTime.now());
        }
        articleMapper.updateById(update);
    }

    private void refreshCategoryCount(Long categoryId) {
        if (categoryId == null) {
            return;
        }
        Long count = articleMapper.selectCountByCategoryId(categoryId);
        categoryMapper.updateById(new LawKnowledgeCategoryDO().setId(categoryId)
                .setArticleCount(Math.toIntExact(count)));
    }

    private LawKnowledgeArticleDO validateArticleExists(Long id) {
        LawKnowledgeArticleDO article = articleMapper.selectById(id);
        if (article == null) {
            throw exception(KNOWLEDGE_ARTICLE_NOT_EXISTS);
        }
        return article;
    }

    @Override
    public LawKnowledgeArticleDO getArticle(Long id, boolean addViewCount) {
        LawKnowledgeArticleDO article = articleMapper.selectById(id);
        if (article != null && addViewCount) {
            articleMapper.updateById(new LawKnowledgeArticleDO().setId(id)
                    .setViewCount(ObjUtil.defaultIfNull(article.getViewCount(), 0) + 1));
        }
        return article;
    }

    @Override
    public PageResult<LawKnowledgeArticleDO> getArticlePage(LawKnowledgeArticlePageReqVO pageReqVO) {
        return articleMapper.selectPage(pageReqVO);
    }

}
