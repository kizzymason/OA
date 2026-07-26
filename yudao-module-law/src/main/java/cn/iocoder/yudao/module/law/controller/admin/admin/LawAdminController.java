package cn.iocoder.yudao.module.law.controller.admin.admin;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawAttendanceDO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawLeaveDO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawTravelDO;
import cn.iocoder.yudao.module.law.service.admin.LawAdminService;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 行政管理：请假、出差、考勤签到
 */
@Tag(name = "管理后台 - 行政管理")
@RestController
@RequestMapping("/law/admin")
@Validated
public class LawAdminController {

    @Resource
    private LawAdminService adminService;

    // ========== 请假 ==========

    @PostMapping("/leave/create")
    @Operation(summary = "创建请假申请")
    @PreAuthorize("@ss.hasPermission('law:leave:create')")
    public CommonResult<Long> createLeave(@Valid @RequestBody LawLeaveDO leave) {
        return success(adminService.createLeave(leave, getLoginUserId()));
    }

    @PutMapping("/leave/update")
    @Operation(summary = "更新请假申请")
    @PreAuthorize("@ss.hasPermission('law:leave:update')")
    public CommonResult<Boolean> updateLeave(@Valid @RequestBody LawLeaveDO leave) {
        adminService.updateLeave(leave);
        return success(true);
    }

    @DeleteMapping("/leave/delete")
    @Operation(summary = "删除请假申请")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:leave:delete')")
    public CommonResult<Boolean> deleteLeave(@RequestParam("id") Long id) {
        adminService.deleteLeave(id);
        return success(true);
    }

    @PutMapping("/leave/submit")
    @Operation(summary = "提交请假审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:leave:update')")
    public CommonResult<Boolean> submitLeave(@RequestParam("id") Long id) {
        adminService.submitLeave(id, getLoginUserId());
        return success(true);
    }

    @GetMapping("/leave/get")
    @Operation(summary = "获得请假申请")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:leave:query')")
    public CommonResult<LawLeaveDO> getLeave(@RequestParam("id") Long id) {
        return success(adminService.getLeave(id));
    }

    @GetMapping("/leave/page")
    @Operation(summary = "获得请假申请分页")
    @PreAuthorize("@ss.hasPermission('law:leave:query')")
    public CommonResult<PageResult<LawLeaveDO>> getLeavePage(
            @Valid PageParam pageParam,
            @RequestParam(value = "applyUserId", required = false) Long applyUserId,
            @RequestParam(value = "leaveType", required = false) Integer leaveType,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "startTime", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND) LocalDateTime[] startTime,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(adminService.getLeavePage(pageParam, applyUserId, leaveType, status, startTime, officeId));
    }

    // ========== 出差 ==========

    @PostMapping("/travel/create")
    @Operation(summary = "创建出差申请")
    @PreAuthorize("@ss.hasPermission('law:travel:create')")
    public CommonResult<Long> createTravel(@Valid @RequestBody LawTravelDO travel) {
        return success(adminService.createTravel(travel, getLoginUserId()));
    }

    @PutMapping("/travel/update")
    @Operation(summary = "更新出差申请")
    @PreAuthorize("@ss.hasPermission('law:travel:update')")
    public CommonResult<Boolean> updateTravel(@Valid @RequestBody LawTravelDO travel) {
        adminService.updateTravel(travel);
        return success(true);
    }

    @DeleteMapping("/travel/delete")
    @Operation(summary = "删除出差申请")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:travel:delete')")
    public CommonResult<Boolean> deleteTravel(@RequestParam("id") Long id) {
        adminService.deleteTravel(id);
        return success(true);
    }

    @PutMapping("/travel/submit")
    @Operation(summary = "提交出差审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:travel:update')")
    public CommonResult<Boolean> submitTravel(@RequestParam("id") Long id) {
        adminService.submitTravel(id, getLoginUserId());
        return success(true);
    }

    @GetMapping("/travel/get")
    @Operation(summary = "获得出差申请")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:travel:query')")
    public CommonResult<LawTravelDO> getTravel(@RequestParam("id") Long id) {
        return success(adminService.getTravel(id));
    }

    @GetMapping("/travel/page")
    @Operation(summary = "获得出差申请分页")
    @PreAuthorize("@ss.hasPermission('law:travel:query')")
    public CommonResult<PageResult<LawTravelDO>> getTravelPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "applyUserId", required = false) Long applyUserId,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "caseId", required = false) Long caseId,
            @RequestParam(value = "startTime", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND) LocalDateTime[] startTime,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(adminService.getTravelPage(pageParam, applyUserId, status, caseId, startTime, officeId));
    }

    // ========== 考勤签到 ==========

    @PostMapping("/attendance/sign-in")
    @Operation(summary = "上班签到")
    public CommonResult<Long> signIn(@RequestParam(value = "location", required = false) String location,
                                     @RequestParam(value = "longitude", required = false) String longitude,
                                     @RequestParam(value = "latitude", required = false) String latitude) {
        return success(adminService.signIn(getLoginUserId(), location, longitude, latitude));
    }

    @PostMapping("/attendance/sign-out")
    @Operation(summary = "下班签退")
    public CommonResult<Boolean> signOut(@RequestParam(value = "location", required = false) String location) {
        adminService.signOut(getLoginUserId(), location);
        return success(true);
    }

    @GetMapping("/attendance/today")
    @Operation(summary = "获得我今日的考勤")
    public CommonResult<LawAttendanceDO> getTodayAttendance() {
        return success(adminService.getTodayAttendance(getLoginUserId()));
    }

    @GetMapping("/attendance/page")
    @Operation(summary = "获得考勤记录分页")
    @PreAuthorize("@ss.hasPermission('law:attendance:query')")
    public CommonResult<PageResult<LawAttendanceDO>> getAttendancePage(
            @Valid PageParam pageParam,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "attendanceStatus", required = false) Integer attendanceStatus,
            @RequestParam(value = "attendanceDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate[] attendanceDate,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(adminService.getAttendancePage(pageParam, userId, attendanceStatus,
                attendanceDate, officeId));
    }

    @GetMapping("/attendance/list")
    @Operation(summary = "获得考勤记录列表（用于月度考勤表）")
    @PreAuthorize("@ss.hasPermission('law:attendance:query')")
    public CommonResult<List<LawAttendanceDO>> getAttendanceList(
            @RequestParam("startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(value = "userId", required = false) Long userId) {
        return success(adminService.getAttendanceListByDateRange(startDate, endDate, userId));
    }

    /**
     * 预留：签到 IP 记录，供后续风控使用
     */
    @SuppressWarnings("unused")
    private String getClientIp(HttpServletRequest request) {
        return ServletUtils.getClientIP(request);
    }

}
