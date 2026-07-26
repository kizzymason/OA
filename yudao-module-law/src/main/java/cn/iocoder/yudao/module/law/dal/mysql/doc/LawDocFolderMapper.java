package cn.iocoder.yudao.module.law.dal.mysql.doc;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawDocFolderDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 卷宗目录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawDocFolderMapper extends BaseMapperX<LawDocFolderDO> {

    default List<LawDocFolderDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<LawDocFolderDO>()
                .eq(LawDocFolderDO::getParentId, parentId)
                .orderByAsc(LawDocFolderDO::getSort));
    }

    default List<LawDocFolderDO> selectListByParentIds(Collection<Long> parentIds) {
        return selectList(LawDocFolderDO::getParentId, parentIds);
    }

    default LawDocFolderDO selectByParentIdAndName(Long parentId, String name) {
        return selectOne(LawDocFolderDO::getParentId, parentId, LawDocFolderDO::getName, name);
    }

    default List<LawDocFolderDO> selectListByBiz(Integer bizType, Long bizId) {
        return selectList(new LambdaQueryWrapperX<LawDocFolderDO>()
                .eq(LawDocFolderDO::getBizType, bizType)
                .eqIfPresent(LawDocFolderDO::getBizId, bizId)
                .orderByAsc(LawDocFolderDO::getSort));
    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(LawDocFolderDO::getParentId, parentId);
    }

}
