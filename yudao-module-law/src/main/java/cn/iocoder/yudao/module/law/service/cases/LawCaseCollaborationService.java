package cn.iocoder.yudao.module.law.service.cases;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.progress.LawCaseProgressSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule.LawCaseSchedulePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule.LawCaseScheduleSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.task.LawCaseTaskPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.task.LawCaseTaskSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseProgressDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseScheduleDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseTaskDO;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 案件在线协作 Service 接口
 *
 * @author 芋道源码
 */
public interface LawCaseCollaborationService {

    // ========== 办案进展 ==========

    Long createProgress(@Valid LawCaseProgressSaveReqVO reqVO, Long userId);

    void deleteProgress(Long id);

    PageResult<LawCaseProgressDO> getProgressPage(PageParam pageParam, Long caseId, Integer progressType);

    // ========== 案件任务 ==========

    Long createTask(@Valid LawCaseTaskSaveReqVO reqVO, Long userId);

    void updateTask(@Valid LawCaseTaskSaveReqVO reqVO);

    void finishTask(Long id, String result);

    void deleteTask(Long id);

    PageResult<LawCaseTaskDO> getTaskPage(LawCaseTaskPageReqVO pageReqVO);

    Long getTodoTaskCount(Long userId);

    // ========== 日程与法定期限 ==========

    Long createSchedule(@Valid LawCaseScheduleSaveReqVO reqVO, Long userId);

    void updateSchedule(@Valid LawCaseScheduleSaveReqVO reqVO);

    void finishSchedule(Long id);

    void deleteSchedule(Long id);

    PageResult<LawCaseScheduleDO> getSchedulePage(LawCaseSchedulePageReqVO pageReqVO);

    List<LawCaseScheduleDO> getScheduleListByTimeRange(LocalDateTime startTime, LocalDateTime endTime,
                                                       Long ownerUserId);

    /**
     * 获得临近到期的关键期限
     *
     * @param days 提前天数
     */
    List<LawCaseScheduleDO> getDeadlineAlertList(Integer days);

}
