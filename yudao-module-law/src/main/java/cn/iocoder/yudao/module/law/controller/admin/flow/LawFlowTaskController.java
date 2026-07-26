package cn.iocoder.yudao.module.law.controller.admin.flow;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.instance.LawFlowInstancePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.instance.LawFlowInstanceRespVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.*;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowInstanceDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowTaskDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import cn.iocoder.yudao.module.law.service.flow.LawFlowService;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 审批中心：我的待办、我的已办、我发起的、审批操作
 *
 * 所有业务单据（利冲、立案、报销、用章、请假、出差、付款、开票、结算）
 * 的审批统一在这里完成，用户不需要在各业务模块之间来回切换。
 */
@Tag(name = "管理后台 - 审批中心")
@RestController
@RequestMapping("/law/flow-task")
@Validated
public class LawFlowTaskController {

    @Resource
    private LawFlowService flowService;
    @Resource
    private LawOfficeService officeService;
    @Resource
    private AdminUserApi adminUserApi;

    @GetMapping("/todo-page")
    @Operation(summary = "获得我的待办分页")
    public CommonResult<PageResult<LawFlowTaskRespVO>> getTodoPage(@Valid LawFlowTaskPageReqVO pageReqVO) {
        PageResult<LawFlowTaskDO> pageResult = flowService.getTodoTaskPage(pageReqVO, getLoginUserId());
        return success(buildTaskPage(pageResult));
    }

    @GetMapping("/done-page")
    @Operation(summary = "获得我的已办分页")
    public CommonResult<PageResult<LawFlowTaskRespVO>> getDonePage(@Valid LawFlowTaskPageReqVO pageReqVO) {
        PageResult<LawFlowTaskDO> pageResult = flowService.getDoneTaskPage(pageReqVO, getLoginUserId());
        return success(buildTaskPage(pageResult));
    }

    @GetMapping("/todo-count")
    @Operation(summary = "获得我的待办数量")
    public CommonResult<Long> getTodoCount() {
        return success(flowService.getTodoTaskCount(getLoginUserId()));
    }

    @GetMapping("/my-instance-page")
    @Operation(summary = "获得我发起的审批分页")
    public CommonResult<PageResult<LawFlowInstanceRespVO>> getMyInstancePage(
            @Valid LawFlowInstancePageReqVO pageReqVO) {
        pageReqVO.setStartUserId(getLoginUserId());
        return success(buildInstancePage(flowService.getFlowInstancePage(pageReqVO)));
    }

    @GetMapping("/instance-page")
    @Operation(summary = "获得审批流程实例分页（全部）")
    public CommonResult<PageResult<LawFlowInstanceRespVO>> getInstancePage(
            @Valid LawFlowInstancePageReqVO pageReqVO) {
        return success(buildInstancePage(flowService.getFlowInstancePage(pageReqVO)));
    }

    @GetMapping("/instance-get")
    @Operation(summary = "获得审批详情（含审批轨迹）")
    @Parameter(name = "id", description = "流程实例编号", required = true, example = "1024")
    public CommonResult<LawFlowInstanceRespVO> getInstance(@RequestParam("id") Long id) {
        LawFlowInstanceDO instance = flowService.getFlowInstance(id);
        LawFlowInstanceRespVO respVO = BeanUtils.toBean(instance, LawFlowInstanceRespVO.class);
        if (respVO == null) {
            return success(null);
        }
        respVO.setBizTypeName(LawFlowBizTypeEnum.getNameByType(instance.getBizType()));
        respVO.setTasks(buildTaskList(flowService.getTaskListByInstanceId(id)));
        respVO.setRecords(flowService.getRecordListByInstanceId(id));
        fillInstanceExtra(Collections.singletonList(respVO));
        return success(respVO);
    }

    @GetMapping("/instance-get-by-biz")
    @Operation(summary = "根据业务单据获得审批详情")
    public CommonResult<LawFlowInstanceRespVO> getInstanceByBiz(@RequestParam("bizType") Integer bizType,
                                                                @RequestParam("bizId") Long bizId) {
        LawFlowInstanceDO instance = flowService.getFlowInstanceByBiz(bizType, bizId);
        if (instance == null) {
            return success(null);
        }
        return getInstance(instance.getId());
    }

    @PutMapping("/approve")
    @Operation(summary = "审批通过")
    public CommonResult<Boolean> approve(@Valid @RequestBody LawFlowTaskApproveReqVO reqVO) {
        flowService.approveTask(getLoginUserId(), reqVO);
        return success(true);
    }

    @PutMapping("/reject")
    @Operation(summary = "审批驳回")
    public CommonResult<Boolean> reject(@Valid @RequestBody LawFlowTaskApproveReqVO reqVO) {
        flowService.rejectTask(getLoginUserId(), reqVO);
        return success(true);
    }

    @PutMapping("/transfer")
    @Operation(summary = "转办")
    public CommonResult<Boolean> transfer(@Valid @RequestBody LawFlowTaskTransferReqVO reqVO) {
        flowService.transferTask(getLoginUserId(), reqVO);
        return success(true);
    }

    @PutMapping("/add-sign")
    @Operation(summary = "加签")
    public CommonResult<Boolean> addSign(@Valid @RequestBody LawFlowTaskAddSignReqVO reqVO) {
        flowService.addSignTask(getLoginUserId(), reqVO);
        return success(true);
    }

    @PutMapping("/withdraw")
    @Operation(summary = "撤回审批（仅发起人）")
    public CommonResult<Boolean> withdraw(@RequestParam("instanceId") Long instanceId,
                                          @RequestParam(value = "reason", required = false) String reason) {
        flowService.withdrawInstance(getLoginUserId(), instanceId, reason);
        return success(true);
    }

    // ==================== 私有方法 ====================

    private PageResult<LawFlowTaskRespVO> buildTaskPage(PageResult<LawFlowTaskDO> pageResult) {
        PageResult<LawFlowTaskRespVO> result = new PageResult<>();
        result.setTotal(pageResult.getTotal());
        result.setList(buildTaskList(pageResult.getList()));
        return result;
    }

    private List<LawFlowTaskRespVO> buildTaskList(List<LawFlowTaskDO> tasks) {
        List<LawFlowTaskRespVO> list = BeanUtils.toBean(tasks, LawFlowTaskRespVO.class);
        if (list.isEmpty()) {
            return list;
        }
        // 填充审批人姓名
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(tasks, LawFlowTaskDO::getAssigneeUserId, Objects::nonNull));
        // 填充所属流程实例信息，用于待办列表展示单据标题与金额
        Set<Long> instanceIds = convertSet(tasks, LawFlowTaskDO::getInstanceId, Objects::nonNull);
        Map<Long, LawFlowInstanceDO> instanceMap = new HashMap<>();
        instanceIds.forEach(instanceId -> {
            LawFlowInstanceDO instance = flowService.getFlowInstance(instanceId);
            if (instance != null) {
                instanceMap.put(instanceId, instance);
            }
        });
        Set<Long> startUserIds = convertSet(instanceMap.values(), LawFlowInstanceDO::getStartUserId,
                Objects::nonNull);
        Map<Long, AdminUserRespDTO> startUserMap = adminUserApi.getUserMap(startUserIds);
        Map<Long, LawOfficeDO> officeMap = officeService.getOfficeMap(
                convertSet(instanceMap.values(), LawFlowInstanceDO::getOfficeId, Objects::nonNull));

        list.forEach(item -> {
            AdminUserRespDTO assignee = userMap.get(item.getAssigneeUserId());
            item.setAssigneeUserName(assignee != null ? assignee.getNickname() : null);
            LawFlowInstanceDO instance = instanceMap.get(item.getInstanceId());
            if (instance == null) {
                return;
            }
            item.setBizType(instance.getBizType());
            item.setBizTypeName(LawFlowBizTypeEnum.getNameByType(instance.getBizType()));
            item.setBizId(instance.getBizId());
            item.setBizTitle(instance.getBizTitle());
            item.setAmount(instance.getAmount());
            item.setStartUserId(instance.getStartUserId());
            item.setStartTime(instance.getCreateTime());
            AdminUserRespDTO startUser = startUserMap.get(instance.getStartUserId());
            item.setStartUserName(startUser != null ? startUser.getNickname() : null);
            LawOfficeDO office = officeMap.get(instance.getOfficeId());
            item.setOfficeName(office != null ? office.getName() : null);
        });
        return list;
    }

    private PageResult<LawFlowInstanceRespVO> buildInstancePage(PageResult<LawFlowInstanceDO> pageResult) {
        PageResult<LawFlowInstanceRespVO> result = BeanUtils.toBean(pageResult, LawFlowInstanceRespVO.class);
        result.getList().forEach(item ->
                item.setBizTypeName(LawFlowBizTypeEnum.getNameByType(item.getBizType())));
        fillInstanceExtra(result.getList());
        return result;
    }

    /**
     * 填充发起人姓名、分所名称、当前审批人
     */
    private void fillInstanceExtra(List<LawFlowInstanceRespVO> list) {
        if (list.isEmpty()) {
            return;
        }
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(list, LawFlowInstanceRespVO::getStartUserId, Objects::nonNull));
        Map<Long, LawOfficeDO> officeMap = officeService.getOfficeMap(
                convertSet(list, LawFlowInstanceRespVO::getOfficeId, Objects::nonNull));
        list.forEach(item -> {
            AdminUserRespDTO user = userMap.get(item.getStartUserId());
            item.setStartUserName(user != null ? user.getNickname() : null);
            LawOfficeDO office = officeMap.get(item.getOfficeId());
            item.setOfficeName(office != null ? office.getName() : null);
            // 当前审批人
            List<Long> assigneeUserIds = flowService.getCurrentAssigneeUserIds(item.getId());
            if (!assigneeUserIds.isEmpty()) {
                Map<Long, AdminUserRespDTO> assigneeMap = adminUserApi.getUserMap(assigneeUserIds);
                item.setCurrentAssigneeNames(convertList(assigneeUserIds, userId -> {
                    AdminUserRespDTO assignee = assigneeMap.get(userId);
                    return assignee != null ? assignee.getNickname() : String.valueOf(userId);
                }));
            }
        });
    }

}
