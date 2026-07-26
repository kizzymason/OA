package cn.iocoder.yudao.module.law.service.flow;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.instance.LawFlowInstancePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskAddSignReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskApproveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskTransferReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.*;
import cn.iocoder.yudao.module.law.dal.mysql.flow.*;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.flow.*;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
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
import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 审批流程引擎 Service 实现类
 *
 * <h3>引擎工作流程</h3>
 * <pre>
 * 发起 startFlow
 *   ├─ 按 bizType + 发起人分所 + 优先级，匹配一套流程定义
 *   ├─ 创建流程实例，写入流程变量（金额、天数等）
 *   └─ 进入第一个"条件命中"的节点，为解析出的每位审批人创建待办任务
 *
 * 审批 approveTask
 *   ├─ 标记任务已同意
 *   ├─ 按节点类型判断本节点是否已完成
 *   │    · 或签/单人：一人同意即完成，其余任务自动取消
 *   │    · 会签：全部同意才完成
 *   │    · 依次：按 sequenceOrder 逐个激活下一位
 *   └─ 节点完成 → 寻找下一个条件命中的节点；无后续节点 → 流程通过，回调业务
 *
 * 驳回 rejectTask
 *   └─ 按流程定义的 rejectHandleType：回到发起人（流程结束）或回退到上一节点
 * </pre>
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawFlowServiceImpl implements LawFlowService {

    /**
     * 驳回处理方式：回到发起人
     */
    private static final Integer REJECT_TO_START = 1;
    /**
     * 驳回处理方式：回到上一节点
     */
    private static final Integer REJECT_TO_PREV = 2;

    /**
     * 审批人为空的处理方式：自动通过
     */
    private static final Integer EMPTY_AUTO_APPROVE = 1;
    /**
     * 审批人为空的处理方式：转交上级（分所主任）
     */
    private static final Integer EMPTY_TO_LEADER = 2;

    /**
     * 超时处理方式：自动通过
     */
    private static final Integer TIMEOUT_AUTO_APPROVE = 2;

    @Resource
    private LawFlowDefinitionMapper definitionMapper;
    @Resource
    private LawFlowNodeMapper nodeMapper;
    @Resource
    private LawFlowInstanceMapper instanceMapper;
    @Resource
    private LawFlowTaskMapper taskMapper;
    @Resource
    private LawFlowRecordMapper recordMapper;
    @Resource
    private LawFlowCcMapper ccMapper;

    @Resource
    private LawFlowApproverResolver approverResolver;
    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    private AdminUserApi adminUserApi;

    /**
     * 业务回调处理器，由各业务 Service 实现并注册
     */
    @Resource
    @Lazy // 延迟加载，避免业务 Service 与流程引擎的循环依赖
    private List<LawFlowBizHandler> bizHandlers;

    // ==================== 发起 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long startFlow(LawFlowStartReqBO reqBO) {
        // 1. 校验同一业务单据不允许重复发起
        LawFlowInstanceDO running = instanceMapper.selectRunningByBiz(reqBO.getBizType(), reqBO.getBizId());
        if (running != null) {
            throw exception(FLOW_INSTANCE_ALREADY_EXISTS);
        }

        // 2. 匹配流程定义
        Long officeId = dataScopeProvider.getUserOfficeId(reqBO.getStartUserId());
        LawFlowDefinitionDO definition = matchDefinition(reqBO.getBizType(), officeId);
        List<LawFlowNodeDO> nodes = nodeMapper.selectListByDefinitionId(definition.getId());
        if (CollUtil.isEmpty(nodes)) {
            throw exception(FLOW_DEFINITION_NODE_EMPTY);
        }

        // 3. 创建流程实例
        Map<String, Object> variables = reqBO.getVariables() == null
                ? new HashMap<>() : new HashMap<>(reqBO.getVariables());
        if (reqBO.getAmount() != null) {
            variables.put(LawFlowVariableUtils.VAR_AMOUNT, reqBO.getAmount());
        }
        AdminUserRespDTO startUser = adminUserApi.getUser(reqBO.getStartUserId());
        LawFlowInstanceDO instance = new LawFlowInstanceDO()
                .setDefinitionId(definition.getId())
                .setDefinitionName(definition.getName())
                .setDefinitionVersion(definition.getVersion())
                .setBizType(reqBO.getBizType())
                .setBizId(reqBO.getBizId())
                .setBizTitle(reqBO.getBizTitle())
                .setAmount(reqBO.getAmount())
                .setStartUserId(reqBO.getStartUserId())
                .setStartDeptId(startUser != null ? startUser.getDeptId() : null)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus())
                .setVariables(LawFlowVariableUtils.toJson(variables));
        instance.setOfficeId(officeId);
        instanceMapper.insert(instance);

        // 4. 记录发起动作
        saveRecord(instance.getId(), null, "发起申请", reqBO.getStartUserId(),
                startUser != null ? startUser.getNickname() : null,
                LawFlowRecordOperateType.START, "发起", null);

        // 5. 创建抄送
        createCcList(instance.getId(), null, reqBO.getCcUserIds());

        // 6. 进入第一个节点
        enterNextNode(instance, nodes, null, reqBO.getNodeAssignees());

        // 7. 回调业务，回写流程实例编号
        LawFlowBizHandler handler = getBizHandler(reqBO.getBizType());
        if (handler != null) {
            handler.onFlowStart(reqBO.getBizId(), instance.getId());
        }
        return instance.getId();
    }

    /**
     * 匹配流程定义：先按分所专属流程匹配，再回退到全所通用流程
     */
    private LawFlowDefinitionDO matchDefinition(Integer bizType, Long officeId) {
        List<LawFlowDefinitionDO> definitions = definitionMapper.selectListByBizType(
                bizType, CommonStatusEnum.ENABLE.getStatus());
        if (CollUtil.isEmpty(definitions)) {
            throw exception(FLOW_DEFINITION_MATCH_FAIL, LawFlowBizTypeEnum.getNameByType(bizType));
        }
        // 优先匹配指定了当前分所的流程（分所可拥有独立审批链路）
        for (LawFlowDefinitionDO definition : definitions) {
            if (CollUtil.isNotEmpty(definition.getOfficeIds())
                    && officeId != null && definition.getOfficeIds().contains(officeId)) {
                return definition;
            }
        }
        // 回退到全所通用流程
        for (LawFlowDefinitionDO definition : definitions) {
            if (CollUtil.isEmpty(definition.getOfficeIds())) {
                return definition;
            }
        }
        throw exception(FLOW_DEFINITION_MATCH_FAIL, LawFlowBizTypeEnum.getNameByType(bizType));
    }

    /**
     * 流转到下一个满足条件的节点
     *
     * @param instance      流程实例
     * @param nodes         全部节点（按 sort 升序）
     * @param currentSort   当前节点顺序，为空表示从头开始
     * @param nodeAssignees 发起人自选审批人
     */
    private void enterNextNode(LawFlowInstanceDO instance, List<LawFlowNodeDO> nodes,
                               Integer currentSort, Map<Long, List<Long>> nodeAssignees) {
        Map<String, Object> variables = LawFlowVariableUtils.parseVariables(instance.getVariables());
        for (LawFlowNodeDO node : nodes) {
            // 跳过已执行过的节点
            if (currentSort != null && node.getSort() <= currentSort) {
                continue;
            }
            // 条件不满足则跳过该节点，这正是"多级流程自定义"的实现：
            // 例如金额 3000 的报销，只命中"部门负责人"节点，直接跳过"主任审批"节点
            if (!matchNodeCondition(node, instance, variables)) {
                continue;
            }
            // 抄送节点：不产生审批任务，直接继续下一个节点
            if (LawFlowNodeTypeEnum.isCopy(node.getNodeType())) {
                List<Long> ccUserIds = approverResolver.resolve(node, instance,
                        nodeAssignees != null ? nodeAssignees.get(node.getId()) : null);
                createCcList(instance.getId(), node.getId(), ccUserIds);
                saveRecord(instance.getId(), null, node.getName(), null, null,
                        LawFlowRecordOperateType.CC, "抄送", null);
                continue;
            }
            // 解析审批人
            List<Long> assigneeUserIds = approverResolver.resolve(node, instance,
                    nodeAssignees != null ? nodeAssignees.get(node.getId()) : null);
            if (CollUtil.isEmpty(assigneeUserIds)) {
                // 发起人自选但未选择，属于配置/提交错误，直接报错
                if (LawFlowApproverTypeEnum.isStartUserSelect(node.getApproverType())) {
                    throw exception(FLOW_START_USER_SELECT_EMPTY, node.getName());
                }
                // 按节点配置的空审批人策略处理
                if (ObjUtil.equal(node.getEmptyHandleType(), EMPTY_AUTO_APPROVE)) {
                    saveRecord(instance.getId(), null, node.getName(), null, "系统",
                            LawFlowRecordOperateType.AUTO_APPROVE, "自动通过（无审批人）", null);
                    continue;
                }
                if (ObjUtil.equal(node.getEmptyHandleType(), EMPTY_TO_LEADER)) {
                    assigneeUserIds = resolveFallbackLeader(node, instance);
                }
                if (CollUtil.isEmpty(assigneeUserIds)) {
                    throw exception(FLOW_NODE_APPROVER_EMPTY, node.getName());
                }
            }
            // 创建审批任务并更新实例的当前节点
            createTasks(instance, node, assigneeUserIds);
            instanceMapper.updateById(new LawFlowInstanceDO().setId(instance.getId())
                    .setCurrentNodeId(node.getId()).setCurrentNodeName(node.getName())
                    .setCurrentNodeSort(node.getSort()));
            return;
        }
        // 没有后续节点，流程审批通过
        finishInstance(instance, LawAuditStatusEnum.APPROVE.getStatus(), null);
    }

    private List<Long> resolveFallbackLeader(LawFlowNodeDO node, LawFlowInstanceDO instance) {
        LawFlowNodeDO fallback = new LawFlowNodeDO().setId(node.getId()).setName(node.getName())
                .setApproverType(LawFlowApproverTypeEnum.OFFICE_LEADER.getType());
        return approverResolver.resolve(fallback, instance, null);
    }

    /**
     * 判断节点的执行条件是否满足
     */
    private boolean matchNodeCondition(LawFlowNodeDO node, LawFlowInstanceDO instance,
                                       Map<String, Object> variables) {
        if (LawFlowConditionTypeEnum.isAmountRange(node.getConditionType())) {
            return LawFlowVariableUtils.inAmountRange(instance.getAmount(),
                    node.getAmountMin(), node.getAmountMax());
        }
        if (LawFlowConditionTypeEnum.isExpression(node.getConditionType())) {
            return LawFlowVariableUtils.evaluate(node.getConditionExpression(), variables);
        }
        return true;
    }

    /**
     * 为节点的每位审批人创建任务。依次审批时，仅第一位立即生效。
     */
    private void createTasks(LawFlowInstanceDO instance, LawFlowNodeDO node, List<Long> assigneeUserIds) {
        boolean sequential = LawFlowNodeTypeEnum.isSequential(node.getNodeType());
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime timeoutTime = node.getTimeoutHours() != null && node.getTimeoutHours() > 0
                ? now.plusHours(node.getTimeoutHours()) : null;
        List<LawFlowTaskDO> tasks = new ArrayList<>();
        for (int i = 0; i < assigneeUserIds.size(); i++) {
            // 依次审批：只有第一位是待审批，其余先挂起（result 为待审批但 sequenceOrder 控制激活顺序）
            if (sequential && i > 0) {
                continue;
            }
            tasks.add(buildTask(instance, node, assigneeUserIds.get(i), i, now, timeoutTime));
        }
        taskMapper.insertBatch(tasks);
    }

    private LawFlowTaskDO buildTask(LawFlowInstanceDO instance, LawFlowNodeDO node, Long assigneeUserId,
                                    int order, LocalDateTime now, LocalDateTime timeoutTime) {
        return new LawFlowTaskDO()
                .setInstanceId(instance.getId())
                .setNodeId(node.getId())
                .setNodeName(node.getName())
                .setNodeSort(node.getSort())
                .setAssigneeUserId(assigneeUserId)
                .setResult(LawFlowTaskResultEnum.RUNNING.getResult())
                .setCreateTimeReal(now)
                .setTimeoutTime(timeoutTime)
                .setSequenceOrder(order);
    }

    // ==================== 审批 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveTask(Long userId, LawFlowTaskApproveReqVO reqVO) {
        LawFlowTaskDO task = validateTaskRunning(userId, reqVO.getId());
        LawFlowInstanceDO instance = validateInstanceRunning(task.getInstanceId());

        // 1. 更新任务为已同意
        taskMapper.updateById(new LawFlowTaskDO().setId(task.getId())
                .setResult(LawFlowTaskResultEnum.APPROVE.getResult())
                .setOpinion(reqVO.getOpinion())
                .setAttachments(reqVO.getAttachments())
                .setSignatureUrl(reqVO.getSignatureUrl())
                .setEndTime(LocalDateTime.now()));
        saveRecord(instance.getId(), task.getId(), task.getNodeName(), userId, getUserName(userId),
                LawFlowRecordOperateType.APPROVE, "同意", reqVO.getOpinion());

        // 2. 判断节点是否完成
        handleNodeAfterApprove(instance, task);
    }

    private void handleNodeAfterApprove(LawFlowInstanceDO instance, LawFlowTaskDO task) {
        LawFlowNodeDO node = nodeMapper.selectById(task.getNodeId());
        if (node == null) {
            log.error("[handleNodeAfterApprove][任务({}) 的节点({}) 不存在]", task.getId(), task.getNodeId());
            return;
        }
        List<LawFlowTaskDO> nodeTasks = taskMapper.selectListByInstanceIdAndNodeId(
                instance.getId(), node.getId());

        // 情况一：或签 / 单人审批，一人同意即节点通过，其余待办自动取消
        if (LawFlowNodeTypeEnum.isOrSign(node.getNodeType())) {
            cancelRunningTasks(nodeTasks, task.getId());
            moveToNextNode(instance, node);
            return;
        }

        // 情况二：依次审批，激活下一位审批人
        if (LawFlowNodeTypeEnum.isSequential(node.getNodeType())) {
            List<Long> assigneeUserIds = approverResolver.resolve(node, instance, null);
            int nextOrder = task.getSequenceOrder() == null ? 1 : task.getSequenceOrder() + 1;
            if (nextOrder < assigneeUserIds.size()) {
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime timeoutTime = node.getTimeoutHours() != null && node.getTimeoutHours() > 0
                        ? now.plusHours(node.getTimeoutHours()) : null;
                taskMapper.insert(buildTask(instance, node, assigneeUserIds.get(nextOrder),
                        nextOrder, now, timeoutTime));
                return;
            }
            moveToNextNode(instance, node);
            return;
        }

        // 情况三：会签，需要全部审批人都同意
        boolean allApproved = nodeTasks.stream()
                .noneMatch(item -> LawFlowTaskResultEnum.isRunning(item.getResult()));
        if (allApproved) {
            moveToNextNode(instance, node);
        }
    }

    private void moveToNextNode(LawFlowInstanceDO instance, LawFlowNodeDO currentNode) {
        List<LawFlowNodeDO> nodes = nodeMapper.selectListByDefinitionId(instance.getDefinitionId());
        enterNextNode(instance, nodes, currentNode.getSort(), null);
    }

    private void cancelRunningTasks(List<LawFlowTaskDO> nodeTasks, Long excludeTaskId) {
        List<LawFlowTaskDO> updates = new ArrayList<>();
        nodeTasks.forEach(item -> {
            if (!ObjUtil.equal(item.getId(), excludeTaskId)
                    && LawFlowTaskResultEnum.isRunning(item.getResult())) {
                updates.add(new LawFlowTaskDO().setId(item.getId())
                        .setResult(LawFlowTaskResultEnum.CANCEL.getResult())
                        .setEndTime(LocalDateTime.now()));
            }
        });
        if (CollUtil.isNotEmpty(updates)) {
            taskMapper.updateBatch(updates);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectTask(Long userId, LawFlowTaskApproveReqVO reqVO) {
        LawFlowTaskDO task = validateTaskRunning(userId, reqVO.getId());
        LawFlowInstanceDO instance = validateInstanceRunning(task.getInstanceId());

        // 1. 更新任务为已驳回
        taskMapper.updateById(new LawFlowTaskDO().setId(task.getId())
                .setResult(LawFlowTaskResultEnum.REJECT.getResult())
                .setOpinion(reqVO.getOpinion())
                .setAttachments(reqVO.getAttachments())
                .setSignatureUrl(reqVO.getSignatureUrl())
                .setEndTime(LocalDateTime.now()));
        saveRecord(instance.getId(), task.getId(), task.getNodeName(), userId, getUserName(userId),
                LawFlowRecordOperateType.REJECT, "驳回", reqVO.getOpinion());

        // 2. 取消同节点其余待办
        List<LawFlowTaskDO> nodeTasks = taskMapper.selectListByInstanceIdAndNodeId(
                instance.getId(), task.getNodeId());
        cancelRunningTasks(nodeTasks, task.getId());

        // 3. 按流程定义的驳回策略处理
        LawFlowDefinitionDO definition = definitionMapper.selectById(instance.getDefinitionId());
        if (definition != null && ObjUtil.equal(definition.getRejectHandleType(), REJECT_TO_PREV)) {
            if (backToPrevNode(instance, task)) {
                return;
            }
        }
        finishInstance(instance, LawAuditStatusEnum.REJECT.getStatus(), reqVO.getOpinion());
    }

    /**
     * 驳回到上一节点
     *
     * @return 是否成功回退。若已是首个节点，则无上一节点，返回 false 由调用方结束流程
     */
    private boolean backToPrevNode(LawFlowInstanceDO instance, LawFlowTaskDO task) {
        List<LawFlowNodeDO> nodes = nodeMapper.selectListByDefinitionId(instance.getDefinitionId());
        LawFlowNodeDO prevNode = null;
        for (LawFlowNodeDO node : nodes) {
            if (node.getSort() < task.getNodeSort()
                    && !LawFlowNodeTypeEnum.isCopy(node.getNodeType())) {
                prevNode = node;
            }
        }
        if (prevNode == null) {
            return false;
        }
        List<Long> assigneeUserIds = approverResolver.resolve(prevNode, instance, null);
        if (CollUtil.isEmpty(assigneeUserIds)) {
            return false;
        }
        createTasks(instance, prevNode, assigneeUserIds);
        instanceMapper.updateById(new LawFlowInstanceDO().setId(instance.getId())
                .setCurrentNodeId(prevNode.getId()).setCurrentNodeName(prevNode.getName())
                .setCurrentNodeSort(prevNode.getSort()));
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferTask(Long userId, LawFlowTaskTransferReqVO reqVO) {
        LawFlowTaskDO task = validateTaskRunning(userId, reqVO.getId());
        LawFlowInstanceDO instance = validateInstanceRunning(task.getInstanceId());

        // 1. 原任务标记为已转办
        taskMapper.updateById(new LawFlowTaskDO().setId(task.getId())
                .setResult(LawFlowTaskResultEnum.TRANSFER.getResult())
                .setOpinion(reqVO.getOpinion())
                .setEndTime(LocalDateTime.now()));
        // 2. 为接收人创建新任务
        taskMapper.insert(new LawFlowTaskDO()
                .setInstanceId(task.getInstanceId())
                .setNodeId(task.getNodeId())
                .setNodeName(task.getNodeName())
                .setNodeSort(task.getNodeSort())
                .setAssigneeUserId(reqVO.getTargetUserId())
                .setResult(LawFlowTaskResultEnum.RUNNING.getResult())
                .setCreateTimeReal(LocalDateTime.now())
                .setTimeoutTime(task.getTimeoutTime())
                .setTransferFromUserId(userId)
                .setSequenceOrder(task.getSequenceOrder()));
        saveRecord(instance.getId(), task.getId(), task.getNodeName(), userId, getUserName(userId),
                LawFlowRecordOperateType.TRANSFER,
                StrUtil.format("转办给 {}", getUserName(reqVO.getTargetUserId())), reqVO.getOpinion());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addSignTask(Long userId, LawFlowTaskAddSignReqVO reqVO) {
        LawFlowTaskDO task = validateTaskRunning(userId, reqVO.getId());
        LawFlowInstanceDO instance = validateInstanceRunning(task.getInstanceId());

        // 为加签人创建任务。加签后本节点按会签处理：加签人未处理完，节点不通过
        LocalDateTime now = LocalDateTime.now();
        List<LawFlowTaskDO> tasks = new ArrayList<>();
        for (Long targetUserId : reqVO.getUserIds()) {
            tasks.add(new LawFlowTaskDO()
                    .setInstanceId(task.getInstanceId())
                    .setNodeId(task.getNodeId())
                    .setNodeName(task.getNodeName())
                    .setNodeSort(task.getNodeSort())
                    .setAssigneeUserId(targetUserId)
                    .setResult(LawFlowTaskResultEnum.RUNNING.getResult())
                    .setCreateTimeReal(now)
                    .setTimeoutTime(task.getTimeoutTime())
                    .setAddSignFromTaskId(task.getId())
                    .setSequenceOrder(task.getSequenceOrder()));
        }
        taskMapper.insertBatch(tasks);
        saveRecord(instance.getId(), task.getId(), task.getNodeName(), userId, getUserName(userId),
                LawFlowRecordOperateType.ADD_SIGN,
                StrUtil.format("加签 {} 人", reqVO.getUserIds().size()), reqVO.getOpinion());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawInstance(Long userId, Long instanceId, String reason) {
        LawFlowInstanceDO instance = validateInstanceRunning(instanceId);
        // 1. 只有发起人可撤回
        if (!ObjUtil.equal(instance.getStartUserId(), userId)) {
            throw exception(FLOW_WITHDRAW_FAIL_NOT_START_USER);
        }
        // 2. 已有节点审批完成则不允许撤回
        List<LawFlowTaskDO> tasks = taskMapper.selectListByInstanceId(instanceId);
        boolean anyApproved = tasks.stream().anyMatch(item -> LawFlowTaskResultEnum.isApprove(item.getResult()));
        if (anyApproved) {
            throw exception(FLOW_WITHDRAW_FAIL_APPROVED);
        }
        // 3. 取消所有待办并结束流程
        cancelRunningTasks(tasks, null);
        saveRecord(instanceId, null, instance.getCurrentNodeName(), userId, getUserName(userId),
                LawFlowRecordOperateType.WITHDRAW, "撤回申请", reason);
        finishInstance(instance, LawAuditStatusEnum.CANCEL.getStatus(), reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int handleTimeoutTasks() {
        List<LawFlowTaskDO> tasks = taskMapper.selectTimeoutList(LocalDateTime.now());
        if (CollUtil.isEmpty(tasks)) {
            return 0;
        }
        int count = 0;
        for (LawFlowTaskDO task : tasks) {
            LawFlowNodeDO node = nodeMapper.selectById(task.getNodeId());
            if (node == null || !ObjUtil.equal(node.getTimeoutHandleType(), TIMEOUT_AUTO_APPROVE)) {
                continue; // 仅提醒类的超时，由消息服务另行推送，此处不改变流程状态
            }
            LawFlowInstanceDO instance = instanceMapper.selectById(task.getInstanceId());
            if (instance == null || !LawAuditStatusEnum.isProcess(instance.getStatus())) {
                continue;
            }
            taskMapper.updateById(new LawFlowTaskDO().setId(task.getId())
                    .setResult(LawFlowTaskResultEnum.APPROVE.getResult())
                    .setOpinion("审批超时，系统自动通过")
                    .setEndTime(LocalDateTime.now()));
            saveRecord(instance.getId(), task.getId(), task.getNodeName(), null, "系统",
                    LawFlowRecordOperateType.TIMEOUT, "超时自动通过", null);
            handleNodeAfterApprove(instance, task);
            count++;
        }
        return count;
    }

    /**
     * 结束流程实例，并回调业务处理器
     */
    private void finishInstance(LawFlowInstanceDO instance, Integer status, String reason) {
        instanceMapper.updateById(new LawFlowInstanceDO().setId(instance.getId())
                .setStatus(status).setReason(reason)
                .setCurrentNodeId(null).setCurrentNodeName(null)
                .setEndTime(LocalDateTime.now()));
        LawFlowBizHandler handler = getBizHandler(instance.getBizType());
        if (handler == null) {
            log.error("[finishInstance][实例({}) 业务类型({}) 未找到回调处理器]",
                    instance.getId(), instance.getBizType());
            return;
        }
        handler.onFlowFinish(instance.getBizId(), status, reason);
    }

    private LawFlowBizHandler getBizHandler(Integer bizType) {
        if (CollUtil.isEmpty(bizHandlers)) {
            return null;
        }
        return bizHandlers.stream().filter(item -> ObjUtil.equal(item.getBizType(), bizType))
                .findFirst().orElse(null);
    }

    private void createCcList(Long instanceId, Long nodeId, List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        List<LawFlowCcDO> ccList = convertList(userIds, userId -> new LawFlowCcDO()
                .setInstanceId(instanceId).setNodeId(nodeId).setUserId(userId).setReadStatus(false));
        ccMapper.insertBatch(ccList);
    }

    private void saveRecord(Long instanceId, Long taskId, String nodeName, Long userId, String userName,
                            Integer operateType, String operateName, String opinion) {
        recordMapper.insert(new LawFlowRecordDO()
                .setInstanceId(instanceId).setTaskId(taskId).setNodeName(nodeName)
                .setOperateUserId(userId).setOperateUserName(userName)
                .setOperateType(operateType).setOperateName(operateName).setOpinion(opinion));
    }

    private String getUserName(Long userId) {
        if (userId == null) {
            return null;
        }
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        return user != null ? user.getNickname() : null;
    }

    private LawFlowTaskDO validateTaskRunning(Long userId, Long taskId) {
        LawFlowTaskDO task = taskMapper.selectById(taskId);
        if (task == null) {
            throw exception(FLOW_TASK_NOT_EXISTS);
        }
        if (!LawFlowTaskResultEnum.isRunning(task.getResult())) {
            throw exception(FLOW_TASK_NOT_RUNNING);
        }
        if (!ObjUtil.equal(task.getAssigneeUserId(), userId)) {
            throw exception(FLOW_TASK_NOT_ASSIGNEE);
        }
        return task;
    }

    private LawFlowInstanceDO validateInstanceRunning(Long instanceId) {
        LawFlowInstanceDO instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw exception(FLOW_INSTANCE_NOT_EXISTS);
        }
        if (!LawAuditStatusEnum.isProcess(instance.getStatus())) {
            throw exception(FLOW_INSTANCE_NOT_RUNNING);
        }
        return instance;
    }

    // ==================== 查询 ====================

    @Override
    public LawFlowInstanceDO getFlowInstance(Long id) {
        return instanceMapper.selectById(id);
    }

    @Override
    public LawFlowInstanceDO getFlowInstanceByBiz(Integer bizType, Long bizId) {
        return instanceMapper.selectByBiz(bizType, bizId);
    }

    @Override
    public PageResult<LawFlowInstanceDO> getFlowInstancePage(LawFlowInstancePageReqVO pageReqVO) {
        return instanceMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawFlowTaskDO> getTaskListByInstanceId(Long instanceId) {
        return taskMapper.selectListByInstanceId(instanceId);
    }

    @Override
    public List<LawFlowRecordDO> getRecordListByInstanceId(Long instanceId) {
        return recordMapper.selectListByInstanceId(instanceId);
    }

    @Override
    public LawFlowTaskDO getFlowTask(Long id) {
        return taskMapper.selectById(id);
    }

    @Override
    public PageResult<LawFlowTaskDO> getTodoTaskPage(LawFlowTaskPageReqVO pageReqVO, Long userId) {
        fillInstanceIdsFilter(pageReqVO);
        return taskMapper.selectTodoPage(pageReqVO, userId);
    }

    @Override
    public PageResult<LawFlowTaskDO> getDoneTaskPage(LawFlowTaskPageReqVO pageReqVO, Long userId) {
        fillInstanceIdsFilter(pageReqVO);
        return taskMapper.selectDonePage(pageReqVO, userId);
    }

    /**
     * 待办/已办按业务类型、标题筛选时，先查出符合条件的流程实例编号
     */
    private void fillInstanceIdsFilter(LawFlowTaskPageReqVO pageReqVO) {
        if (pageReqVO.getBizType() == null && StrUtil.isBlank(pageReqVO.getBizTitle())) {
            return;
        }
        LawFlowInstancePageReqVO instanceReqVO = new LawFlowInstancePageReqVO();
        instanceReqVO.setBizType(pageReqVO.getBizType());
        instanceReqVO.setBizTitle(pageReqVO.getBizTitle());
        instanceReqVO.setPageSize(cn.iocoder.yudao.framework.common.pojo.PageParam.PAGE_SIZE_NONE);
        List<Long> instanceIds = convertList(instanceMapper.selectPage(instanceReqVO).getList(),
                LawFlowInstanceDO::getId);
        // 没有匹配的实例时，用 -1 保证查询结果为空
        pageReqVO.setInstanceIds(CollUtil.isEmpty(instanceIds)
                ? Collections.singletonList(-1L) : instanceIds);
    }

    @Override
    public Long getTodoTaskCount(Long userId) {
        return taskMapper.selectTodoCount(userId);
    }

    @Override
    public List<Long> getCurrentAssigneeUserIds(Long instanceId) {
        List<LawFlowTaskDO> tasks = taskMapper.selectListByInstanceId(instanceId);
        List<Long> userIds = new ArrayList<>();
        tasks.forEach(task -> {
            if (LawFlowTaskResultEnum.isRunning(task.getResult())) {
                userIds.add(task.getAssigneeUserId());
            }
        });
        return userIds;
    }

    /**
     * 供统计使用：批量查询流程实例的当前审批人
     */
    public Map<Long, List<Long>> getCurrentAssigneeMap(Collection<Long> instanceIds) {
        if (CollUtil.isEmpty(instanceIds)) {
            return Collections.emptyMap();
        }
        List<LawFlowTaskDO> tasks = taskMapper.selectListByInstanceIds(instanceIds);
        Map<Long, List<Long>> result = new HashMap<>();
        tasks.forEach(task -> {
            if (LawFlowTaskResultEnum.isRunning(task.getResult())) {
                result.computeIfAbsent(task.getInstanceId(), k -> new ArrayList<>())
                        .add(task.getAssigneeUserId());
            }
        });
        return result;
    }

    /**
     * 供业务查询：批量获得业务单据的审批状态
     */
    public Map<Long, LawFlowInstanceDO> getInstanceMapByBizIds(Integer bizType, Collection<Long> bizIds) {
        if (CollUtil.isEmpty(bizIds)) {
            return Collections.emptyMap();
        }
        LawFlowInstancePageReqVO reqVO = new LawFlowInstancePageReqVO();
        reqVO.setBizType(bizType);
        reqVO.setPageSize(cn.iocoder.yudao.framework.common.pojo.PageParam.PAGE_SIZE_NONE);
        List<LawFlowInstanceDO> instances = instanceMapper.selectPage(reqVO).getList();
        instances.removeIf(item -> !bizIds.contains(item.getBizId()));
        return convertMap(instances, LawFlowInstanceDO::getBizId);
    }

}
