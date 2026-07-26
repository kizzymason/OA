package cn.iocoder.yudao.module.law.dal.mysql.notice;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingAttendeeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 会议参会人与签到 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawMeetingAttendeeMapper extends BaseMapperX<LawMeetingAttendeeDO> {

    default List<LawMeetingAttendeeDO> selectListByMeetingId(Long meetingId) {
        return selectList(LawMeetingAttendeeDO::getMeetingId, meetingId);
    }

    default LawMeetingAttendeeDO selectByMeetingIdAndUserId(Long meetingId, Long userId) {
        return selectOne(LawMeetingAttendeeDO::getMeetingId, meetingId,
                LawMeetingAttendeeDO::getUserId, userId);
    }

    default List<LawMeetingAttendeeDO> selectListByUserId(Long userId) {
        return selectList(LawMeetingAttendeeDO::getUserId, userId);
    }

    default Long selectSignCountByMeetingId(Long meetingId) {
        return selectCount(new LambdaQueryWrapperX<LawMeetingAttendeeDO>()
                .eq(LawMeetingAttendeeDO::getMeetingId, meetingId)
                .eq(LawMeetingAttendeeDO::getAttendStatus, 3));
    }

    default int deleteByMeetingId(Long meetingId) {
        return delete(new LambdaQueryWrapperX<LawMeetingAttendeeDO>()
                .eq(LawMeetingAttendeeDO::getMeetingId, meetingId));
    }

}
