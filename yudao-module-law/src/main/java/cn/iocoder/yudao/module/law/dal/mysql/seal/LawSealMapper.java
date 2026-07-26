package cn.iocoder.yudao.module.law.dal.mysql.seal;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 印章台账 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawSealMapper extends BaseMapperX<LawSealDO> {

    default LawSealDO selectByName(String name) {
        return selectOne(LawSealDO::getName, name);
    }

    default PageResult<LawSealDO> selectPage(PageParam pageParam, String name, Integer sealType,
                                             Integer status, Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawSealDO>()
                .likeIfPresent(LawSealDO::getName, name)
                .eqIfPresent(LawSealDO::getSealType, sealType)
                .eqIfPresent(LawSealDO::getStatus, status)
                .eqIfPresent(LawSealDO::getOfficeId, officeId)
                .orderByDesc(LawSealDO::getId));
    }

    default List<LawSealDO> selectListByKeeperUserId(Long keeperUserId) {
        return selectList(LawSealDO::getKeeperUserId, keeperUserId);
    }

}
