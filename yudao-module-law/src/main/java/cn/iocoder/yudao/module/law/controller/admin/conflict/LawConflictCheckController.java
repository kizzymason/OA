package cn.iocoder.yudao.module.law.controller.admin.conflict;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.*;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictLevelEnum;
import cn.iocoder.yudao.module.law.service.client.LawClientService;
import cn.iocoder.yudao.module.law.service.conflict.LawConflictCheckService;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 利益冲突审查")
@RestController
@RequestMapping("/law/conflict-check")
@Validated
public class LawConflictCheckController {

    @Resource
    private LawConflictCheckService conflictCheckService;
    @Resource
    private LawClientService clientService;
    @Resource
    private LawOfficeService officeService;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建利冲审查单并立即执行全所检索")
    @PreAuthorize("@ss.hasPermission('law:conflict-check:create')")
    public CommonResult<Long> createConflictCheck(@Valid @RequestBody LawConflictCheckSaveReqVO createReqVO) {
        return success(conflictCheckService.createConflictCheck(createReqVO, getLoginUserId()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新利冲审查单并重新检索")
    @PreAuthorize("@ss.hasPermission('law:conflict-check:update')")
    public CommonResult<Boolean> updateConflictCheck(@Valid @RequestBody LawConflictCheckSaveReqVO updateReqVO) {
        conflictCheckService.updateConflictCheck(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除利冲审查单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:conflict-check:delete')")
    public CommonResult<Boolean> deleteConflictCheck(@RequestParam("id") Long id) {
        conflictCheckService.deleteConflictCheck(id);
        return success(true);
    }

    @PutMapping("/recheck")
    @Operation(summary = "重新执行利冲检索")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:conflict-check:update')")
    public CommonResult<Integer> recheckConflict(@RequestParam("id") Long id) {
        return success(conflictCheckService.recheckConflict(id));
    }

    @PutMapping("/submit")
    @Operation(summary = "提交利冲审查审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:conflict-check:update')")
    public CommonResult<Boolean> submitConflictCheck(@RequestParam("id") Long id) {
        conflictCheckService.submitConflictCheck(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/audit")
    @Operation(summary = "录入利冲审查结论")
    @PreAuthorize("@ss.hasPermission('law:conflict-check:audit')")
    public CommonResult<Boolean> auditConflictCheck(@Valid @RequestBody LawConflictCheckAuditReqVO reqVO) {
        conflictCheckService.auditConflictCheck(reqVO);
        return success(true);
    }

    @PutMapping("/review-item")
    @Operation(summary = "人工复核某条利冲命中")
    @PreAuthorize("@ss.hasPermission('law:conflict-check:audit')")
    public CommonResult<Boolean> reviewItem(@RequestParam("itemId") Long itemId,
                                            @RequestParam("reviewResult") Integer reviewResult,
                                            @RequestParam(value = "remark", required = false) String remark) {
        conflictCheckService.reviewConflictItem(itemId, reviewResult, remark, getLoginUserId());
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得利冲审查单（含当事人与命中明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:conflict-check:query')")
    public CommonResult<LawConflictCheckRespVO> getConflictCheck(@RequestParam("id") Long id) {
        LawConflictCheckDO check = conflictCheckService.getConflictCheck(id);
        LawConflictCheckRespVO respVO = BeanUtils.toBean(check, LawConflictCheckRespVO.class);
        if (respVO == null) {
            return success(null);
        }
        respVO.setParties(conflictCheckService.getPartyListByCheckId(id));
        respVO.setItems(conflictCheckService.getItemListByCheckId(id));
        LawConflictLevelEnum levelEnum = LawConflictLevelEnum.valueOfLevel(check.getRiskLevel());
        respVO.setRiskLevelName(levelEnum.getName());
        respVO.setRiskSuggestion(levelEnum.getSuggestion());
        fillExtra(java.util.Collections.singletonList(respVO));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得利冲审查单分页")
    @PreAuthorize("@ss.hasPermission('law:conflict-check:query')")
    public CommonResult<PageResult<LawConflictCheckRespVO>> getConflictCheckPage(
            @Valid LawConflictCheckPageReqVO pageReqVO) {
        PageResult<LawConflictCheckDO> pageResult = conflictCheckService.getConflictCheckPage(pageReqVO);
        PageResult<LawConflictCheckRespVO> result = BeanUtils.toBean(pageResult, LawConflictCheckRespVO.class);
        result.getList().forEach(item -> {
            LawConflictLevelEnum levelEnum = LawConflictLevelEnum.valueOfLevel(item.getRiskLevel());
            item.setRiskLevelName(levelEnum.getName());
            item.setRiskSuggestion(levelEnum.getSuggestion());
        });
        fillExtra(result.getList());
        return success(result);
    }

    private void fillExtra(List<LawConflictCheckRespVO> list) {
        if (list.isEmpty()) {
            return;
        }
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(list, LawConflictCheckRespVO::getApplyUserId, Objects::nonNull));
        Map<Long, AdminUserRespDTO> leaderMap = adminUserApi.getUserMap(
                convertSet(list, LawConflictCheckRespVO::getLeaderUserId, Objects::nonNull));
        Map<Long, LawClientDO> clientMap = clientService.getClientMap(
                convertSet(list, LawConflictCheckRespVO::getClientId, Objects::nonNull));
        Map<Long, LawOfficeDO> officeMap = officeService.getOfficeMap(
                convertSet(list, LawConflictCheckRespVO::getOfficeId, Objects::nonNull));
        list.forEach(item -> {
            AdminUserRespDTO applyUser = userMap.get(item.getApplyUserId());
            item.setApplyUserName(applyUser != null ? applyUser.getNickname() : null);
            AdminUserRespDTO leader = leaderMap.get(item.getLeaderUserId());
            item.setLeaderUserName(leader != null ? leader.getNickname() : null);
            LawClientDO client = clientMap.get(item.getClientId());
            item.setClientName(client != null ? client.getName() : null);
            LawOfficeDO office = officeMap.get(item.getOfficeId());
            item.setOfficeName(office != null ? office.getName() : null);
        });
    }

}
