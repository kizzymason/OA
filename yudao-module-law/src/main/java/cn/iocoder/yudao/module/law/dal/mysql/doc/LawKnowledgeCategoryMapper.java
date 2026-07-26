package cn.iocoder.yudao.module.law.dal.mysql.doc;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawKnowledgeCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 知识库分类 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawKnowledgeCategoryMapper extends BaseMapperX<LawKnowledgeCategoryDO> {

    default List<LawKnowledgeCategoryDO> selectList(String name, Integer status) {
        return selectList(new LambdaQueryWrapperX<LawKnowledgeCategoryDO>()
                .likeIfPresent(LawKnowledgeCategoryDO::getName, name)
                .eqIfPresent(LawKnowledgeCategoryDO::getStatus, status)
                .orderByAsc(LawKnowledgeCategoryDO::getSort));
    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(LawKnowledgeCategoryDO::getParentId, parentId);
    }

}
