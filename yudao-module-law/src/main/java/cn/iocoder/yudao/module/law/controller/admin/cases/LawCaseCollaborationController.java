package cn.iocoder.yudao.module.law.controller.admin.cases;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.progress.LawCaseProgressSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule.LawCaseSchedulePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule.LawCaseScheduleSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.task.LawCaseTaskPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.task.LawCaseTaskSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseProgressDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseScheduleDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseTaskDO;
import cn.iocoder.yudao.module.law.service.cases.LawCaseCollaborationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 案件在线协作：办案进展时间轴、案件任务、开庭与法定期限日程
 */
@Tag(name = "管理后台 - 案件协作")
@RestController
@RequestMapping("/law/case-collaboration")
@Validated
public class LawCaseCollaborationController {

    @Resource
    private LawCaseCollaborationService collaborationService;

    // ========== 办案进展 ==========

    @PostMapping("/progress/create")
    @Operation(summary = "新增办案进展/团队讨论")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Long> createProgress(@Valid @RequestBody LawCaseProgressSaveReqVO reqVO) {
        return success(collaborationService.createProgress(reqVO, getLoginUserId()));
    }

    @DeleteMapping("/progress/delete")
    @Operation(summary = "删除办案进展")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> deleteProgress(@RequestParam("id") Long id) {
        collaborationService.deleteProgress(id);
        return success(true);
    }

    @GetMapping("/progress/page")
    @Operation(summary = "获得办案进展分页（时间轴）")
    @PreAuthorize("@ss.hasPermission('law:case:query')")
    public CommonResult<PageResult<LawCaseProgressDO>> getProgressPage(
            @Valid PageParam pageParam,
            @RequestParam("caseId") Long caseId,
            @RequestParam(value = "progressType", required = false) Integer progressType) {
        return success(collaborationService.getProgressPage(pageParam, caseId, progressType));
    }

    // ========== 案件任务 ==========

    @PostMapping("/task/create")
    @Operation(summary = "创建案件任务")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Long> createTask(@Valid @RequestBody LawCaseTaskSaveReqVO reqVO) {
        return success(collaborationService.createTask(reqVO, getLoginUserId()));
    }

    @PutMapping("/task/update")
    @Operation(summary = "更新案件任务")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> updateTask(@Valid @RequestBody LawCaseTaskSaveReqVO reqVO) {
        collaborationService.updateTask(reqVO);
        return success(true);
    }

    @PutMapping("/task/finish")
    @Operation(summary = "完成案件任务")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> finishTask(@RequestParam("id") Long id,
                                            @RequestParam(value = "result", required = false) String result) {
        collaborationService.finishTask(id, result);
        return success(true);
    }

    @DeleteMapping("/task/delete")
    @Operation(summary = "删除案件任务")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> deleteTask(@RequestParam("id") Long id) {
        collaborationService.deleteTask(id);
        return success(true);
    }

    @GetMapping("/task/page")
    @Operation(summary = "获得案件任务分页")
    @PreAuthorize("@ss.hasPermission('law:case:query')")
    public CommonResult<PageResult<LawCaseTaskDO>> getTaskPage(@Valid LawCaseTaskPageReqVO pageReqVO) {
        return success(collaborationService.getTaskPage(pageReqVO));
    }

    @GetMapping("/task/my-todo-count")
    @Operation(summary = "获得我的待办任务数")
    public CommonResult<Long> getMyTodoTaskCount() {
        return success(collaborationService.getTodoTaskCount(getLoginUserId()));
    }

    // ========== 日程与法定期限 ==========

    @PostMapping("/schedule/create")
    @Operation(summary = "创建案件日程/法定期限")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Long> createSchedule(@Valid @RequestBody LawCaseScheduleSaveReqVO reqVO) {
        return success(collaborationService.createSchedule(reqVO, getLoginUserId()));
    }

    @PutMapping("/schedule/update")
    @Operation(summary = "更新案件日程")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> updateSchedule(@Valid @RequestBody LawCaseScheduleSaveReqVO reqVO) {
        collaborationService.updateSchedule(reqVO);
        return success(true);
    }

    @PutMapping("/schedule/finish")
    @Operation(summary = "完成案件日程")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> finishSchedule(@RequestParam("id") Long id) {
        collaborationService.finishSchedule(id);
        return success(true);
    }

    @DeleteMapping("/schedule/delete")
    @Operation(summary = "删除案件日程")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> deleteSchedule(@RequestParam("id") Long id) {
        collaborationService.deleteSchedule(id);
        return success(true);
    }

    @GetMapping("/schedule/page")
    @Operation(summary = "获得案件日程分页")
    @PreAuthorize("@ss.hasPermission('law:case:query')")
    public CommonResult<PageResult<LawCaseScheduleDO>> getSchedulePage(
            @Valid LawCaseSchedulePageReqVO pageReqVO) {
        return success(collaborationService.getSchedulePage(pageReqVO));
    }

    @GetMapping("/schedule/calendar")
    @Operation(summary = "获得日历视图的日程列表")
    public CommonResult<List<LawCaseScheduleDO>> getScheduleCalendar(
            @RequestParam("startTime") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
            LocalDateTime startTime,
            @RequestParam("endTime") @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
            LocalDateTime endTime,
            @RequestParam(value = "ownerUserId", required = false) Long ownerUserId) {
        return success(collaborationService.getScheduleListByTimeRange(startTime, endTime, ownerUserId));
    }

    @GetMapping("/schedule/deadline-alert")
    @Operation(summary = "获得临近到期的关键期限（开庭/举证/上诉等）")
    public CommonResult<List<LawCaseScheduleDO>> getDeadlineAlert(
            @RequestParam(value = "days", defaultValue = "7") Integer days) {
        return success(collaborationService.getDeadlineAlertList(days));
    }

}
