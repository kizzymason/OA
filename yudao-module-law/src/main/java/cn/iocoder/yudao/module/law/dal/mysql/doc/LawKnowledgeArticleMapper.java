package cn.iocoder.yudao.module.law.dal.mysql.doc;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge.LawKnowledgeArticlePageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawKnowledgeArticleDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 知识库文章 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawKnowledgeArticleMapper extends BaseMapperX<LawKnowledgeArticleDO> {

    default PageResult<LawKnowledgeArticleDO> selectPage(LawKnowledgeArticlePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawKnowledgeArticleDO>()
                .likeIfPresent(LawKnowledgeArticleDO::getTitle, reqVO.getTitle())
                .likeIfPresent(LawKnowledgeArticleDO::getTags, reqVO.getTags())
                .likeIfPresent(LawKnowledgeArticleDO::getPracticeArea, reqVO.getPracticeArea())
                .eqIfPresent(LawKnowledgeArticleDO::getCategoryId, reqVO.getCategoryId())
                .eqIfPresent(LawKnowledgeArticleDO::getAuthorUserId, reqVO.getAuthorUserId())
                .eqIfPresent(LawKnowledgeArticleDO::getStatus, reqVO.getStatus())
                .eqIfPresent(LawKnowledgeArticleDO::getEssenceFlag, reqVO.getEssenceFlag())
                .orderByDesc(LawKnowledgeArticleDO::getTopFlag)
                .orderByDesc(LawKnowledgeArticleDO::getId));
    }

    default Long selectCountByCategoryId(Long categoryId) {
        return selectCount(LawKnowledgeArticleDO::getCategoryId, categoryId);
    }

}
