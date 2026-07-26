package cn.iocoder.yudao.module.law.dal.mysql.client;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientContactDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 客户联系人 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawClientContactMapper extends BaseMapperX<LawClientContactDO> {

    default List<LawClientContactDO> selectListByClientId(Long clientId) {
        return selectList(LawClientContactDO::getClientId, clientId);
    }

    default int deleteByClientId(Long clientId) {
        return delete(new LambdaQueryWrapperX<LawClientContactDO>()
                .eq(LawClientContactDO::getClientId, clientId));
    }

}
