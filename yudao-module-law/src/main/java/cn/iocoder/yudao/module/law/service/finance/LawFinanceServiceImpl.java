package cn.iocoder.yudao.module.law.service.finance;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawStaffDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.*;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawStaffMapper;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseMapper;
import cn.iocoder.yudao.module.law.dal.mysql.expense.LawExpenseMapper;
import cn.iocoder.yudao.module.law.dal.mysql.finance.*;
import cn.iocoder.yudao.module.law.dal.redis.no.LawNoRedisDAO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.finance.LawFinVoucherStatusEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.service.cases.LawCaseService;
import cn.iocoder.yudao.module.law.service.flow.LawFlowService;
import cn.iocoder.yudao.module.law.service.flow.bo.LawFlowStartReqBO;
import cn.iocoder.yudao.module.law.service.flow.handler.LawFlowBizHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 财务会计 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawFinanceServiceImpl implements LawFinanceService {

    /**
     * 付款来源类型：报销单
     */
    private static final Integer PAYMENT_SOURCE_EXPENSE = 2;
    /**
     * 发票状态：已开票
     */
    private static final Integer INVOICE_STATUS_ISSUED = 1;

    @Resource
    private LawFinAccountMapper accountMapper;
    @Resource
    private LawFinSubjectMapper subjectMapper;
    @Resource
    private LawFinVoucherMapper voucherMapper;
    @Resource
    private LawFinVoucherEntryMapper voucherEntryMapper;
    @Resource
    private LawFinReceiptMapper receiptMapper;
    @Resource
    private LawFinPaymentMapper paymentMapper;
    @Resource
    private LawFinInvoiceMapper invoiceMapper;
    @Resource
    private LawFinSettlementMapper settlementMapper;
    @Resource
    private LawCaseMapper caseMapper;
    @Resource
    private LawExpenseMapper expenseMapper;
    @Resource
    private LawStaffMapper staffMapper;

    @Resource
    private LawNoRedisDAO noRedisDAO;
    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    @Lazy
    private LawFlowService flowService;
    @Resource
    @Lazy
    private LawCaseService caseService;

    // ========== 账户 ==========

    @Override
    public Long createAccount(LawFinAccountDO account) {
        account.setId(null);
        account.setBalance(ObjUtil.defaultIfNull(account.getInitialBalance(), BigDecimal.ZERO));
        account.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        accountMapper.insert(account);
        return account.getId();
    }

    @Override
    public void updateAccount(LawFinAccountDO account) {
        validateAccountExists(account.getId());
        accountMapper.updateById(account);
    }

    @Override
    public void deleteAccount(Long id) {
        validateAccountExists(id);
        accountMapper.deleteById(id);
    }

    private LawFinAccountDO validateAccountExists(Long id) {
        LawFinAccountDO account = accountMapper.selectById(id);
        if (account == null) {
            throw exception(FIN_ACCOUNT_NOT_EXISTS);
        }
        return account;
    }

    @Override
    public LawFinAccountDO getAccount(Long id) {
        return accountMapper.selectById(id);
    }

    @Override
    public List<LawFinAccountDO> getAccountList(String name, Integer accountType, Integer status) {
        return accountMapper.selectList(name, accountType, status);
    }

    // ========== 会计科目 ==========

    @Override
    public Long createSubject(LawFinSubjectDO subject) {
        validateSubjectCodeUnique(null, subject.getCode());
        subject.setId(null);
        subjectMapper.insert(subject);
        return subject.getId();
    }

    @Override
    public void updateSubject(LawFinSubjectDO subject) {
        validateSubjectExists(subject.getId());
        validateSubjectCodeUnique(subject.getId(), subject.getCode());
        subjectMapper.updateById(subject);
    }

    private void validateSubjectCodeUnique(Long id, String code) {
        LawFinSubjectDO subject = subjectMapper.selectByCode(code);
        if (subject != null && !java.util.Objects.equals(subject.getId(), id)) {
            throw exception(FIN_SUBJECT_CODE_DUPLICATE);
        }
    }

    @Override
    public void deleteSubject(Long id) {
        validateSubjectExists(id);
        if (subjectMapper.selectCountByParentId(id) > 0) {
            throw exception(FIN_SUBJECT_EXITS_CHILDREN);
        }
        subjectMapper.deleteById(id);
    }

    private LawFinSubjectDO validateSubjectExists(Long id) {
        LawFinSubjectDO subject = subjectMapper.selectById(id);
        if (subject == null) {
            throw exception(FIN_SUBJECT_NOT_EXISTS);
        }
        return subject;
    }

    @Override
    public List<LawFinSubjectDO> getSubjectList(String name, String code, Integer subjectType, Integer status) {
        return subjectMapper.selectList(name, code, subjectType, status);
    }

    // ========== 会计凭证 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createVoucher(LawFinVoucherDO voucher, List<LawFinVoucherEntryDO> entries, Long userId) {
        BigDecimal[] totals = validateEntries(entries);
        voucher.setId(null);
        voucher.setDebitTotal(totals[0]);
        voucher.setCreditTotal(totals[1]);
        voucher.setMakerUserId(userId);
        voucher.setStatus(LawFinVoucherStatusEnum.DRAFT.getStatus());
        voucher.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        if (StrUtil.isBlank(voucher.getPeriod())) {
            voucher.setPeriod(YearMonth.now().toString());
        }
        if (StrUtil.isBlank(voucher.getVoucherWord())) {
            voucher.setVoucherWord("记");
        }
        voucher.setVoucherNo(nextVoucherNo(voucher.getPeriod(), voucher.getVoucherWord()));
        voucherMapper.insert(voucher);
        saveEntries(voucher.getId(), entries);
        return voucher.getId();
    }

    private Integer nextVoucherNo(String period, String voucherWord) {
        LawFinVoucherDO max = voucherMapper.selectMaxNoByPeriod(period, voucherWord);
        return max == null || max.getVoucherNo() == null ? 1 : max.getVoucherNo() + 1;
    }

    /**
     * 校验借贷平衡：会计恒等式是账务正确性的底线，不平衡的凭证一律不允许保存
     *
     * @return [借方合计, 贷方合计]
     */
    private BigDecimal[] validateEntries(List<LawFinVoucherEntryDO> entries) {
        if (CollUtil.isEmpty(entries) || entries.size() < 2) {
            throw exception(FIN_VOUCHER_ENTRY_EMPTY);
        }
        BigDecimal debitTotal = BigDecimal.ZERO;
        BigDecimal creditTotal = BigDecimal.ZERO;
        for (LawFinVoucherEntryDO entry : entries) {
            debitTotal = debitTotal.add(ObjUtil.defaultIfNull(entry.getDebitAmount(), BigDecimal.ZERO));
            creditTotal = creditTotal.add(ObjUtil.defaultIfNull(entry.getCreditAmount(), BigDecimal.ZERO));
        }
        if (debitTotal.compareTo(creditTotal) != 0) {
            throw exception(FIN_VOUCHER_NOT_BALANCE, debitTotal, creditTotal);
        }
        return new BigDecimal[]{debitTotal, creditTotal};
    }

    private void saveEntries(Long voucherId, List<LawFinVoucherEntryDO> entries) {
        int lineNo = 1;
        List<LawFinVoucherEntryDO> list = new ArrayList<>();
        for (LawFinVoucherEntryDO entry : entries) {
            entry.setId(null);
            entry.setVoucherId(voucherId);
            entry.setLineNo(lineNo++);
            // 补全科目编码与名称快照，避免科目改名后历史凭证展示错乱
            if (entry.getSubjectId() != null && StrUtil.isBlank(entry.getSubjectName())) {
                LawFinSubjectDO subject = subjectMapper.selectById(entry.getSubjectId());
                if (subject != null) {
                    entry.setSubjectCode(subject.getCode()).setSubjectName(subject.getName());
                }
            }
            list.add(entry);
        }
        voucherEntryMapper.insertBatch(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVoucher(LawFinVoucherDO voucher, List<LawFinVoucherEntryDO> entries) {
        LawFinVoucherDO old = validateVoucherExists(voucher.getId());
        if (LawFinVoucherStatusEnum.isPosted(old.getStatus())) {
            throw exception(FIN_VOUCHER_ALREADY_POSTED);
        }
        BigDecimal[] totals = validateEntries(entries);
        voucher.setDebitTotal(totals[0]);
        voucher.setCreditTotal(totals[1]);
        voucherMapper.updateById(voucher);
        voucherEntryMapper.deleteByVoucherId(voucher.getId());
        saveEntries(voucher.getId(), entries);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVoucher(Long id) {
        LawFinVoucherDO voucher = validateVoucherExists(id);
        if (LawFinVoucherStatusEnum.isPosted(voucher.getStatus())) {
            throw exception(FIN_VOUCHER_ALREADY_POSTED);
        }
        voucherMapper.deleteById(id);
        voucherEntryMapper.deleteByVoucherId(id);
    }

    @Override
    public void auditVoucher(Long id, Long userId) {
        validateVoucherExists(id);
        voucherMapper.updateById(new LawFinVoucherDO().setId(id)
                .setStatus(LawFinVoucherStatusEnum.AUDITED.getStatus())
                .setAuditorUserId(userId).setAuditTime(LocalDateTime.now()));
    }

    @Override
    public void postVoucher(Long id, Long userId) {
        LawFinVoucherDO voucher = validateVoucherExists(id);
        if (LawFinVoucherStatusEnum.isPosted(voucher.getStatus())) {
            throw exception(FIN_VOUCHER_ALREADY_POSTED);
        }
        voucherMapper.updateById(new LawFinVoucherDO().setId(id)
                .setStatus(LawFinVoucherStatusEnum.POSTED.getStatus())
                .setPosterUserId(userId).setPostTime(LocalDateTime.now()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long reverseVoucher(Long id, Long userId) {
        LawFinVoucherDO origin = validateVoucherExists(id);
        if (!LawFinVoucherStatusEnum.isPosted(origin.getStatus())) {
            throw exception(FIN_VOUCHER_NOT_POSTED);
        }
        // 生成金额取反的红冲凭证
        List<LawFinVoucherEntryDO> originEntries = voucherEntryMapper.selectListByVoucherId(id);
        List<LawFinVoucherEntryDO> reverseEntries = convertList(originEntries, entry ->
                new LawFinVoucherEntryDO()
                        .setSummary("红冲：" + StrUtil.blankToDefault(entry.getSummary(), ""))
                        .setSubjectId(entry.getSubjectId())
                        .setSubjectCode(entry.getSubjectCode())
                        .setSubjectName(entry.getSubjectName())
                        .setDebitAmount(negate(entry.getDebitAmount()))
                        .setCreditAmount(negate(entry.getCreditAmount()))
                        .setCaseId(entry.getCaseId())
                        .setClientId(entry.getClientId())
                        .setUserId(entry.getUserId())
                        .setEntryOfficeId(entry.getEntryOfficeId()));
        LawFinVoucherDO reverse = new LawFinVoucherDO()
                .setPeriod(YearMonth.now().toString())
                .setVoucherWord(origin.getVoucherWord())
                .setVoucherDate(LocalDate.now())
                .setSummary(StrUtil.format("红冲 {}-{} 号凭证", origin.getPeriod(), origin.getVoucherNo()))
                .setSourceType(origin.getSourceType())
                .setSourceId(origin.getSourceId())
                .setReverseVoucherId(id);
        Long reverseId = createVoucher(reverse, reverseEntries, userId);
        voucherMapper.updateById(new LawFinVoucherDO().setId(id)
                .setStatus(LawFinVoucherStatusEnum.REVERSED.getStatus()));
        return reverseId;
    }

    private BigDecimal negate(BigDecimal amount) {
        return amount == null ? null : amount.negate();
    }

    private LawFinVoucherDO validateVoucherExists(Long id) {
        LawFinVoucherDO voucher = voucherMapper.selectById(id);
        if (voucher == null) {
            throw exception(FIN_VOUCHER_NOT_EXISTS);
        }
        return voucher;
    }

    @Override
    public LawFinVoucherDO getVoucher(Long id) {
        return voucherMapper.selectById(id);
    }

    @Override
    public List<LawFinVoucherEntryDO> getVoucherEntryList(Long voucherId) {
        return voucherEntryMapper.selectListByVoucherId(voucherId);
    }

    @Override
    public PageResult<LawFinVoucherDO> getVoucherPage(PageParam pageParam, String period, String voucherWord,
                                                      Integer status, LocalDate[] voucherDate, Long officeId) {
        return voucherMapper.selectPage(pageParam, period, voucherWord, status, voucherDate, officeId);
    }

    // ========== 收款 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createReceipt(LawFinReceiptDO receipt, Long userId) {
        receipt.setId(null);
        receipt.setReceiptNo(noRedisDAO.generate(LawNoRedisDAO.RECEIPT_NO_PREFIX));
        receipt.setOperatorUserId(userId);
        receipt.setInvoiced(Boolean.FALSE);
        receipt.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        receiptMapper.insert(receipt);
        // 增加账户余额
        if (receipt.getAccountId() != null && receipt.getAmount() != null) {
            LawFinAccountDO account = accountMapper.selectById(receipt.getAccountId());
            if (account != null) {
                accountMapper.updateById(new LawFinAccountDO().setId(account.getId())
                        .setBalance(ObjUtil.defaultIfNull(account.getBalance(), BigDecimal.ZERO)
                                .add(receipt.getAmount())));
            }
        }
        // 回写案件已收律师费，驱动案件的收款进度与提成结算
        if (receipt.getCaseId() != null) {
            caseService.addReceivedAmount(receipt.getCaseId(), receipt.getAmount());
        }
        return receipt.getId();
    }

    @Override
    public void deleteReceipt(Long id) {
        LawFinReceiptDO receipt = receiptMapper.selectById(id);
        if (receipt == null) {
            throw exception(FIN_RECEIPT_NOT_EXISTS);
        }
        receiptMapper.deleteById(id);
    }

    @Override
    public LawFinReceiptDO getReceipt(Long id) {
        return receiptMapper.selectById(id);
    }

    @Override
    public PageResult<LawFinReceiptDO> getReceiptPage(PageParam pageParam, String receiptNo, Integer billType,
                                                      Long caseId, Long clientId, LocalDate[] receiptDate,
                                                      Long officeId) {
        return receiptMapper.selectPage(pageParam, receiptNo, billType, caseId, clientId, receiptDate, officeId);
    }

    // ========== 付款 ==========

    @Override
    public Long createPayment(LawFinPaymentDO payment, Long userId) {
        payment.setId(null);
        payment.setPaymentNo(noRedisDAO.generate(LawNoRedisDAO.PAYMENT_NO_PREFIX));
        payment.setStatus(LawAuditStatusEnum.DRAFT.getStatus());
        payment.setPaid(Boolean.FALSE);
        payment.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        paymentMapper.insert(payment);
        return payment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitPayment(Long id, Long userId) {
        LawFinPaymentDO payment = validatePaymentExists(id);
        Map<String, Object> variables = new HashMap<>();
        variables.put("billType", payment.getBillType());
        variables.put("caseId", payment.getCaseId());
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.PAYMENT.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("付款申请：{}（¥{}）", payment.getPayeeName(), payment.getAmount()))
                .setAmount(payment.getAmount())
                .setStartUserId(userId)
                .setVariables(variables));
        paymentMapper.updateById(new LawFinPaymentDO().setId(id)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus()).setFlowInstanceId(instanceId));
    }

    @Override
    public void updatePaymentStatus(Long id, Integer status, String reason) {
        if (paymentMapper.selectById(id) == null) {
            log.error("[updatePaymentStatus][付款单({}) 不存在]", id);
            return;
        }
        paymentMapper.updateById(new LawFinPaymentDO().setId(id).setStatus(status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmPayment(Long id, Long userId) {
        LawFinPaymentDO payment = validatePaymentExists(id);
        if (!LawAuditStatusEnum.isApprove(payment.getStatus())) {
            throw exception(FIN_PAYMENT_NOT_APPROVED);
        }
        // 校验并扣减账户余额
        if (payment.getAccountId() != null) {
            LawFinAccountDO account = validateAccountExists(payment.getAccountId());
            BigDecimal balance = ObjUtil.defaultIfNull(account.getBalance(), BigDecimal.ZERO);
            if (balance.compareTo(payment.getAmount()) < 0) {
                throw exception(FIN_ACCOUNT_BALANCE_NOT_ENOUGH, account.getName());
            }
            accountMapper.updateById(new LawFinAccountDO().setId(account.getId())
                    .setBalance(balance.subtract(payment.getAmount())));
        }
        paymentMapper.updateById(new LawFinPaymentDO().setId(id)
                .setPaid(Boolean.TRUE).setCashierUserId(userId).setPaymentDate(LocalDate.now()));
        // 来源为报销单时，回写报销单的付款状态
        if (ObjUtil.equal(payment.getSourceType(), PAYMENT_SOURCE_EXPENSE) && payment.getSourceId() != null) {
            LawExpenseDO expense = expenseMapper.selectById(payment.getSourceId());
            if (expense != null) {
                expenseMapper.updateById(new LawExpenseDO().setId(expense.getId())
                        .setPaid(Boolean.TRUE).setPayTime(LocalDateTime.now()).setPaymentId(id));
            }
        }
    }

    @Override
    public void deletePayment(Long id) {
        validatePaymentExists(id);
        paymentMapper.deleteById(id);
    }

    private LawFinPaymentDO validatePaymentExists(Long id) {
        LawFinPaymentDO payment = paymentMapper.selectById(id);
        if (payment == null) {
            throw exception(FIN_PAYMENT_NOT_EXISTS);
        }
        return payment;
    }

    @Override
    public LawFinPaymentDO getPayment(Long id) {
        return paymentMapper.selectById(id);
    }

    @Override
    public PageResult<LawFinPaymentDO> getPaymentPage(PageParam pageParam, String paymentNo, Integer billType,
                                                      Integer status, Boolean paid, LocalDate[] paymentDate,
                                                      Long officeId) {
        return paymentMapper.selectPage(pageParam, paymentNo, billType, status, paid, paymentDate, officeId);
    }

    // ========== 律师提成结算 ==========

    @Override
    public LawFinSettlementDO calculateSettlement(Long caseId, String period) {
        LawCaseDO caseDO = caseMapper.selectById(caseId);
        if (caseDO == null) {
            throw exception(CASE_NOT_EXISTS);
        }
        // 1. 结算基数 = 案件已收律师费
        BigDecimal received = ObjUtil.defaultIfNull(caseDO.getReceivedAmount(), BigDecimal.ZERO);
        // 2. 案件成本 = 该案件已审批通过的报销合计
        BigDecimal cost = expenseMapper.selectListByCaseId(caseId).stream()
                .filter(expense -> LawAuditStatusEnum.isApprove(expense.getStatus()))
                .map(expense -> ObjUtil.defaultIfNull(expense.getApprovedAmount(),
                        ObjUtil.defaultIfNull(expense.getTotalAmount(), BigDecimal.ZERO)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 3. 可分配金额
        BigDecimal distributable = received.subtract(cost).max(BigDecimal.ZERO);

        // 4. 取主办律师的提成比例；未配置时按 0 计，由财务人工填写
        LawStaffDO leaderStaff = caseDO.getLeaderUserId() == null
                ? null : staffMapper.selectByUserId(caseDO.getLeaderUserId());
        BigDecimal lawyerRatio = leaderStaff != null && leaderStaff.getCommissionRatio() != null
                ? leaderStaff.getCommissionRatio() : BigDecimal.ZERO;
        LawStaffDO sourceStaff = caseDO.getSourceUserId() == null
                ? null : staffMapper.selectByUserId(caseDO.getSourceUserId());
        BigDecimal sourceRatio = sourceStaff != null && sourceStaff.getSourceCommissionRatio() != null
                ? sourceStaff.getSourceCommissionRatio() : BigDecimal.ZERO;

        BigDecimal sourceAmount = ratioAmount(distributable, sourceRatio);
        BigDecimal lawyerAmount = ratioAmount(distributable, lawyerRatio);
        BigDecimal firmAmount = distributable.subtract(sourceAmount).subtract(lawyerAmount).max(BigDecimal.ZERO);
        BigDecimal firmRatio = distributable.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : firmAmount.multiply(BigDecimal.valueOf(100))
                .divide(distributable, 2, RoundingMode.HALF_UP);

        LawFinSettlementDO settlement = new LawFinSettlementDO()
                .setPeriod(StrUtil.blankToDefault(period, YearMonth.now().toString()))
                .setCaseId(caseId)
                .setLawyerUserId(caseDO.getLeaderUserId())
                .setSourceUserId(caseDO.getSourceUserId())
                .setReceivedAmount(received)
                .setCostAmount(cost)
                .setTaxAmount(BigDecimal.ZERO)
                .setDistributableAmount(distributable)
                .setSourceRatio(sourceRatio).setSourceAmount(sourceAmount)
                .setLawyerRatio(lawyerRatio).setLawyerAmount(lawyerAmount)
                .setFirmRatio(firmRatio).setFirmAmount(firmAmount)
                .setOfficeRatio(BigDecimal.ZERO).setOfficeAmount(BigDecimal.ZERO)
                .setStatus(LawAuditStatusEnum.DRAFT.getStatus())
                .setPaid(Boolean.FALSE);
        settlement.setOfficeId(caseDO.getOfficeId());
        return settlement;
    }

    private BigDecimal ratioAmount(BigDecimal base, BigDecimal ratio) {
        if (base == null || ratio == null) {
            return BigDecimal.ZERO;
        }
        return base.multiply(ratio).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public Long createSettlement(LawFinSettlementDO settlement) {
        // 同一案件同一期间只允许一张结算单，避免重复发放
        if (settlement.getCaseId() != null && StrUtil.isNotBlank(settlement.getPeriod())
                && settlementMapper.selectByCaseIdAndPeriod(settlement.getCaseId(), settlement.getPeriod()) != null) {
            throw exception(FIN_SETTLEMENT_ALREADY_EXISTS);
        }
        settlement.setId(null);
        settlement.setSettlementNo(noRedisDAO.generate(LawNoRedisDAO.SETTLEMENT_NO_PREFIX));
        settlement.setStatus(LawAuditStatusEnum.DRAFT.getStatus());
        settlement.setPaid(Boolean.FALSE);
        if (settlement.getOfficeId() == null) {
            settlement.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        }
        settlementMapper.insert(settlement);
        return settlement.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitSettlement(Long id, Long userId) {
        LawFinSettlementDO settlement = validateSettlementExists(id);
        if (!LawAuditStatusEnum.isDraft(settlement.getStatus())) {
            throw exception(FIN_SETTLEMENT_NOT_DRAFT);
        }
        Map<String, Object> variables = new HashMap<>();
        variables.put("caseId", settlement.getCaseId());
        variables.put("period", settlement.getPeriod());
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.SETTLEMENT.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("律师提成结算：{}（¥{}）",
                        settlement.getPeriod(), settlement.getLawyerAmount()))
                .setAmount(settlement.getLawyerAmount())
                .setStartUserId(userId)
                .setVariables(variables));
        settlementMapper.updateById(new LawFinSettlementDO().setId(id)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus()).setFlowInstanceId(instanceId));
    }

    @Override
    public void updateSettlementStatus(Long id, Integer status, String reason) {
        if (settlementMapper.selectById(id) == null) {
            log.error("[updateSettlementStatus][结算单({}) 不存在]", id);
            return;
        }
        settlementMapper.updateById(new LawFinSettlementDO().setId(id).setStatus(status));
    }

    @Override
    public void deleteSettlement(Long id) {
        LawFinSettlementDO settlement = validateSettlementExists(id);
        if (!LawAuditStatusEnum.isDraft(settlement.getStatus())) {
            throw exception(FIN_SETTLEMENT_NOT_DRAFT);
        }
        settlementMapper.deleteById(id);
    }

    private LawFinSettlementDO validateSettlementExists(Long id) {
        LawFinSettlementDO settlement = settlementMapper.selectById(id);
        if (settlement == null) {
            throw exception(FIN_SETTLEMENT_NOT_EXISTS);
        }
        return settlement;
    }

    @Override
    public LawFinSettlementDO getSettlement(Long id) {
        return settlementMapper.selectById(id);
    }

    @Override
    public PageResult<LawFinSettlementDO> getSettlementPage(PageParam pageParam, String period, Long lawyerUserId,
                                                            Long caseId, Integer status, Boolean paid,
                                                            Long officeId) {
        return settlementMapper.selectPage(pageParam, period, lawyerUserId, caseId, status, paid, officeId);
    }

    // ========== 发票 ==========

    @Override
    public Long createInvoice(LawFinInvoiceDO invoice, Long userId) {
        invoice.setId(null);
        invoice.setApplyNo(noRedisDAO.generate(LawNoRedisDAO.INVOICE_NO_PREFIX));
        invoice.setApplyUserId(userId);
        invoice.setStatus(LawAuditStatusEnum.DRAFT.getStatus());
        invoice.setInvoiceStatus(0);
        invoice.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        invoiceMapper.insert(invoice);
        return invoice.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitInvoice(Long id, Long userId) {
        LawFinInvoiceDO invoice = validateInvoiceExists(id);
        Map<String, Object> variables = new HashMap<>();
        variables.put("caseId", invoice.getCaseId());
        variables.put("invoiceType", invoice.getInvoiceType());
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.INVOICE.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("开票申请：{}（¥{}）", invoice.getTitle(), invoice.getAmount()))
                .setAmount(invoice.getAmount())
                .setStartUserId(userId)
                .setVariables(variables));
        invoiceMapper.updateById(new LawFinInvoiceDO().setId(id)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus()).setFlowInstanceId(instanceId));
    }

    @Override
    public void updateInvoiceStatus(Long id, Integer status, String reason) {
        if (invoiceMapper.selectById(id) == null) {
            log.error("[updateInvoiceStatus][开票申请({}) 不存在]", id);
            return;
        }
        invoiceMapper.updateById(new LawFinInvoiceDO().setId(id).setStatus(status));
    }

    @Override
    public void issueInvoice(Long id, String invoiceNo, String invoiceCode, LocalDate invoiceDate, String fileUrl) {
        LawFinInvoiceDO invoice = validateInvoiceExists(id);
        invoiceMapper.updateById(new LawFinInvoiceDO().setId(id)
                .setInvoiceNo(invoiceNo).setInvoiceCode(invoiceCode)
                .setInvoiceDate(invoiceDate).setFileUrl(fileUrl)
                .setInvoiceStatus(INVOICE_STATUS_ISSUED));
        // 回写收款单的开票状态
        if (invoice.getReceiptId() != null) {
            receiptMapper.updateById(new LawFinReceiptDO().setId(invoice.getReceiptId())
                    .setInvoiced(Boolean.TRUE).setInvoiceId(id));
        }
    }

    @Override
    public void deleteInvoice(Long id) {
        validateInvoiceExists(id);
        invoiceMapper.deleteById(id);
    }

    private LawFinInvoiceDO validateInvoiceExists(Long id) {
        LawFinInvoiceDO invoice = invoiceMapper.selectById(id);
        if (invoice == null) {
            throw exception(FIN_INVOICE_NOT_EXISTS);
        }
        return invoice;
    }

    @Override
    public LawFinInvoiceDO getInvoice(Long id) {
        return invoiceMapper.selectById(id);
    }

    @Override
    public PageResult<LawFinInvoiceDO> getInvoicePage(PageParam pageParam, String title, Integer status,
                                                      Integer invoiceStatus, Long caseId, Long clientId,
                                                      LocalDate[] invoiceDate, Long officeId) {
        return invoiceMapper.selectPage(pageParam, title, status, invoiceStatus, caseId, clientId,
                invoiceDate, officeId);
    }

    // ==================== 审批回调 ====================

    /**
     * 付款审批回调处理器
     */
    @Service
    public static class LawPaymentFlowHandler implements LawFlowBizHandler {

        @Resource
        @Lazy
        private LawFinanceService financeService;

        @Override
        public Integer getBizType() {
            return LawFlowBizTypeEnum.PAYMENT.getType();
        }

        @Override
        public void onFlowFinish(Long bizId, Integer status, String reason) {
            financeService.updatePaymentStatus(bizId, status, reason);
        }

    }

    /**
     * 开票审批回调处理器
     */
    @Service
    public static class LawInvoiceFlowHandler implements LawFlowBizHandler {

        @Resource
        @Lazy
        private LawFinanceService financeService;

        @Override
        public Integer getBizType() {
            return LawFlowBizTypeEnum.INVOICE.getType();
        }

        @Override
        public void onFlowFinish(Long bizId, Integer status, String reason) {
            financeService.updateInvoiceStatus(bizId, status, reason);
        }

    }

    /**
     * 结算审批回调处理器
     */
    @Service
    public static class LawSettlementFlowHandler implements LawFlowBizHandler {

        @Resource
        @Lazy
        private LawFinanceService financeService;

        @Override
        public Integer getBizType() {
            return LawFlowBizTypeEnum.SETTLEMENT.getType();
        }

        @Override
        public void onFlowFinish(Long bizId, Integer status, String reason) {
            financeService.updateSettlementStatus(bizId, status, reason);
        }

    }

}
