package cn.iocoder.yudao.module.law.service.notice;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawStaffDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingAttendeeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawNoticeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawNoticeReadDO;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawStaffMapper;
import cn.iocoder.yudao.module.law.dal.mysql.notice.LawMeetingAttendeeMapper;
import cn.iocoder.yudao.module.law.dal.mysql.notice.LawMeetingMapper;
import cn.iocoder.yudao.module.law.dal.mysql.notice.LawNoticeMapper;
import cn.iocoder.yudao.module.law.dal.mysql.notice.LawNoticeReadMapper;
import cn.iocoder.yudao.module.law.enums.notice.LawMeetingStatusEnum;
import cn.iocoder.yudao.module.law.enums.notice.LawNoticeScopeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawOfficeContextHolder;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import cn.iocoder.yudao.module.system.api.permission.PermissionApi;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 律所通知与会议 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawNoticeServiceImpl implements LawNoticeService {

    /**
     * 通知状态：草稿 / 已发布 / 已撤回
     */
    private static final Integer NOTICE_DRAFT = 0;
    private static final Integer NOTICE_PUBLISHED = 1;
    private static final Integer NOTICE_REVOKED = 2;

    /**
     * 参会状态：已请假 / 已签到
     */
    private static final Integer ATTEND_LEAVE = 2;
    private static final Integer ATTEND_SIGNED = 3;

    /**
     * 参会范围：全所 / 本分所 / 指定人员
     */
    private static final Integer ATTENDEE_SCOPE_ALL = 1;
    private static final Integer ATTENDEE_SCOPE_OFFICE = 2;

    @Resource
    private LawNoticeMapper noticeMapper;
    @Resource
    private LawNoticeReadMapper noticeReadMapper;
    @Resource
    private LawMeetingMapper meetingMapper;
    @Resource
    private LawMeetingAttendeeMapper meetingAttendeeMapper;
    @Resource
    private LawStaffMapper staffMapper;

    @Resource
    private LawOfficeService officeService;
    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private PermissionApi permissionApi;

    // ========== 通知公告 ==========

    @Override
    public Long createNotice(LawNoticeDO notice, Long userId) {
        notice.setId(null);
        notice.setPublishUserId(userId);
        notice.setPublishOfficeId(dataScopeProvider.getLoginUserOfficeId());
        notice.setStatus(ObjUtil.defaultIfNull(notice.getStatus(), NOTICE_DRAFT));
        notice.setReadCount(0);
        notice.setTotalCount(0);
        noticeMapper.insert(notice);
        return notice.getId();
    }

    @Override
    public void updateNotice(LawNoticeDO notice) {
        LawNoticeDO old = validateNoticeExists(notice.getId());
        if (NOTICE_PUBLISHED.equals(old.getStatus())) {
            throw exception(NOTICE_ALREADY_PUBLISHED);
        }
        noticeMapper.updateById(notice);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotice(Long id) {
        LawNoticeDO notice = validateNoticeExists(id);
        if (NOTICE_PUBLISHED.equals(notice.getStatus())) {
            throw exception(NOTICE_ALREADY_PUBLISHED);
        }
        noticeMapper.deleteById(id);
        noticeReadMapper.deleteByNoticeId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishNotice(Long id, Long userId) {
        LawNoticeDO notice = validateNoticeExists(id);
        // 1. 依据发布范围展开应读人员
        List<LawStaffDO> staffList = resolveNoticeStaff(notice);
        noticeReadMapper.deleteByNoticeId(id);
        if (CollUtil.isNotEmpty(staffList)) {
            List<LawNoticeReadDO> reads = convertList(staffList, staff -> new LawNoticeReadDO()
                    .setNoticeId(id).setUserId(staff.getUserId())
                    .setUserOfficeId(staff.getOfficeId()).setReadStatus(Boolean.FALSE));
            noticeReadMapper.insertBatch(reads);
        }
        // 2. 更新通知状态
        noticeMapper.updateById(new LawNoticeDO().setId(id)
                .setStatus(NOTICE_PUBLISHED)
                .setPublishTime(LocalDateTime.now())
                .setPublishUserId(userId)
                .setTotalCount(staffList.size())
                .setReadCount(0));
    }

    /**
     * 解析通知的应读人员
     *
     * 全所通知需要跨分所展开，因此查询人事档案时忽略分所隔离。
     */
    private List<LawStaffDO> resolveNoticeStaff(LawNoticeDO notice) {
        return LawOfficeContextHolder.executeIgnore(() -> {
            // 全所
            if (LawNoticeScopeEnum.isAll(notice.getScope())) {
                return staffMapper.selectList();
            }
            // 指定分所：含各分所的下属机构
            if (LawNoticeScopeEnum.OFFICE.getScope().equals(notice.getScope())) {
                Set<Long> officeIds = new LinkedHashSet<>();
                if (CollUtil.isNotEmpty(notice.getOfficeIds())) {
                    notice.getOfficeIds().forEach(officeId ->
                            officeIds.addAll(officeService.getChildOfficeIds(officeId)));
                }
                return officeIds.isEmpty() ? Collections.<LawStaffDO>emptyList()
                        : staffMapper.selectList(LawStaffDO::getOfficeId, officeIds);
            }
            // 指定人员
            if (LawNoticeScopeEnum.USER.getScope().equals(notice.getScope())) {
                return CollUtil.isEmpty(notice.getUserIds()) ? Collections.<LawStaffDO>emptyList()
                        : staffMapper.selectListByUserIds(notice.getUserIds());
            }
            // 指定角色
            if (LawNoticeScopeEnum.ROLE.getScope().equals(notice.getScope())) {
                if (CollUtil.isEmpty(notice.getRoleIds())) {
                    return Collections.<LawStaffDO>emptyList();
                }
                Set<Long> userIds = permissionApi.getUserRoleIdListByRoleIds(notice.getRoleIds());
                return CollUtil.isEmpty(userIds) ? Collections.<LawStaffDO>emptyList()
                        : staffMapper.selectListByUserIds(userIds);
            }
            return Collections.<LawStaffDO>emptyList();
        });
    }

    @Override
    public void revokeNotice(Long id) {
        validateNoticeExists(id);
        noticeMapper.updateById(new LawNoticeDO().setId(id).setStatus(NOTICE_REVOKED));
    }

    private LawNoticeDO validateNoticeExists(Long id) {
        LawNoticeDO notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw exception(NOTICE_NOT_EXISTS);
        }
        return notice;
    }

    @Override
    public LawNoticeDO getNotice(Long id) {
        return noticeMapper.selectById(id);
    }

    @Override
    public PageResult<LawNoticeDO> getNoticePage(PageParam pageParam, String title, Integer noticeType,
                                                 Integer status, Integer scope) {
        return noticeMapper.selectPage(pageParam, title, noticeType, status, scope);
    }

    @Override
    public PageResult<LawNoticeReadDO> getMyNoticePage(PageParam pageParam, Long userId, Boolean readStatus) {
        return noticeReadMapper.selectPageByUserId(pageParam, userId, readStatus);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void readNotice(Long noticeId, Long userId, String receiptContent) {
        LawNoticeReadDO read = noticeReadMapper.selectByNoticeIdAndUserId(noticeId, userId);
        if (read == null) {
            log.warn("[readNotice][用户({}) 不在通知({}) 的应读范围内]", userId, noticeId);
            return;
        }
        if (Boolean.TRUE.equals(read.getReadStatus())) {
            return;
        }
        noticeReadMapper.updateById(new LawNoticeReadDO().setId(read.getId())
                .setReadStatus(Boolean.TRUE).setReadTime(LocalDateTime.now())
                .setReceiptContent(receiptContent));
        // 刷新已读人数
        Long readCount = noticeReadMapper.selectReadCountByNoticeId(noticeId);
        noticeMapper.updateById(new LawNoticeDO().setId(noticeId)
                .setReadCount(Math.toIntExact(readCount)));
    }

    @Override
    public Long getUnreadNoticeCount(Long userId) {
        return noticeReadMapper.selectUnreadCountByUserId(userId);
    }

    @Override
    public List<LawNoticeReadDO> getNoticeReadList(Long noticeId) {
        return noticeReadMapper.selectListByNoticeId(noticeId);
    }

    // ========== 会议 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMeeting(LawMeetingDO meeting, List<Long> attendeeUserIds, Long userId) {
        validateMeetingTime(meeting);
        meeting.setId(null);
        meeting.setOrganizerUserId(userId);
        meeting.setStatus(ObjUtil.defaultIfNull(meeting.getStatus(), LawMeetingStatusEnum.DRAFT.getStatus()));
        meeting.setSignCount(0);
        meeting.setLeaveCount(0);
        meeting.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        meetingMapper.insert(meeting);
        saveAttendees(meeting, attendeeUserIds);
        return meeting.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMeeting(LawMeetingDO meeting, List<Long> attendeeUserIds) {
        LawMeetingDO old = validateMeetingExists(meeting.getId());
        if (!LawMeetingStatusEnum.isDraft(old.getStatus())
                && !LawMeetingStatusEnum.PUBLISHED.getStatus().equals(old.getStatus())) {
            throw exception(MEETING_STATUS_NOT_ALLOW);
        }
        validateMeetingTime(meeting);
        meetingMapper.updateById(meeting);
        if (attendeeUserIds != null) {
            meetingAttendeeMapper.deleteByMeetingId(meeting.getId());
            LawMeetingDO merged = meetingMapper.selectById(meeting.getId());
            saveAttendees(merged, attendeeUserIds);
        }
    }

    private void validateMeetingTime(LawMeetingDO meeting) {
        if (meeting.getStartTime() != null && meeting.getEndTime() != null
                && meeting.getEndTime().isBefore(meeting.getStartTime())) {
            throw exception(MEETING_TIME_ERROR);
        }
    }

    /**
     * 保存参会人。参会范围为全所/本分所时，自动展开人员，无需逐个勾选。
     */
    private void saveAttendees(LawMeetingDO meeting, List<Long> attendeeUserIds) {
        List<LawStaffDO> staffList;
        if (ObjUtil.equal(meeting.getAttendeeScope(), ATTENDEE_SCOPE_ALL)) {
            staffList = LawOfficeContextHolder.executeIgnore(() -> staffMapper.selectList());
        } else if (ObjUtil.equal(meeting.getAttendeeScope(), ATTENDEE_SCOPE_OFFICE)) {
            staffList = staffMapper.selectListByOfficeId(meeting.getOfficeId());
        } else {
            if (CollUtil.isEmpty(attendeeUserIds)) {
                throw exception(MEETING_ATTENDEE_EMPTY);
            }
            staffList = LawOfficeContextHolder.executeIgnore(
                    () -> staffMapper.selectListByUserIds(attendeeUserIds));
        }
        if (CollUtil.isEmpty(staffList)) {
            throw exception(MEETING_ATTENDEE_EMPTY);
        }
        List<LawMeetingAttendeeDO> attendees = convertList(staffList, staff -> new LawMeetingAttendeeDO()
                .setMeetingId(meeting.getId()).setUserId(staff.getUserId())
                .setUserOfficeId(staff.getOfficeId())
                .setAttendeeRole(ObjUtil.equal(staff.getUserId(), meeting.getHostUserId()) ? 2 : 1)
                .setRequired(Boolean.TRUE).setAttendStatus(0));
        meetingAttendeeMapper.insertBatch(attendees);
        meetingMapper.updateById(new LawMeetingDO().setId(meeting.getId())
                .setTotalCount(attendees.size()));
    }

    @Override
    public void deleteMeeting(Long id) {
        LawMeetingDO meeting = validateMeetingExists(id);
        if (!LawMeetingStatusEnum.isDraft(meeting.getStatus())) {
            throw exception(MEETING_STATUS_NOT_ALLOW);
        }
        meetingMapper.deleteById(id);
        meetingAttendeeMapper.deleteByMeetingId(id);
    }

    @Override
    public void publishMeeting(Long id) {
        validateMeetingExists(id);
        meetingMapper.updateById(new LawMeetingDO().setId(id)
                .setStatus(LawMeetingStatusEnum.PUBLISHED.getStatus()));
    }

    @Override
    public void updateMeetingStatus(Long id, Integer status) {
        validateMeetingExists(id);
        meetingMapper.updateById(new LawMeetingDO().setId(id).setStatus(status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signMeeting(Long meetingId, Long userId, Integer signType, String location, String ip) {
        LawMeetingDO meeting = validateMeetingExists(meetingId);
        // 1. 会议状态需允许签到
        if (!LawMeetingStatusEnum.canSign(meeting.getStatus())) {
            throw exception(MEETING_SIGN_NOT_OPEN);
        }
        // 2. 签到时间窗校验
        LocalDateTime now = LocalDateTime.now();
        if (meeting.getSignStartTime() != null && now.isBefore(meeting.getSignStartTime())) {
            throw exception(MEETING_SIGN_NOT_OPEN);
        }
        if (meeting.getSignEndTime() != null && now.isAfter(meeting.getSignEndTime())) {
            throw exception(MEETING_SIGN_NOT_OPEN);
        }
        // 3. 必须是参会人
        LawMeetingAttendeeDO attendee = meetingAttendeeMapper.selectByMeetingIdAndUserId(meetingId, userId);
        if (attendee == null) {
            throw exception(MEETING_NOT_ATTENDEE);
        }
        if (ATTEND_SIGNED.equals(attendee.getAttendStatus())) {
            throw exception(MEETING_ALREADY_SIGN);
        }
        meetingAttendeeMapper.updateById(new LawMeetingAttendeeDO().setId(attendee.getId())
                .setAttendStatus(ATTEND_SIGNED).setSignTime(now)
                .setSignType(signType).setSignLocation(location).setSignIp(ip));
        // 4. 刷新实到人数
        Long signCount = meetingAttendeeMapper.selectSignCountByMeetingId(meetingId);
        meetingMapper.updateById(new LawMeetingDO().setId(meetingId)
                .setSignCount(Math.toIntExact(signCount)));
    }

    @Override
    public void leaveMeeting(Long meetingId, Long userId, String reason) {
        LawMeetingAttendeeDO attendee = meetingAttendeeMapper.selectByMeetingIdAndUserId(meetingId, userId);
        if (attendee == null) {
            throw exception(MEETING_NOT_ATTENDEE);
        }
        meetingAttendeeMapper.updateById(new LawMeetingAttendeeDO().setId(attendee.getId())
                .setAttendStatus(ATTEND_LEAVE).setLeaveReason(reason));
    }

    @Override
    public void publishMinutes(Long id, String minutes, String attachments) {
        validateMeetingExists(id);
        meetingMapper.updateById(new LawMeetingDO().setId(id)
                .setMinutes(minutes).setAttachments(attachments)
                .setMinutesTime(LocalDateTime.now())
                .setStatus(LawMeetingStatusEnum.FINISHED.getStatus()));
    }

    private LawMeetingDO validateMeetingExists(Long id) {
        LawMeetingDO meeting = meetingMapper.selectById(id);
        if (meeting == null) {
            throw exception(MEETING_NOT_EXISTS);
        }
        return meeting;
    }

    @Override
    public LawMeetingDO getMeeting(Long id) {
        return meetingMapper.selectById(id);
    }

    @Override
    public PageResult<LawMeetingDO> getMeetingPage(PageParam pageParam, String title, Integer meetingType,
                                                   Integer status, Long hostUserId, LocalDateTime[] startTime,
                                                   Long officeId) {
        return meetingMapper.selectPage(pageParam, title, meetingType, status, hostUserId, startTime, officeId);
    }

    @Override
    public List<LawMeetingAttendeeDO> getAttendeeListByMeetingId(Long meetingId) {
        return meetingAttendeeMapper.selectListByMeetingId(meetingId);
    }

    /**
     * 消除 AdminUserApi 的未使用告警：预留给后续的站内信推送
     */
    @SuppressWarnings("unused")
    private AdminUserRespDTO getUser(Long userId) {
        return adminUserApi.getUser(userId);
    }

}
