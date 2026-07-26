package cn.iocoder.yudao.module.law.controller.admin.expense;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.law.controller.admin.expense.vo.LawExpensePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.expense.vo.LawExpenseRespVO;
import cn.iocoder.yudao.module.law.controller.admin.expense.vo.LawExpenseSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowInstanceDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import cn.iocoder.yudao.module.law.service.cases.LawCaseService;
import cn.iocoder.yudao.module.law.service.expense.LawExpenseService;
import cn.iocoder.yudao.module.law.service.flow.LawFlowService;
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
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 费用报销")
@RestController
@RequestMapping("/law/expense")
@Validated
public class LawExpenseController {

    @Resource
    private LawExpenseService expenseService;
    @Resource
    private LawCaseService caseService;
    @Resource
    private LawOfficeService officeService;
    @Resource
    private LawFlowService flowService;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建报销单")
    @PreAuthorize("@ss.hasPermission('law:expense:create')")
    public CommonResult<Long> createExpense(@Valid @RequestBody LawExpenseSaveReqVO createReqVO) {
        return success(expenseService.createExpense(createReqVO, getLoginUserId()));
    }

    @PutMapping("/update")
    @Operation(summary = "更新报销单")
    @PreAuthorize("@ss.hasPermission('law:expense:update')")
    public CommonResult<Boolean> updateExpense(@Valid @RequestBody LawExpenseSaveReqVO updateReqVO) {
        expenseService.updateExpense(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除报销单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:expense:delete')")
    public CommonResult<Boolean> deleteExpense(@RequestParam("id") Long id) {
        expenseService.deleteExpense(id);
        return success(true);
    }

    @PutMapping("/submit")
    @Operation(summary = "提交报销审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:expense:update')")
    public CommonResult<Boolean> submitExpense(@RequestParam("id") Long id) {
        expenseService.submitExpense(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/pay")
    @Operation(summary = "财务确认付款")
    @PreAuthorize("@ss.hasPermission('law:expense:pay')")
    public CommonResult<Boolean> payExpense(@RequestParam("id") Long id,
                                            @RequestParam(value = "paymentId", required = false) Long paymentId) {
        expenseService.payExpense(id, paymentId);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得报销单（含明细）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:expense:query')")
    public CommonResult<LawExpenseRespVO> getExpense(@RequestParam("id") Long id) {
        LawExpenseDO expense = expenseService.getExpense(id);
        LawExpenseRespVO respVO = BeanUtils.toBean(expense, LawExpenseRespVO.class);
        if (respVO == null) {
            return success(null);
        }
        respVO.setItems(expenseService.getItemListByExpenseId(id));
        fillExtra(Collections.singletonList(respVO));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得报销单分页")
    @PreAuthorize("@ss.hasPermission('law:expense:query')")
    public CommonResult<PageResult<LawExpenseRespVO>> getExpensePage(@Valid LawExpensePageReqVO pageReqVO) {
        return success(buildRespPage(expenseService.getExpensePage(pageReqVO)));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出报销单 Excel")
    @PreAuthorize("@ss.hasPermission('law:expense:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExpenseExcel(@Valid LawExpensePageReqVO pageReqVO,
                                   HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        ExcelUtils.write(response, "报销单列表.xls", "数据", LawExpenseRespVO.class,
                buildRespPage(expenseService.getExpensePage(pageReqVO)).getList());
    }

    private PageResult<LawExpenseRespVO> buildRespPage(PageResult<LawExpenseDO> pageResult) {
        PageResult<LawExpenseRespVO> result = BeanUtils.toBean(pageResult, LawExpenseRespVO.class);
        fillExtra(result.getList());
        return result;
    }

    private void fillExtra(List<LawExpenseRespVO> list) {
        if (list.isEmpty()) {
            return;
        }
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(list, LawExpenseRespVO::getApplyUserId, Objects::nonNull));
        Map<Long, LawCaseDO> caseMap = caseService.getCaseMap(
                convertSet(list, LawExpenseRespVO::getCaseId, Objects::nonNull));
        Map<Long, LawOfficeDO> officeMap = officeService.getOfficeMap(
                convertSet(list, LawExpenseRespVO::getOfficeId, Objects::nonNull));
        list.forEach(item -> {
            AdminUserRespDTO user = userMap.get(item.getApplyUserId());
            item.setApplyUserName(user != null ? user.getNickname() : null);
            LawCaseDO caseDO = caseMap.get(item.getCaseId());
            item.setCaseName(caseDO != null ? caseDO.getName() : null);
            LawOfficeDO office = officeMap.get(item.getOfficeId());
            item.setOfficeName(office != null ? office.getName() : null);
            // 展示当前审批节点，让申请人知道单子卡在谁那里
            LawFlowInstanceDO instance = flowService.getFlowInstanceByBiz(
                    LawFlowBizTypeEnum.EXPENSE.getType(), item.getId());
            item.setCurrentNodeName(instance != null ? instance.getCurrentNodeName() : null);
        });
    }

}
