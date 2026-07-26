package cn.iocoder.yudao.module.law.service.expense;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.expense.vo.LawExpensePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.expense.vo.LawExpenseSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseItemDO;
import cn.iocoder.yudao.module.law.dal.mysql.expense.LawExpenseItemMapper;
import cn.iocoder.yudao.module.law.dal.mysql.expense.LawExpenseMapper;
import cn.iocoder.yudao.module.law.dal.redis.no.LawNoRedisDAO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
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
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 费用报销 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawExpenseServiceImpl implements LawExpenseService, LawFlowBizHandler {

    @Resource
    private LawExpenseMapper expenseMapper;
    @Resource
    private LawExpenseItemMapper expenseItemMapper;

    @Resource
    private LawNoRedisDAO noRedisDAO;
    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    @Lazy
    private LawFlowService flowService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createExpense(LawExpenseSaveReqVO createReqVO, Long userId) {
        validateItems(createReqVO);
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        LawExpenseDO expense = BeanUtils.toBean(createReqVO, LawExpenseDO.class);
        expense.setExpenseNo(noRedisDAO.generate(LawNoRedisDAO.EXPENSE_NO_PREFIX));
        expense.setApplyUserId(userId);
        expense.setApplyDeptId(user != null ? user.getDeptId() : null);
        expense.setStatus(LawAuditStatusEnum.DRAFT.getStatus());
        expense.setPaid(Boolean.FALSE);
        expense.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        expenseMapper.insert(expense);
        saveItems(expense.getId(), createReqVO);
        return expense.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpense(LawExpenseSaveReqVO updateReqVO) {
        LawExpenseDO expense = validateExpenseExists(updateReqVO.getId());
        if (!LawAuditStatusEnum.isDraft(expense.getStatus())) {
            throw exception(EXPENSE_NOT_DRAFT);
        }
        validateItems(updateReqVO);
        expenseMapper.updateById(BeanUtils.toBean(updateReqVO, LawExpenseDO.class));
        expenseItemMapper.deleteByExpenseId(updateReqVO.getId());
        saveItems(updateReqVO.getId(), updateReqVO);
    }

    /**
     * 校验明细：总金额必须与明细合计一致，避免"报销单金额与票据不符"的财务风险
     */
    private void validateItems(LawExpenseSaveReqVO reqVO) {
        if (CollUtil.isEmpty(reqVO.getItems())) {
            throw exception(EXPENSE_ITEM_EMPTY);
        }
        BigDecimal itemTotal = reqVO.getItems().stream()
                .map(item -> ObjUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (reqVO.getTotalAmount() == null
                || reqVO.getTotalAmount().compareTo(itemTotal) != 0) {
            throw exception(EXPENSE_AMOUNT_NOT_MATCH);
        }
    }

    private void saveItems(Long expenseId, LawExpenseSaveReqVO reqVO) {
        List<LawExpenseItemDO> items = convertList(reqVO.getItems(), itemVO -> {
            LawExpenseItemDO item = BeanUtils.toBean(itemVO, LawExpenseItemDO.class);
            item.setId(null);
            item.setExpenseId(expenseId);
            return item;
        });
        expenseItemMapper.insertBatch(items);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpense(Long id) {
        LawExpenseDO expense = validateExpenseExists(id);
        if (!LawAuditStatusEnum.isDraft(expense.getStatus())) {
            throw exception(EXPENSE_NOT_DRAFT);
        }
        expenseMapper.deleteById(id);
        expenseItemMapper.deleteByExpenseId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitExpense(Long id, Long userId) {
        LawExpenseDO expense = validateExpenseExists(id);
        if (!LawAuditStatusEnum.isDraft(expense.getStatus())) {
            throw exception(EXPENSE_NOT_DRAFT);
        }
        // 金额作为流程变量：报销 3000 元只需部门负责人，30000 元则自动增加分所主任与总所财务，
        // 这一分级完全由后台流程配置决定，无需改代码
        Map<String, Object> variables = new HashMap<>();
        variables.put("caseId", expense.getCaseId());
        variables.put("chargeToClient", Boolean.TRUE.equals(expense.getChargeToClient()));
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.EXPENSE.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("费用报销：{}（¥{}）", expense.getTitle(), expense.getTotalAmount()))
                .setAmount(expense.getTotalAmount())
                .setStartUserId(userId)
                .setVariables(variables));
        expenseMapper.updateById(new LawExpenseDO().setId(id)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus()).setFlowInstanceId(instanceId));
    }

    @Override
    public void updateExpenseStatus(Long id, Integer status, String reason) {
        LawExpenseDO expense = expenseMapper.selectById(id);
        if (expense == null) {
            log.error("[updateExpenseStatus][报销单({}) 不存在]", id);
            return;
        }
        LawExpenseDO update = new LawExpenseDO().setId(id).setStatus(status);
        // 审批通过且未单独核定金额时，核定金额默认等于申请金额
        if (LawAuditStatusEnum.isApprove(status) && expense.getApprovedAmount() == null) {
            update.setApprovedAmount(expense.getTotalAmount());
        }
        expenseMapper.updateById(update);
    }

    @Override
    public void payExpense(Long id, Long paymentId) {
        LawExpenseDO expense = validateExpenseExists(id);
        if (!LawAuditStatusEnum.isApprove(expense.getStatus())) {
            throw exception(EXPENSE_NOT_APPROVED);
        }
        if (Boolean.TRUE.equals(expense.getPaid())) {
            throw exception(EXPENSE_ALREADY_PAID);
        }
        expenseMapper.updateById(new LawExpenseDO().setId(id)
                .setPaid(Boolean.TRUE).setPayTime(LocalDateTime.now()).setPaymentId(paymentId));
    }

    private LawExpenseDO validateExpenseExists(Long id) {
        LawExpenseDO expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw exception(EXPENSE_NOT_EXISTS);
        }
        return expense;
    }

    @Override
    public LawExpenseDO getExpense(Long id) {
        return expenseMapper.selectById(id);
    }

    @Override
    public PageResult<LawExpenseDO> getExpensePage(LawExpensePageReqVO pageReqVO) {
        return expenseMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawExpenseItemDO> getItemListByExpenseId(Long expenseId) {
        return expenseItemMapper.selectListByExpenseId(expenseId);
    }

    @Override
    public List<LawExpenseItemDO> getItemListByExpenseIds(Collection<Long> expenseIds) {
        if (CollUtil.isEmpty(expenseIds)) {
            return Collections.emptyList();
        }
        return expenseItemMapper.selectListByExpenseIds(expenseIds);
    }

    // ==================== 审批回调 ====================

    @Override
    public Integer getBizType() {
        return LawFlowBizTypeEnum.EXPENSE.getType();
    }

    @Override
    public void onFlowFinish(Long bizId, Integer status, String reason) {
        updateExpenseStatus(bizId, status, reason);
    }

}
