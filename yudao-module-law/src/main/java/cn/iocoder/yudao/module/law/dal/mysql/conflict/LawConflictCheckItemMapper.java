package cn.iocoder.yudao.module.law.dal.mysql.conflict;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 利益冲突命中明细 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawConflictCheckItemMapper extends BaseMapperX<LawConflictCheckItemDO> {

    default List<LawConflictCheckItemDO> selectListByCheckId(Long checkId) {
        return selectList(new LambdaQueryWrapperX<LawConflictCheckItemDO>()
                .eq(LawConflictCheckItemDO::getCheckId, checkId)
                .orderByDesc(LawConflictCheckItemDO::getRiskLevel)
                .orderByDesc(LawConflictCheckItemDO::getMatchScore));
    }

    default int deleteByCheckId(Long checkId) {
        return delete(new LambdaQueryWrapperX<LawConflictCheckItemDO>()
                .eq(LawConflictCheckItemDO::getCheckId, checkId));
    }

}
