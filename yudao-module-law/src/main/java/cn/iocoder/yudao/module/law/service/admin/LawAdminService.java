package cn.iocoder.yudao.module.law.service.admin;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawAttendanceDO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawLeaveDO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawTravelDO;

import javax.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 行政管理（请假、出差、考勤） Service 接口
 *
 * @author 芋道源码
 */
public interface LawAdminService {

    // ========== 请假 ==========

    Long createLeave(@Valid LawLeaveDO leave, Long userId);

    void updateLeave(@Valid LawLeaveDO leave);

    void deleteLeave(Long id);

    void submitLeave(Long id, Long userId);

    void updateLeaveStatus(Long id, Integer status, String reason);

    LawLeaveDO getLeave(Long id);

    PageResult<LawLeaveDO> getLeavePage(PageParam pageParam, Long applyUserId, Integer leaveType,
                                        Integer status, LocalDateTime[] startTime, Long officeId);

    // ========== 出差 ==========

    Long createTravel(@Valid LawTravelDO travel, Long userId);

    void updateTravel(@Valid LawTravelDO travel);

    void deleteTravel(Long id);

    void submitTravel(Long id, Long userId);

    void updateTravelStatus(Long id, Integer status, String reason);

    LawTravelDO getTravel(Long id);

    PageResult<LawTravelDO> getTravelPage(PageParam pageParam, Long applyUserId, Integer status,
                                          Long caseId, LocalDateTime[] startTime, Long officeId);

    // ========== 考勤签到 ==========

    /**
     * 上班签到
     */
    Long signIn(Long userId, String location, String longitude, String latitude);

    /**
     * 下班签退
     */
    void signOut(Long userId, String location);

    LawAttendanceDO getTodayAttendance(Long userId);

    PageResult<LawAttendanceDO> getAttendancePage(PageParam pageParam, Long userId, Integer attendanceStatus,
                                                  LocalDate[] attendanceDate, Long officeId);

    List<LawAttendanceDO> getAttendanceListByDateRange(LocalDate startDate, LocalDate endDate, Long userId);

}
