package cn.iocoder.yudao.module.law.service.expense;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.expense.vo.LawExpensePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.expense.vo.LawExpenseSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseItemDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;

/**
 * 费用报销 Service 接口
 *
 * @author 芋道源码
 */
public interface LawExpenseService {

    Long createExpense(@Valid LawExpenseSaveReqVO createReqVO, Long userId);

    void updateExpense(@Valid LawExpenseSaveReqVO updateReqVO);

    void deleteExpense(Long id);

    /**
     * 提交审批。金额将作为流程变量，驱动"多级流程自定义"的条件路由
     */
    void submitExpense(Long id, Long userId);

    /**
     * 审批回调
     */
    void updateExpenseStatus(Long id, Integer status, String reason);

    /**
     * 财务付款
     */
    void payExpense(Long id, Long paymentId);

    LawExpenseDO getExpense(Long id);

    PageResult<LawExpenseDO> getExpensePage(LawExpensePageReqVO pageReqVO);

    List<LawExpenseItemDO> getItemListByExpenseId(Long expenseId);

    List<LawExpenseItemDO> getItemListByExpenseIds(Collection<Long> expenseIds);

}
