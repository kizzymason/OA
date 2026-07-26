package cn.iocoder.yudao.module.law.service.notice;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingAttendeeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawNoticeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawNoticeReadDO;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 律所通知与会议 Service 接口
 *
 * @author 芋道源码
 */
public interface LawNoticeService {

    // ========== 通知公告 ==========

    Long createNotice(@Valid LawNoticeDO notice, Long userId);

    void updateNotice(@Valid LawNoticeDO notice);

    void deleteNotice(Long id);

    /**
     * 发布通知：按发布范围展开应读人员，生成已读回执待办
     */
    void publishNotice(Long id, Long userId);

    /**
     * 撤回通知
     */
    void revokeNotice(Long id);

    LawNoticeDO getNotice(Long id);

    PageResult<LawNoticeDO> getNoticePage(PageParam pageParam, String title, Integer noticeType,
                                          Integer status, Integer scope);

    /**
     * 我的通知（含已读状态）
     */
    PageResult<LawNoticeReadDO> getMyNoticePage(PageParam pageParam, Long userId, Boolean readStatus);

    /**
     * 标记已读
     */
    void readNotice(Long noticeId, Long userId, String receiptContent);

    Long getUnreadNoticeCount(Long userId);

    List<LawNoticeReadDO> getNoticeReadList(Long noticeId);

    // ========== 会议 ==========

    Long createMeeting(@Valid LawMeetingDO meeting, List<Long> attendeeUserIds, Long userId);

    void updateMeeting(@Valid LawMeetingDO meeting, List<Long> attendeeUserIds);

    void deleteMeeting(Long id);

    /**
     * 发布会议通知
     */
    void publishMeeting(Long id);

    void updateMeetingStatus(Long id, Integer status);

    /**
     * 律师会议签到
     */
    void signMeeting(Long meetingId, Long userId, Integer signType, String location, String ip);

    /**
     * 参会人请假
     */
    void leaveMeeting(Long meetingId, Long userId, String reason);

    /**
     * 发布会议纪要
     */
    void publishMinutes(Long id, String minutes, String attachments);

    LawMeetingDO getMeeting(Long id);

    PageResult<LawMeetingDO> getMeetingPage(PageParam pageParam, String title, Integer meetingType,
                                            Integer status, Long hostUserId, LocalDateTime[] startTime,
                                            Long officeId);

    List<LawMeetingAttendeeDO> getAttendeeListByMeetingId(Long meetingId);

}
