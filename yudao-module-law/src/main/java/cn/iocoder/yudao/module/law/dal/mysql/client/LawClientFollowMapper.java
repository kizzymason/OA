package cn.iocoder.yudao.module.law.dal.mysql.client;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientFollowDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户跟进记录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawClientFollowMapper extends BaseMapperX<LawClientFollowDO> {

    default PageResult<LawClientFollowDO> selectPageByClientId(PageParam pageParam, Long clientId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawClientFollowDO>()
                .eq(LawClientFollowDO::getClientId, clientId)
                .orderByDesc(LawClientFollowDO::getId));
    }

    default int deleteByClientId(Long clientId) {
        return delete(new LambdaQueryWrapperX<LawClientFollowDO>()
                .eq(LawClientFollowDO::getClientId, clientId));
    }

}
