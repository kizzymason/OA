package cn.iocoder.yudao.module.law.controller.admin.finance;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.finance.vo.voucher.LawFinVoucherSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.*;
import cn.iocoder.yudao.module.law.service.finance.LawFinanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 律所财务：出纳（账户、收付款）、会计（科目、凭证入账）、律师提成结算、开票
 */
@Tag(name = "管理后台 - 律所财务")
@RestController
@RequestMapping("/law/finance")
@Validated
public class LawFinanceController {

    @Resource
    private LawFinanceService financeService;

    // ========== 账户（出纳） ==========

    @PostMapping("/account/create")
    @Operation(summary = "创建财务账户")
    @PreAuthorize("@ss.hasPermission('law:fin-account:create')")
    public CommonResult<Long> createAccount(@Valid @RequestBody LawFinAccountDO account) {
        return success(financeService.createAccount(account));
    }

    @PutMapping("/account/update")
    @Operation(summary = "更新财务账户")
    @PreAuthorize("@ss.hasPermission('law:fin-account:update')")
    public CommonResult<Boolean> updateAccount(@Valid @RequestBody LawFinAccountDO account) {
        financeService.updateAccount(account);
        return success(true);
    }

    @DeleteMapping("/account/delete")
    @Operation(summary = "删除财务账户")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-account:delete')")
    public CommonResult<Boolean> deleteAccount(@RequestParam("id") Long id) {
        financeService.deleteAccount(id);
        return success(true);
    }

    @GetMapping("/account/list")
    @Operation(summary = "获得财务账户列表")
    @PreAuthorize("@ss.hasPermission('law:fin-account:query')")
    public CommonResult<List<LawFinAccountDO>> getAccountList(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "accountType", required = false) Integer accountType,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(financeService.getAccountList(name, accountType, status));
    }

    // ========== 会计科目 ==========

    @PostMapping("/subject/create")
    @Operation(summary = "创建会计科目")
    @PreAuthorize("@ss.hasPermission('law:fin-subject:create')")
    public CommonResult<Long> createSubject(@Valid @RequestBody LawFinSubjectDO subject) {
        return success(financeService.createSubject(subject));
    }

    @PutMapping("/subject/update")
    @Operation(summary = "更新会计科目")
    @PreAuthorize("@ss.hasPermission('law:fin-subject:update')")
    public CommonResult<Boolean> updateSubject(@Valid @RequestBody LawFinSubjectDO subject) {
        financeService.updateSubject(subject);
        return success(true);
    }

    @DeleteMapping("/subject/delete")
    @Operation(summary = "删除会计科目")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-subject:delete')")
    public CommonResult<Boolean> deleteSubject(@RequestParam("id") Long id) {
        financeService.deleteSubject(id);
        return success(true);
    }

    @GetMapping("/subject/list")
    @Operation(summary = "获得会计科目列表")
    public CommonResult<List<LawFinSubjectDO>> getSubjectList(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "code", required = false) String code,
            @RequestParam(value = "subjectType", required = false) Integer subjectType,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(financeService.getSubjectList(name, code, subjectType, status));
    }

    // ========== 会计凭证 ==========

    @PostMapping("/voucher/create")
    @Operation(summary = "创建会计凭证（自动校验借贷平衡）")
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:create')")
    public CommonResult<Long> createVoucher(@Valid @RequestBody LawFinVoucherSaveReqVO reqVO) {
        return success(financeService.createVoucher(reqVO.getVoucher(), reqVO.getEntries(), getLoginUserId()));
    }

    @PutMapping("/voucher/update")
    @Operation(summary = "更新会计凭证")
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:update')")
    public CommonResult<Boolean> updateVoucher(@Valid @RequestBody LawFinVoucherSaveReqVO reqVO) {
        financeService.updateVoucher(reqVO.getVoucher(), reqVO.getEntries());
        return success(true);
    }

    @DeleteMapping("/voucher/delete")
    @Operation(summary = "删除会计凭证")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:delete')")
    public CommonResult<Boolean> deleteVoucher(@RequestParam("id") Long id) {
        financeService.deleteVoucher(id);
        return success(true);
    }

    @PutMapping("/voucher/audit")
    @Operation(summary = "审核凭证")
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:audit')")
    public CommonResult<Boolean> auditVoucher(@RequestParam("id") Long id) {
        financeService.auditVoucher(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/voucher/post")
    @Operation(summary = "凭证记账（入账）")
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:post')")
    public CommonResult<Boolean> postVoucher(@RequestParam("id") Long id) {
        financeService.postVoucher(id, getLoginUserId());
        return success(true);
    }

    @PostMapping("/voucher/reverse")
    @Operation(summary = "凭证红冲")
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:post')")
    public CommonResult<Long> reverseVoucher(@RequestParam("id") Long id) {
        return success(financeService.reverseVoucher(id, getLoginUserId()));
    }

    @GetMapping("/voucher/get")
    @Operation(summary = "获得凭证")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:query')")
    public CommonResult<LawFinVoucherDO> getVoucher(@RequestParam("id") Long id) {
        return success(financeService.getVoucher(id));
    }

    @GetMapping("/voucher/entry-list")
    @Operation(summary = "获得凭证分录列表")
    @Parameter(name = "voucherId", description = "凭证编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:query')")
    public CommonResult<List<LawFinVoucherEntryDO>> getVoucherEntryList(@RequestParam("voucherId") Long voucherId) {
        return success(financeService.getVoucherEntryList(voucherId));
    }

    @GetMapping("/voucher/page")
    @Operation(summary = "获得凭证分页")
    @PreAuthorize("@ss.hasPermission('law:fin-voucher:query')")
    public CommonResult<PageResult<LawFinVoucherDO>> getVoucherPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "period", required = false) String period,
            @RequestParam(value = "voucherWord", required = false) String voucherWord,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "voucherDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate[] voucherDate,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(financeService.getVoucherPage(pageParam, period, voucherWord, status,
                voucherDate, officeId));
    }

    // ========== 收款 ==========

    @PostMapping("/receipt/create")
    @Operation(summary = "创建收款单（自动回写案件已收金额与账户余额）")
    @PreAuthorize("@ss.hasPermission('law:fin-receipt:create')")
    public CommonResult<Long> createReceipt(@Valid @RequestBody LawFinReceiptDO receipt) {
        return success(financeService.createReceipt(receipt, getLoginUserId()));
    }

    @DeleteMapping("/receipt/delete")
    @Operation(summary = "删除收款单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-receipt:delete')")
    public CommonResult<Boolean> deleteReceipt(@RequestParam("id") Long id) {
        financeService.deleteReceipt(id);
        return success(true);
    }

    @GetMapping("/receipt/get")
    @Operation(summary = "获得收款单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:fin-receipt:query')")
    public CommonResult<LawFinReceiptDO> getReceipt(@RequestParam("id") Long id) {
        return success(financeService.getReceipt(id));
    }

    @GetMapping("/receipt/page")
    @Operation(summary = "获得收款单分页")
    @PreAuthorize("@ss.hasPermission('law:fin-receipt:query')")
    public CommonResult<PageResult<LawFinReceiptDO>> getReceiptPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "receiptNo", required = false) String receiptNo,
            @RequestParam(value = "billType", required = false) Integer billType,
            @RequestParam(value = "caseId", required = false) Long caseId,
            @RequestParam(value = "clientId", required = false) Long clientId,
            @RequestParam(value = "receiptDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate[] receiptDate,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(financeService.getReceiptPage(pageParam, receiptNo, billType, caseId, clientId,
                receiptDate, officeId));
    }

    // ========== 付款 ==========

    @PostMapping("/payment/create")
    @Operation(summary = "创建付款单")
    @PreAuthorize("@ss.hasPermission('law:fin-payment:create')")
    public CommonResult<Long> createPayment(@Valid @RequestBody LawFinPaymentDO payment) {
        return success(financeService.createPayment(payment, getLoginUserId()));
    }

    @PutMapping("/payment/submit")
    @Operation(summary = "提交付款审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-payment:update')")
    public CommonResult<Boolean> submitPayment(@RequestParam("id") Long id) {
        financeService.submitPayment(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/payment/confirm")
    @Operation(summary = "出纳确认付款（扣减账户余额）")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-payment:confirm')")
    public CommonResult<Boolean> confirmPayment(@RequestParam("id") Long id) {
        financeService.confirmPayment(id, getLoginUserId());
        return success(true);
    }

    @DeleteMapping("/payment/delete")
    @Operation(summary = "删除付款单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-payment:delete')")
    public CommonResult<Boolean> deletePayment(@RequestParam("id") Long id) {
        financeService.deletePayment(id);
        return success(true);
    }

    @GetMapping("/payment/get")
    @Operation(summary = "获得付款单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:fin-payment:query')")
    public CommonResult<LawFinPaymentDO> getPayment(@RequestParam("id") Long id) {
        return success(financeService.getPayment(id));
    }

    @GetMapping("/payment/page")
    @Operation(summary = "获得付款单分页")
    @PreAuthorize("@ss.hasPermission('law:fin-payment:query')")
    public CommonResult<PageResult<LawFinPaymentDO>> getPaymentPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "paymentNo", required = false) String paymentNo,
            @RequestParam(value = "billType", required = false) Integer billType,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "paid", required = false) Boolean paid,
            @RequestParam(value = "paymentDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate[] paymentDate,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(financeService.getPaymentPage(pageParam, paymentNo, billType, status, paid,
                paymentDate, officeId));
    }

    // ========== 律师提成结算 ==========

    @GetMapping("/settlement/calculate")
    @Operation(summary = "试算律师提成结算单")
    @PreAuthorize("@ss.hasPermission('law:fin-settlement:create')")
    public CommonResult<LawFinSettlementDO> calculateSettlement(
            @RequestParam("caseId") Long caseId,
            @RequestParam(value = "period", required = false) String period) {
        return success(financeService.calculateSettlement(caseId, period));
    }

    @PostMapping("/settlement/create")
    @Operation(summary = "创建律师提成结算单")
    @PreAuthorize("@ss.hasPermission('law:fin-settlement:create')")
    public CommonResult<Long> createSettlement(@Valid @RequestBody LawFinSettlementDO settlement) {
        return success(financeService.createSettlement(settlement));
    }

    @PutMapping("/settlement/submit")
    @Operation(summary = "提交结算审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-settlement:update')")
    public CommonResult<Boolean> submitSettlement(@RequestParam("id") Long id) {
        financeService.submitSettlement(id, getLoginUserId());
        return success(true);
    }

    @DeleteMapping("/settlement/delete")
    @Operation(summary = "删除结算单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-settlement:delete')")
    public CommonResult<Boolean> deleteSettlement(@RequestParam("id") Long id) {
        financeService.deleteSettlement(id);
        return success(true);
    }

    @GetMapping("/settlement/get")
    @Operation(summary = "获得结算单")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:fin-settlement:query')")
    public CommonResult<LawFinSettlementDO> getSettlement(@RequestParam("id") Long id) {
        return success(financeService.getSettlement(id));
    }

    @GetMapping("/settlement/page")
    @Operation(summary = "获得结算单分页")
    @PreAuthorize("@ss.hasPermission('law:fin-settlement:query')")
    public CommonResult<PageResult<LawFinSettlementDO>> getSettlementPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "period", required = false) String period,
            @RequestParam(value = "lawyerUserId", required = false) Long lawyerUserId,
            @RequestParam(value = "caseId", required = false) Long caseId,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "paid", required = false) Boolean paid,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(financeService.getSettlementPage(pageParam, period, lawyerUserId, caseId,
                status, paid, officeId));
    }

    // ========== 发票 ==========

    @PostMapping("/invoice/create")
    @Operation(summary = "创建开票申请")
    @PreAuthorize("@ss.hasPermission('law:fin-invoice:create')")
    public CommonResult<Long> createInvoice(@Valid @RequestBody LawFinInvoiceDO invoice) {
        return success(financeService.createInvoice(invoice, getLoginUserId()));
    }

    @PutMapping("/invoice/submit")
    @Operation(summary = "提交开票审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-invoice:update')")
    public CommonResult<Boolean> submitInvoice(@RequestParam("id") Long id) {
        financeService.submitInvoice(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/invoice/issue")
    @Operation(summary = "登记已开具的发票")
    @PreAuthorize("@ss.hasPermission('law:fin-invoice:issue')")
    public CommonResult<Boolean> issueInvoice(
            @RequestParam("id") Long id,
            @RequestParam("invoiceNo") String invoiceNo,
            @RequestParam(value = "invoiceCode", required = false) String invoiceCode,
            @RequestParam("invoiceDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate invoiceDate,
            @RequestParam(value = "fileUrl", required = false) String fileUrl) {
        financeService.issueInvoice(id, invoiceNo, invoiceCode, invoiceDate, fileUrl);
        return success(true);
    }

    @DeleteMapping("/invoice/delete")
    @Operation(summary = "删除开票申请")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:fin-invoice:delete')")
    public CommonResult<Boolean> deleteInvoice(@RequestParam("id") Long id) {
        financeService.deleteInvoice(id);
        return success(true);
    }

    @GetMapping("/invoice/get")
    @Operation(summary = "获得开票申请")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:fin-invoice:query')")
    public CommonResult<LawFinInvoiceDO> getInvoice(@RequestParam("id") Long id) {
        return success(financeService.getInvoice(id));
    }

    @GetMapping("/invoice/page")
    @Operation(summary = "获得开票申请分页")
    @PreAuthorize("@ss.hasPermission('law:fin-invoice:query')")
    public CommonResult<PageResult<LawFinInvoiceDO>> getInvoicePage(
            @Valid PageParam pageParam,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "invoiceStatus", required = false) Integer invoiceStatus,
            @RequestParam(value = "caseId", required = false) Long caseId,
            @RequestParam(value = "clientId", required = false) Long clientId,
            @RequestParam(value = "invoiceDate", required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate[] invoiceDate,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(financeService.getInvoicePage(pageParam, title, status, invoiceStatus, caseId,
                clientId, invoiceDate, officeId));
    }

}
