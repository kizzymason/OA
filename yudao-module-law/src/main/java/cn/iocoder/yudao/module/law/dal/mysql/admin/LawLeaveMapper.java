package cn.iocoder.yudao.module.law.dal.mysql.admin;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawLeaveDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;

/**
 * 请假申请 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawLeaveMapper extends BaseMapperX<LawLeaveDO> {

    default PageResult<LawLeaveDO> selectPage(PageParam pageParam, Long applyUserId, Integer leaveType,
                                              Integer status, LocalDateTime[] startTime, Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawLeaveDO>()
                .eqIfPresent(LawLeaveDO::getApplyUserId, applyUserId)
                .eqIfPresent(LawLeaveDO::getLeaveType, leaveType)
                .eqIfPresent(LawLeaveDO::getStatus, status)
                .eqIfPresent(LawLeaveDO::getOfficeId, officeId)
                .betweenIfPresent(LawLeaveDO::getStartTime, startTime)
                .orderByDesc(LawLeaveDO::getId));
    }

}
