package cn.iocoder.yudao.module.law.dal.mysql.notice;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 律所会议 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawMeetingMapper extends BaseMapperX<LawMeetingDO> {

    default PageResult<LawMeetingDO> selectPage(PageParam pageParam, String title, Integer meetingType,
                                                Integer status, Long hostUserId, LocalDateTime[] startTime,
                                                Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawMeetingDO>()
                .likeIfPresent(LawMeetingDO::getTitle, title)
                .eqIfPresent(LawMeetingDO::getMeetingType, meetingType)
                .eqIfPresent(LawMeetingDO::getStatus, status)
                .eqIfPresent(LawMeetingDO::getHostUserId, hostUserId)
                .eqIfPresent(LawMeetingDO::getOfficeId, officeId)
                .betweenIfPresent(LawMeetingDO::getStartTime, startTime)
                .orderByDesc(LawMeetingDO::getStartTime));
    }

    default List<LawMeetingDO> selectListByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return selectList(new LambdaQueryWrapperX<LawMeetingDO>()
                .betweenIfPresent(LawMeetingDO::getStartTime, startTime, endTime)
                .orderByAsc(LawMeetingDO::getStartTime));
    }

}
