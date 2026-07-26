package cn.iocoder.yudao.module.law.service.cases;

import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.progress.LawCaseProgressSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule.LawCaseSchedulePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule.LawCaseScheduleSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.task.LawCaseTaskPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.task.LawCaseTaskSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseProgressDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseScheduleDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseTaskDO;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseMapper;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseProgressMapper;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseScheduleMapper;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseTaskMapper;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseTaskStatusEnum;
import cn.iocoder.yudao.module.law.enums.cases.LawScheduleTypeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 案件在线协作 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LawCaseCollaborationServiceImpl implements LawCaseCollaborationService {

    /**
     * 日程状态：待办 / 已完成
     */
    private static final Integer SCHEDULE_TODO = 1;
    private static final Integer SCHEDULE_DONE = 2;

    @Resource
    private LawCaseProgressMapper progressMapper;
    @Resource
    private LawCaseTaskMapper taskMapper;
    @Resource
    private LawCaseScheduleMapper scheduleMapper;
    @Resource
    private LawCaseMapper caseMapper;
    @Resource
    private LawDataScopeProvider dataScopeProvider;

    // ========== 办案进展 ==========

    @Override
    public Long createProgress(LawCaseProgressSaveReqVO reqVO, Long userId) {
        validateCaseExists(reqVO.getCaseId());
        LawCaseProgressDO progress = BeanUtils.toBean(reqVO, LawCaseProgressDO.class);
        progress.setId(null);
        progress.setUserId(userId);
        if (progress.getHappenTime() == null) {
            progress.setHappenTime(LocalDateTime.now());
        }
        if (progress.getProgressType() == null) {
            progress.setProgressType(1);
        }
        progressMapper.insert(progress);
        // 回写案件的最后进展时间，驱动"久未更新案件"预警
        caseMapper.updateById(new LawCaseDO().setId(reqVO.getCaseId())
                .setLastProgressTime(LocalDateTime.now()));
        return progress.getId();
    }

    @Override
    public void deleteProgress(Long id) {
        if (progressMapper.selectById(id) == null) {
            throw exception(CASE_PROGRESS_NOT_EXISTS);
        }
        progressMapper.deleteById(id);
    }

    @Override
    public PageResult<LawCaseProgressDO> getProgressPage(PageParam pageParam, Long caseId, Integer progressType) {
        return progressMapper.selectPageByCaseId(pageParam, caseId, progressType);
    }

    // ========== 案件任务 ==========

    @Override
    public Long createTask(LawCaseTaskSaveReqVO reqVO, Long userId) {
        validateCaseExists(reqVO.getCaseId());
        LawCaseTaskDO task = BeanUtils.toBean(reqVO, LawCaseTaskDO.class);
        task.setId(null);
        task.setAssignerUserId(userId);
        task.setStatus(ObjUtil.defaultIfNull(reqVO.getStatus(), LawCaseTaskStatusEnum.TODO.getStatus()));
        task.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        taskMapper.insert(task);
        return task.getId();
    }

    @Override
    public void updateTask(LawCaseTaskSaveReqVO reqVO) {
        validateTaskExists(reqVO.getId());
        taskMapper.updateById(BeanUtils.toBean(reqVO, LawCaseTaskDO.class));
    }

    @Override
    public void finishTask(Long id, String result) {
        validateTaskExists(id);
        taskMapper.updateById(new LawCaseTaskDO().setId(id)
                .setStatus(LawCaseTaskStatusEnum.DONE.getStatus())
                .setFinishTime(LocalDateTime.now()).setResult(result));
    }

    @Override
    public void deleteTask(Long id) {
        validateTaskExists(id);
        taskMapper.deleteById(id);
    }

    private void validateTaskExists(Long id) {
        if (taskMapper.selectById(id) == null) {
            throw exception(CASE_TASK_NOT_EXISTS);
        }
    }

    @Override
    public PageResult<LawCaseTaskDO> getTaskPage(LawCaseTaskPageReqVO pageReqVO) {
        return taskMapper.selectPage(pageReqVO);
    }

    @Override
    public Long getTodoTaskCount(Long userId) {
        return taskMapper.selectTodoCountByUserId(userId);
    }

    // ========== 日程与法定期限 ==========

    @Override
    public Long createSchedule(LawCaseScheduleSaveReqVO reqVO, Long userId) {
        LawCaseScheduleDO schedule = BeanUtils.toBean(reqVO, LawCaseScheduleDO.class);
        schedule.setId(null);
        schedule.setStatus(ObjUtil.defaultIfNull(reqVO.getStatus(), SCHEDULE_TODO));
        schedule.setRemindStatus(Boolean.FALSE);
        if (schedule.getOwnerUserId() == null) {
            schedule.setOwnerUserId(userId);
        }
        // 未显式指定时，按日程类型判定是否为关键期限
        if (schedule.getCritical() == null) {
            schedule.setCritical(isCriticalType(reqVO.getScheduleType()));
        }
        schedule.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        scheduleMapper.insert(schedule);
        return schedule.getId();
    }

    private Boolean isCriticalType(Integer scheduleType) {
        return Arrays.stream(LawScheduleTypeEnum.values())
                .filter(item -> item.getType().equals(scheduleType))
                .map(LawScheduleTypeEnum::getCritical)
                .findFirst().orElse(Boolean.FALSE);
    }

    @Override
    public void updateSchedule(LawCaseScheduleSaveReqVO reqVO) {
        validateScheduleExists(reqVO.getId());
        scheduleMapper.updateById(BeanUtils.toBean(reqVO, LawCaseScheduleDO.class));
    }

    @Override
    public void finishSchedule(Long id) {
        validateScheduleExists(id);
        scheduleMapper.updateById(new LawCaseScheduleDO().setId(id)
                .setStatus(SCHEDULE_DONE).setFinishTime(LocalDateTime.now()));
    }

    @Override
    public void deleteSchedule(Long id) {
        validateScheduleExists(id);
        scheduleMapper.deleteById(id);
    }

    private void validateScheduleExists(Long id) {
        if (scheduleMapper.selectById(id) == null) {
            throw exception(CASE_SCHEDULE_NOT_EXISTS);
        }
    }

    @Override
    public PageResult<LawCaseScheduleDO> getSchedulePage(LawCaseSchedulePageReqVO pageReqVO) {
        return scheduleMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawCaseScheduleDO> getScheduleListByTimeRange(LocalDateTime startTime, LocalDateTime endTime,
                                                              Long ownerUserId) {
        return scheduleMapper.selectListByTimeRange(startTime, endTime, ownerUserId);
    }

    @Override
    public List<LawCaseScheduleDO> getDeadlineAlertList(Integer days) {
        int alertDays = ObjUtil.defaultIfNull(days, 7);
        return scheduleMapper.selectRemindList(LocalDateTime.now().plusDays(alertDays));
    }

    private void validateCaseExists(Long caseId) {
        if (caseMapper.selectById(caseId) == null) {
            throw exception(CASE_NOT_EXISTS);
        }
    }

}
