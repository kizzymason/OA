package cn.iocoder.yudao.module.law.dal.mysql.doc;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawDocShareDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 文档授权共享 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawDocShareMapper extends BaseMapperX<LawDocShareDO> {

    default List<LawDocShareDO> selectListByTarget(Integer targetType, Long targetId) {
        return selectList(new LambdaQueryWrapperX<LawDocShareDO>()
                .eq(LawDocShareDO::getTargetType, targetType)
                .eq(LawDocShareDO::getTargetId, targetId));
    }

    /**
     * 查询某个主体（用户/角色/分所）对某个对象的授权
     */
    default List<LawDocShareDO> selectListByPrincipal(Integer targetType, Long targetId,
                                                       Collection<Long> principalIds) {
        return selectList(new LambdaQueryWrapperX<LawDocShareDO>()
                .eq(LawDocShareDO::getTargetType, targetType)
                .eq(LawDocShareDO::getTargetId, targetId)
                .in(LawDocShareDO::getPrincipalId, principalIds));
    }

    default int deleteByTarget(Integer targetType, Long targetId) {
        return delete(new LambdaQueryWrapperX<LawDocShareDO>()
                .eq(LawDocShareDO::getTargetType, targetType)
                .eq(LawDocShareDO::getTargetId, targetId));
    }

}
