package cn.iocoder.yudao.module.law.service.flow;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.instance.LawFlowInstancePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskAddSignReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskApproveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskTransferReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowInstanceDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowRecordDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowTaskDO;
import cn.iocoder.yudao.module.law.service.flow.bo.LawFlowStartReqBO;

import javax.validation.Valid;
import java.util.List;

/**
 * 审批流程引擎 Service 接口
 *
 * 律所 OA 所有业务单据（利冲审查、立案、报销、用章、请假、出差、付款、开票、结算）
 * 统一走这套引擎，实现"流程审批标准化"；而流程的节点、审批人、条件均可在后台配置，
 * 实现"可自定义"。
 *
 * @author 芋道源码
 */
public interface LawFlowService {

    /**
     * 发起审批流程
     *
     * @param reqBO 发起信息
     * @return 流程实例编号
     */
    Long startFlow(@Valid LawFlowStartReqBO reqBO);

    /**
     * 审批同意
     *
     * @param userId 当前用户编号
     * @param reqVO  审批信息
     */
    void approveTask(Long userId, @Valid LawFlowTaskApproveReqVO reqVO);

    /**
     * 审批驳回
     *
     * @param userId 当前用户编号
     * @param reqVO  审批信息
     */
    void rejectTask(Long userId, @Valid LawFlowTaskApproveReqVO reqVO);

    /**
     * 转办：把任务交给他人处理
     *
     * @param userId 当前用户编号
     * @param reqVO  转办信息
     */
    void transferTask(Long userId, @Valid LawFlowTaskTransferReqVO reqVO);

    /**
     * 加签：在当前节点追加审批人
     *
     * @param userId 当前用户编号
     * @param reqVO  加签信息
     */
    void addSignTask(Long userId, @Valid LawFlowTaskAddSignReqVO reqVO);

    /**
     * 发起人撤回审批
     *
     * @param userId     当前用户编号
     * @param instanceId 流程实例编号
     * @param reason     撤回原因
     */
    void withdrawInstance(Long userId, Long instanceId, String reason);

    /**
     * 处理超时任务，由定时任务调用
     *
     * @return 处理的任务数量
     */
    int handleTimeoutTasks();

    // ==================== 查询 ====================

    LawFlowInstanceDO getFlowInstance(Long id);

    /**
     * 获得业务单据当前的流程实例
     */
    LawFlowInstanceDO getFlowInstanceByBiz(Integer bizType, Long bizId);

    PageResult<LawFlowInstanceDO> getFlowInstancePage(LawFlowInstancePageReqVO pageReqVO);

    List<LawFlowTaskDO> getTaskListByInstanceId(Long instanceId);

    List<LawFlowRecordDO> getRecordListByInstanceId(Long instanceId);

    LawFlowTaskDO getFlowTask(Long id);

    /**
     * 我的待办分页
     */
    PageResult<LawFlowTaskDO> getTodoTaskPage(LawFlowTaskPageReqVO pageReqVO, Long userId);

    /**
     * 我的已办分页
     */
    PageResult<LawFlowTaskDO> getDoneTaskPage(LawFlowTaskPageReqVO pageReqVO, Long userId);

    /**
     * 我的待办数量，用于首页红点
     */
    Long getTodoTaskCount(Long userId);

    /**
     * 获得流程实例当前待审批人的用户编号列表
     */
    List<Long> getCurrentAssigneeUserIds(Long instanceId);

}
