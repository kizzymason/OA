package cn.iocoder.yudao.module.law.dal.mysql.client;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.client.vo.LawClientPageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 客户 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawClientMapper extends BaseMapperX<LawClientDO> {

    default LawClientDO selectByName(String name) {
        return selectOne(LawClientDO::getName, name);
    }

    default PageResult<LawClientDO> selectPage(LawClientPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawClientDO>()
                .likeIfPresent(LawClientDO::getName, reqVO.getName())
                .likeIfPresent(LawClientDO::getClientNo, reqVO.getClientNo())
                .likeIfPresent(LawClientDO::getPhone, reqVO.getPhone())
                .eqIfPresent(LawClientDO::getClientType, reqVO.getClientType())
                .eqIfPresent(LawClientDO::getLevel, reqVO.getLevel())
                .eqIfPresent(LawClientDO::getSource, reqVO.getSource())
                .eqIfPresent(LawClientDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(LawClientDO::getOfficeId, reqVO.getOfficeId())
                .eqIfPresent(LawClientDO::getBlacklist, reqVO.getBlacklist())
                .likeIfPresent(LawClientDO::getIndustry, reqVO.getIndustry())
                .betweenIfPresent(LawClientDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(LawClientDO::getId));
    }

    /**
     * 利冲检索：按归一化名称查找黑名单客户
     */
    default List<LawClientDO> selectBlacklistByNames(Collection<String> normalizedNames) {
        return selectList(new LambdaQueryWrapperX<LawClientDO>()
                .eq(LawClientDO::getBlacklist, true)
                .in(LawClientDO::getNameNormalized, normalizedNames));
    }

    default List<LawClientDO> selectListByIds(Collection<Long> ids) {
        return selectList(LawClientDO::getId, ids);
    }

}
