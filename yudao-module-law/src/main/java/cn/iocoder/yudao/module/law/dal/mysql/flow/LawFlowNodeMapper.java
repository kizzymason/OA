package cn.iocoder.yudao.module.law.dal.mysql.flow;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowNodeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 审批流程节点 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFlowNodeMapper extends BaseMapperX<LawFlowNodeDO> {

    default List<LawFlowNodeDO> selectListByDefinitionId(Long definitionId) {
        return selectList(new LambdaQueryWrapperX<LawFlowNodeDO>()
                .eq(LawFlowNodeDO::getDefinitionId, definitionId)
                .orderByAsc(LawFlowNodeDO::getSort));
    }

    default List<LawFlowNodeDO> selectListByDefinitionIds(Collection<Long> definitionIds) {
        return selectList(new LambdaQueryWrapperX<LawFlowNodeDO>()
                .in(LawFlowNodeDO::getDefinitionId, definitionIds)
                .orderByAsc(LawFlowNodeDO::getSort));
    }

    default int deleteByDefinitionId(Long definitionId) {
        return delete(new LambdaQueryWrapperX<LawFlowNodeDO>()
                .eq(LawFlowNodeDO::getDefinitionId, definitionId));
    }

}
