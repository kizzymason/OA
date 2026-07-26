package cn.iocoder.yudao.module.law.service.admin;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCasePageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawAttendanceDO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawLeaveDO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawTravelDO;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawAttendanceMapper;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawLeaveMapper;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawTravelMapper;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseMapper;
import cn.iocoder.yudao.module.law.dal.redis.no.LawNoRedisDAO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseStatusEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.service.flow.LawFlowService;
import cn.iocoder.yudao.module.law.service.flow.bo.LawFlowStartReqBO;
import cn.iocoder.yudao.module.law.service.flow.handler.LawFlowBizHandler;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 行政管理 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawAdminServiceImpl implements LawAdminService {

    /**
     * 考勤状态：正常
     */
    private static final Integer ATTENDANCE_NORMAL = 1;

    @Resource
    private LawLeaveMapper leaveMapper;
    @Resource
    private LawTravelMapper travelMapper;
    @Resource
    private LawAttendanceMapper attendanceMapper;
    @Resource
    private LawCaseMapper caseMapper;

    @Resource
    private LawNoRedisDAO noRedisDAO;
    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    @Lazy
    private LawFlowService flowService;

    // ========== 请假 ==========

    @Override
    public Long createLeave(LawLeaveDO leave, Long userId) {
        validateDateRange(leave.getStartTime(), leave.getEndTime(), LEAVE_DATE_ERROR);
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        leave.setId(null);
        leave.setLeaveNo(noRedisDAO.generate(LawNoRedisDAO.LEAVE_NO_PREFIX));
        leave.setApplyUserId(userId);
        leave.setApplyDeptId(user != null ? user.getDeptId() : null);
        leave.setStatus(LawAuditStatusEnum.DRAFT.getStatus());
        leave.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        // 快照请假期间的在办案件数，供审批人判断是否需要安排交接
        leave.setRunningCaseCount(Math.toIntExact(countRunningCase(userId)));
        leaveMapper.insert(leave);
        return leave.getId();
    }

    /**
     * 统计某律师的在办案件数
     *
     * 律师请假期间若有在办案件而无人交接，可能造成开庭、举证期限漏办，
     * 因此把它作为审批的重要参考信息一并提交。
     */
    private Long countRunningCase(Long userId) {
        LawCasePageReqVO reqVO = new LawCasePageReqVO();
        reqVO.setLeaderUserId(userId);
        reqVO.setStatus(LawCaseStatusEnum.PROCESSING.getStatus());
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        return caseMapper.selectPage(reqVO).getTotal();
    }

    @Override
    public void updateLeave(LawLeaveDO leave) {
        LawLeaveDO old = validateLeaveExists(leave.getId());
        if (!LawAuditStatusEnum.isDraft(old.getStatus())) {
            throw exception(LEAVE_NOT_DRAFT);
        }
        validateDateRange(leave.getStartTime(), leave.getEndTime(), LEAVE_DATE_ERROR);
        leaveMapper.updateById(leave);
    }

    @Override
    public void deleteLeave(Long id) {
        LawLeaveDO leave = validateLeaveExists(id);
        if (!LawAuditStatusEnum.isDraft(leave.getStatus())) {
            throw exception(LEAVE_NOT_DRAFT);
        }
        leaveMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitLeave(Long id, Long userId) {
        LawLeaveDO leave = validateLeaveExists(id);
        if (!LawAuditStatusEnum.isDraft(leave.getStatus())) {
            throw exception(LEAVE_NOT_DRAFT);
        }
        Map<String, Object> variables = new HashMap<>();
        variables.put("days", leave.getDays());
        variables.put("leaveType", leave.getLeaveType());
        variables.put("runningCaseCount", leave.getRunningCaseCount());
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.LEAVE.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("请假申请：{} 天", leave.getDays()))
                .setAmount(leave.getDays())
                .setStartUserId(userId)
                .setVariables(variables));
        leaveMapper.updateById(new LawLeaveDO().setId(id)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus()).setFlowInstanceId(instanceId));
    }

    @Override
    public void updateLeaveStatus(Long id, Integer status, String reason) {
        if (leaveMapper.selectById(id) == null) {
            log.error("[updateLeaveStatus][请假申请({}) 不存在]", id);
            return;
        }
        leaveMapper.updateById(new LawLeaveDO().setId(id).setStatus(status));
    }

    private LawLeaveDO validateLeaveExists(Long id) {
        LawLeaveDO leave = leaveMapper.selectById(id);
        if (leave == null) {
            throw exception(LEAVE_NOT_EXISTS);
        }
        return leave;
    }

    @Override
    public LawLeaveDO getLeave(Long id) {
        return leaveMapper.selectById(id);
    }

    @Override
    public PageResult<LawLeaveDO> getLeavePage(PageParam pageParam, Long applyUserId, Integer leaveType,
                                               Integer status, LocalDateTime[] startTime, Long officeId) {
        return leaveMapper.selectPage(pageParam, applyUserId, leaveType, status, startTime, officeId);
    }

    // ========== 出差 ==========

    @Override
    public Long createTravel(LawTravelDO travel, Long userId) {
        validateDateRange(travel.getStartTime(), travel.getEndTime(), TRAVEL_DATE_ERROR);
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        travel.setId(null);
        travel.setTravelNo(noRedisDAO.generate(LawNoRedisDAO.TRAVEL_NO_PREFIX));
        travel.setApplyUserId(userId);
        travel.setApplyDeptId(user != null ? user.getDeptId() : null);
        travel.setStatus(LawAuditStatusEnum.DRAFT.getStatus());
        travel.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        travelMapper.insert(travel);
        return travel.getId();
    }

    @Override
    public void updateTravel(LawTravelDO travel) {
        LawTravelDO old = validateTravelExists(travel.getId());
        if (!LawAuditStatusEnum.isDraft(old.getStatus())) {
            throw exception(TRAVEL_NOT_DRAFT);
        }
        validateDateRange(travel.getStartTime(), travel.getEndTime(), TRAVEL_DATE_ERROR);
        travelMapper.updateById(travel);
    }

    @Override
    public void deleteTravel(Long id) {
        LawTravelDO travel = validateTravelExists(id);
        if (!LawAuditStatusEnum.isDraft(travel.getStatus())) {
            throw exception(TRAVEL_NOT_DRAFT);
        }
        travelMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitTravel(Long id, Long userId) {
        LawTravelDO travel = validateTravelExists(id);
        if (!LawAuditStatusEnum.isDraft(travel.getStatus())) {
            throw exception(TRAVEL_NOT_DRAFT);
        }
        Map<String, Object> variables = new HashMap<>();
        variables.put("days", travel.getDays());
        variables.put("caseId", travel.getCaseId());
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.TRAVEL.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("出差申请：{} → {}", travel.getDeparture(), travel.getDestination()))
                .setAmount(travel.getBudgetAmount())
                .setStartUserId(userId)
                .setVariables(variables));
        travelMapper.updateById(new LawTravelDO().setId(id)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus()).setFlowInstanceId(instanceId));
    }

    @Override
    public void updateTravelStatus(Long id, Integer status, String reason) {
        if (travelMapper.selectById(id) == null) {
            log.error("[updateTravelStatus][出差申请({}) 不存在]", id);
            return;
        }
        travelMapper.updateById(new LawTravelDO().setId(id).setStatus(status));
    }

    private LawTravelDO validateTravelExists(Long id) {
        LawTravelDO travel = travelMapper.selectById(id);
        if (travel == null) {
            throw exception(TRAVEL_NOT_EXISTS);
        }
        return travel;
    }

    private void validateDateRange(LocalDateTime startTime, LocalDateTime endTime,
                                   cn.iocoder.yudao.framework.common.exception.ErrorCode errorCode) {
        if (startTime != null && endTime != null && endTime.isBefore(startTime)) {
            throw exception(errorCode);
        }
    }

    @Override
    public LawTravelDO getTravel(Long id) {
        return travelMapper.selectById(id);
    }

    @Override
    public PageResult<LawTravelDO> getTravelPage(PageParam pageParam, Long applyUserId, Integer status,
                                                 Long caseId, LocalDateTime[] startTime, Long officeId) {
        return travelMapper.selectPage(pageParam, applyUserId, status, caseId, startTime, officeId);
    }

    // ========== 考勤签到 ==========

    @Override
    public Long signIn(Long userId, String location, String longitude, String latitude) {
        LocalDate today = LocalDate.now();
        LawAttendanceDO attendance = attendanceMapper.selectByUserIdAndDate(userId, today);
        if (attendance != null && attendance.getSignInTime() != null) {
            throw exception(ATTENDANCE_ALREADY_SIGN);
        }
        LocalDateTime now = LocalDateTime.now();
        if (attendance == null) {
            attendance = new LawAttendanceDO()
                    .setUserId(userId).setAttendanceDate(today)
                    .setSignInTime(now).setSignInLocation(location)
                    .setSignInLongitude(longitude).setSignInLatitude(latitude)
                    .setAttendanceStatus(ATTENDANCE_NORMAL);
            attendance.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
            attendanceMapper.insert(attendance);
            return attendance.getId();
        }
        attendanceMapper.updateById(new LawAttendanceDO().setId(attendance.getId())
                .setSignInTime(now).setSignInLocation(location)
                .setSignInLongitude(longitude).setSignInLatitude(latitude));
        return attendance.getId();
    }

    @Override
    public void signOut(Long userId, String location) {
        LocalDate today = LocalDate.now();
        LawAttendanceDO attendance = attendanceMapper.selectByUserIdAndDate(userId, today);
        LocalDateTime now = LocalDateTime.now();
        if (attendance == null) {
            attendance = new LawAttendanceDO()
                    .setUserId(userId).setAttendanceDate(today)
                    .setSignOutTime(now).setSignOutLocation(location)
                    .setAttendanceStatus(ATTENDANCE_NORMAL);
            attendance.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
            attendanceMapper.insert(attendance);
            return;
        }
        // 计算当日工作时长
        BigDecimal workHours = null;
        if (attendance.getSignInTime() != null) {
            long minutes = Duration.between(attendance.getSignInTime(), now).toMinutes();
            workHours = BigDecimal.valueOf(minutes)
                    .divide(BigDecimal.valueOf(60), 2, java.math.RoundingMode.HALF_UP);
        }
        attendanceMapper.updateById(new LawAttendanceDO().setId(attendance.getId())
                .setSignOutTime(now).setSignOutLocation(location).setWorkHours(workHours));
    }

    @Override
    public LawAttendanceDO getTodayAttendance(Long userId) {
        return attendanceMapper.selectByUserIdAndDate(userId, LocalDate.now());
    }

    @Override
    public PageResult<LawAttendanceDO> getAttendancePage(PageParam pageParam, Long userId, Integer attendanceStatus,
                                                         LocalDate[] attendanceDate, Long officeId) {
        return attendanceMapper.selectPage(pageParam, userId, attendanceStatus, attendanceDate, officeId);
    }

    @Override
    public List<LawAttendanceDO> getAttendanceListByDateRange(LocalDate startDate, LocalDate endDate, Long userId) {
        return attendanceMapper.selectListByDateRange(startDate, endDate, userId);
    }

    /**
     * 请假审批回调处理器
     */
    @Service
    public static class LawLeaveFlowHandler implements LawFlowBizHandler {

        @Resource
        @Lazy
        private LawAdminService adminService;

        @Override
        public Integer getBizType() {
            return LawFlowBizTypeEnum.LEAVE.getType();
        }

        @Override
        public void onFlowFinish(Long bizId, Integer status, String reason) {
            adminService.updateLeaveStatus(bizId, status, reason);
        }

    }

    /**
     * 出差审批回调处理器
     */
    @Service
    public static class LawTravelFlowHandler implements LawFlowBizHandler {

        @Resource
        @Lazy
        private LawAdminService adminService;

        @Override
        public Integer getBizType() {
            return LawFlowBizTypeEnum.TRAVEL.getType();
        }

        @Override
        public void onFlowFinish(Long bizId, Integer status, String reason) {
            adminService.updateTravelStatus(bizId, status, reason);
        }

    }

}
