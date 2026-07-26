package cn.iocoder.yudao.module.law.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinAccountDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 财务账户 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFinAccountMapper extends BaseMapperX<LawFinAccountDO> {

    default LawFinAccountDO selectByAccountNo(String accountNo) {
        return selectOne(LawFinAccountDO::getAccountNo, accountNo);
    }

    default List<LawFinAccountDO> selectList(String name, Integer accountType, Integer status) {
        return selectList(new LambdaQueryWrapperX<LawFinAccountDO>()
                .likeIfPresent(LawFinAccountDO::getName, name)
                .eqIfPresent(LawFinAccountDO::getAccountType, accountType)
                .eqIfPresent(LawFinAccountDO::getStatus, status)
                .orderByDesc(LawFinAccountDO::getId));
    }

}
