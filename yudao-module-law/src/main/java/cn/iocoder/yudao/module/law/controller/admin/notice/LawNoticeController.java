package cn.iocoder.yudao.module.law.controller.admin.notice;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.law.controller.admin.notice.vo.meeting.LawMeetingSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingAttendeeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawNoticeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawNoticeReadDO;
import cn.iocoder.yudao.module.law.service.notice.LawNoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 律所通知与会议
 *
 * 通知支持全所 / 指定分所 / 部门 / 人员 / 角色多维度发布，带已读回执统计；
 * 会议支持参会人自动展开、二维码/定位签到与会议纪要发布。
 */
@Tag(name = "管理后台 - 通知与会议")
@RestController
@RequestMapping("/law/notice")
@Validated
public class LawNoticeController {

    @Resource
    private LawNoticeService noticeService;

    // ========== 通知公告 ==========

    @PostMapping("/create")
    @Operation(summary = "创建通知公告")
    @PreAuthorize("@ss.hasPermission('law:notice:create')")
    public CommonResult<Long> createNotice(@Valid @RequestBody LawNoticeDO notice) {
        return success(noticeService.createNotice(notice, getLoginUserId()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新通知公告")
    @PreAuthorize("@ss.hasPermission('law:notice:update')")
    public CommonResult<Boolean> updateNotice(@Valid @RequestBody LawNoticeDO notice) {
        noticeService.updateNotice(notice);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除通知公告")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:notice:delete')")
    public CommonResult<Boolean> deleteNotice(@RequestParam("id") Long id) {
        noticeService.deleteNotice(id);
        return success(true);
    }

    @PutMapping("/publish")
    @Operation(summary = "发布通知（按范围展开应读人员）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:notice:publish')")
    public CommonResult<Boolean> publishNotice(@RequestParam("id") Long id) {
        noticeService.publishNotice(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/revoke")
    @Operation(summary = "撤回通知")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:notice:publish')")
    public CommonResult<Boolean> revokeNotice(@RequestParam("id") Long id) {
        noticeService.revokeNotice(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得通知公告")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<LawNoticeDO> getNotice(@RequestParam("id") Long id) {
        return success(noticeService.getNotice(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得通知公告分页")
    @PreAuthorize("@ss.hasPermission('law:notice:query')")
    public CommonResult<PageResult<LawNoticeDO>> getNoticePage(
            @Valid PageParam pageParam,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "noticeType", required = false) Integer noticeType,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "scope", required = false) Integer scope) {
        return success(noticeService.getNoticePage(pageParam, title, noticeType, status, scope));
    }

    @GetMapping("/my-page")
    @Operation(summary = "获得我的通知分页")
    public CommonResult<PageResult<LawNoticeReadDO>> getMyNoticePage(
            @Valid PageParam pageParam,
            @RequestParam(value = "readStatus", required = false) Boolean readStatus) {
        return success(noticeService.getMyNoticePage(pageParam, getLoginUserId(), readStatus));
    }

    @PutMapping("/read")
    @Operation(summary = "标记通知已读")
    public CommonResult<Boolean> readNotice(@RequestParam("noticeId") Long noticeId,
                                            @RequestParam(value = "receiptContent", required = false)
                                            String receiptContent) {
        noticeService.readNotice(noticeId, getLoginUserId(), receiptContent);
        return success(true);
    }

    @GetMapping("/unread-count")
    @Operation(summary = "获得我的未读通知数")
    public CommonResult<Long> getUnreadCount() {
        return success(noticeService.getUnreadNoticeCount(getLoginUserId()));
    }

    @GetMapping("/read-list")
    @Operation(summary = "获得通知的已读回执列表")
    @Parameter(name = "noticeId", description = "通知编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:notice:query')")
    public CommonResult<List<LawNoticeReadDO>> getNoticeReadList(@RequestParam("noticeId") Long noticeId) {
        return success(noticeService.getNoticeReadList(noticeId));
    }

    // ========== 会议 ==========

    @PostMapping("/meeting/create")
    @Operation(summary = "创建会议")
    @PreAuthorize("@ss.hasPermission('law:meeting:create')")
    public CommonResult<Long> createMeeting(@Valid @RequestBody LawMeetingSaveReqVO reqVO) {
        return success(noticeService.createMeeting(reqVO.getMeeting(), reqVO.getAttendeeUserIds(),
                getLoginUserId()));
    }

    @PutMapping("/meeting/update")
    @Operation(summary = "更新会议")
    @PreAuthorize("@ss.hasPermission('law:meeting:update')")
    public CommonResult<Boolean> updateMeeting(@Valid @RequestBody LawMeetingSaveReqVO reqVO) {
        noticeService.updateMeeting(reqVO.getMeeting(), reqVO.getAttendeeUserIds());
        return success(true);
    }

    @DeleteMapping("/meeting/delete")
    @Operation(summary = "删除会议")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:meeting:delete')")
    public CommonResult<Boolean> deleteMeeting(@RequestParam("id") Long id) {
        noticeService.deleteMeeting(id);
        return success(true);
    }

    @PutMapping("/meeting/publish")
    @Operation(summary = "发布会议通知")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:meeting:update')")
    public CommonResult<Boolean> publishMeeting(@RequestParam("id") Long id) {
        noticeService.publishMeeting(id);
        return success(true);
    }

    @PutMapping("/meeting/update-status")
    @Operation(summary = "更新会议状态")
    @PreAuthorize("@ss.hasPermission('law:meeting:update')")
    public CommonResult<Boolean> updateMeetingStatus(@RequestParam("id") Long id,
                                                     @RequestParam("status") Integer status) {
        noticeService.updateMeetingStatus(id, status);
        return success(true);
    }

    @PostMapping("/meeting/sign")
    @Operation(summary = "会议签到")
    public CommonResult<Boolean> signMeeting(@RequestParam("meetingId") Long meetingId,
                                             @RequestParam(value = "signType", defaultValue = "1") Integer signType,
                                             @RequestParam(value = "location", required = false) String location,
                                             HttpServletRequest request) {
        noticeService.signMeeting(meetingId, getLoginUserId(), signType, location,
                ServletUtils.getClientIP(request));
        return success(true);
    }

    @PostMapping("/meeting/leave")
    @Operation(summary = "会议请假")
    public CommonResult<Boolean> leaveMeeting(@RequestParam("meetingId") Long meetingId,
                                              @RequestParam(value = "reason", required = false) String reason) {
        noticeService.leaveMeeting(meetingId, getLoginUserId(), reason);
        return success(true);
    }

    @PutMapping("/meeting/minutes")
    @Operation(summary = "发布会议纪要")
    @PreAuthorize("@ss.hasPermission('law:meeting:update')")
    public CommonResult<Boolean> publishMinutes(@RequestParam("id") Long id,
                                                @RequestParam("minutes") String minutes,
                                                @RequestParam(value = "attachments", required = false)
                                                String attachments) {
        noticeService.publishMinutes(id, minutes, attachments);
        return success(true);
    }

    @GetMapping("/meeting/get")
    @Operation(summary = "获得会议")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<LawMeetingDO> getMeeting(@RequestParam("id") Long id) {
        return success(noticeService.getMeeting(id));
    }

    @GetMapping("/meeting/attendee-list")
    @Operation(summary = "获得会议参会人与签到情况")
    @Parameter(name = "meetingId", description = "会议编号", required = true)
    public CommonResult<List<LawMeetingAttendeeDO>> getAttendeeList(@RequestParam("meetingId") Long meetingId) {
        return success(noticeService.getAttendeeListByMeetingId(meetingId));
    }

    @GetMapping("/meeting/page")
    @Operation(summary = "获得会议分页")
    public CommonResult<PageResult<LawMeetingDO>> getMeetingPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "meetingType", required = false) Integer meetingType,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "hostUserId", required = false) Long hostUserId,
            @RequestParam(value = "startTime", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND) LocalDateTime[] startTime,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(noticeService.getMeetingPage(pageParam, title, meetingType, status, hostUserId,
                startTime, officeId));
    }

}
