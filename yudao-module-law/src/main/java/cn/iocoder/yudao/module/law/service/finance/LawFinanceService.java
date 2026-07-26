package cn.iocoder.yudao.module.law.service.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

/**
 * 财务会计 Service 接口
 *
 * 覆盖出纳（账户、收付款）、会计（科目、凭证入账）、律师提成结算与开票。
 *
 * @author 芋道源码
 */
public interface LawFinanceService {

    // ========== 账户（出纳） ==========

    Long createAccount(@Valid LawFinAccountDO account);

    void updateAccount(@Valid LawFinAccountDO account);

    void deleteAccount(Long id);

    LawFinAccountDO getAccount(Long id);

    List<LawFinAccountDO> getAccountList(String name, Integer accountType, Integer status);

    // ========== 会计科目 ==========

    Long createSubject(@Valid LawFinSubjectDO subject);

    void updateSubject(@Valid LawFinSubjectDO subject);

    void deleteSubject(Long id);

    List<LawFinSubjectDO> getSubjectList(String name, String code, Integer subjectType, Integer status);

    // ========== 会计凭证 ==========

    /**
     * 创建凭证。会校验借贷平衡，不平衡直接拒绝，保证账务正确
     */
    Long createVoucher(@Valid LawFinVoucherDO voucher, List<LawFinVoucherEntryDO> entries, Long userId);

    void updateVoucher(@Valid LawFinVoucherDO voucher, List<LawFinVoucherEntryDO> entries);

    void deleteVoucher(Long id);

    /**
     * 审核凭证
     */
    void auditVoucher(Long id, Long userId);

    /**
     * 记账（入账）。入账后不可修改，只能红冲
     */
    void postVoucher(Long id, Long userId);

    /**
     * 红冲凭证：生成一张金额相反的凭证冲销原凭证
     */
    Long reverseVoucher(Long id, Long userId);

    LawFinVoucherDO getVoucher(Long id);

    List<LawFinVoucherEntryDO> getVoucherEntryList(Long voucherId);

    PageResult<LawFinVoucherDO> getVoucherPage(PageParam pageParam, String period, String voucherWord,
                                               Integer status, LocalDate[] voucherDate, Long officeId);

    // ========== 收款 ==========

    Long createReceipt(@Valid LawFinReceiptDO receipt, Long userId);

    void deleteReceipt(Long id);

    LawFinReceiptDO getReceipt(Long id);

    PageResult<LawFinReceiptDO> getReceiptPage(PageParam pageParam, String receiptNo, Integer billType,
                                               Long caseId, Long clientId, LocalDate[] receiptDate, Long officeId);

    // ========== 付款 ==========

    Long createPayment(@Valid LawFinPaymentDO payment, Long userId);

    void submitPayment(Long id, Long userId);

    void updatePaymentStatus(Long id, Integer status, String reason);

    /**
     * 出纳确认付款，扣减账户余额
     */
    void confirmPayment(Long id, Long userId);

    void deletePayment(Long id);

    LawFinPaymentDO getPayment(Long id);

    PageResult<LawFinPaymentDO> getPaymentPage(PageParam pageParam, String paymentNo, Integer billType,
                                               Integer status, Boolean paid, LocalDate[] paymentDate, Long officeId);

    // ========== 律师提成结算 ==========

    /**
     * 依据案件收款、成本与各方比例，自动试算一张结算单
     *
     * @param caseId 案件编号
     * @param period 结算期间 yyyy-MM
     * @return 试算结果（未落库）
     */
    LawFinSettlementDO calculateSettlement(Long caseId, String period);

    Long createSettlement(@Valid LawFinSettlementDO settlement);

    void submitSettlement(Long id, Long userId);

    void updateSettlementStatus(Long id, Integer status, String reason);

    void deleteSettlement(Long id);

    LawFinSettlementDO getSettlement(Long id);

    PageResult<LawFinSettlementDO> getSettlementPage(PageParam pageParam, String period, Long lawyerUserId,
                                                     Long caseId, Integer status, Boolean paid, Long officeId);

    // ========== 发票 ==========

    Long createInvoice(@Valid LawFinInvoiceDO invoice, Long userId);

    void submitInvoice(Long id, Long userId);

    void updateInvoiceStatus(Long id, Integer status, String reason);

    /**
     * 登记已开具的发票号码
     */
    void issueInvoice(Long id, String invoiceNo, String invoiceCode, LocalDate invoiceDate, String fileUrl);

    void deleteInvoice(Long id);

    LawFinInvoiceDO getInvoice(Long id);

    PageResult<LawFinInvoiceDO> getInvoicePage(PageParam pageParam, String title, Integer status,
                                               Integer invoiceStatus, Long caseId, Long clientId,
                                               LocalDate[] invoiceDate, Long officeId);

}
