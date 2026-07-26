package cn.iocoder.yudao.module.law.dal.mysql.flow;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 审批流转记录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFlowRecordMapper extends BaseMapperX<LawFlowRecordDO> {

    default List<LawFlowRecordDO> selectListByInstanceId(Long instanceId) {
        return selectList(new LambdaQueryWrapperX<LawFlowRecordDO>()
                .eq(LawFlowRecordDO::getInstanceId, instanceId)
                .orderByAsc(LawFlowRecordDO::getId));
    }

}
