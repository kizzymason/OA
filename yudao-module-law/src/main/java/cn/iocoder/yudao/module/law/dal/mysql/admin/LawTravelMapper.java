package cn.iocoder.yudao.module.law.dal.mysql.admin;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawTravelDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 出差申请 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawTravelMapper extends BaseMapperX<LawTravelDO> {

    default PageResult<LawTravelDO> selectPage(PageParam pageParam, Long applyUserId, Integer status,
                                               Long caseId, LocalDateTime[] startTime, Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawTravelDO>()
                .eqIfPresent(LawTravelDO::getApplyUserId, applyUserId)
                .eqIfPresent(LawTravelDO::getStatus, status)
                .eqIfPresent(LawTravelDO::getCaseId, caseId)
                .eqIfPresent(LawTravelDO::getOfficeId, officeId)
                .betweenIfPresent(LawTravelDO::getStartTime, startTime)
                .orderByDesc(LawTravelDO::getId));
    }

}
