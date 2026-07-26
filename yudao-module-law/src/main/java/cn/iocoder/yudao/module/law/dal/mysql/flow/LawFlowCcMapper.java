package cn.iocoder.yudao.module.law.dal.mysql.flow;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowCcDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 审批抄送 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFlowCcMapper extends BaseMapperX<LawFlowCcDO> {

    default List<LawFlowCcDO> selectListByInstanceId(Long instanceId) {
        return selectList(LawFlowCcDO::getInstanceId, instanceId);
    }

    default PageResult<LawFlowCcDO> selectPageByUserId(PageParam pageParam, Long userId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawFlowCcDO>()
                .eq(LawFlowCcDO::getUserId, userId)
                .orderByDesc(LawFlowCcDO::getId));
    }

    default Long selectUnreadCount(Long userId) {
        return selectCount(new LambdaQueryWrapperX<LawFlowCcDO>()
                .eq(LawFlowCcDO::getUserId, userId)
                .eq(LawFlowCcDO::getReadStatus, false));
    }

}
