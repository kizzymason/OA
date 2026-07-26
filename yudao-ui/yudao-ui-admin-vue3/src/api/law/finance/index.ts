import request from '@/config/axios'

export const LawFinanceApi = {
  // ========== 账户（出纳） ==========
  createAccount: (data: any) => request.post({ url: '/law/finance/account/create', data }),
  updateAccount: (data: any) => request.put({ url: '/law/finance/account/update', data }),
  deleteAccount: (id: number) => request.delete({ url: '/law/finance/account/delete', params: { id } }),
  getAccountList: (params?: any) => request.get({ url: '/law/finance/account/list', params }),

  // ========== 会计科目 ==========
  createSubject: (data: any) => request.post({ url: '/law/finance/subject/create', data }),
  updateSubject: (data: any) => request.put({ url: '/law/finance/subject/update', data }),
  deleteSubject: (id: number) => request.delete({ url: '/law/finance/subject/delete', params: { id } }),
  getSubjectList: (params?: any) => request.get({ url: '/law/finance/subject/list', params }),

  // ========== 会计凭证 ==========
  /** 创建凭证。后端会校验借贷平衡，不平衡直接拒绝 */
  createVoucher: (data: { voucher: any; entries: any[] }) =>
    request.post({ url: '/law/finance/voucher/create', data }),
  updateVoucher: (data: { voucher: any; entries: any[] }) =>
    request.put({ url: '/law/finance/voucher/update', data }),
  deleteVoucher: (id: number) => request.delete({ url: '/law/finance/voucher/delete', params: { id } }),
  auditVoucher: (id: number) => request.put({ url: '/law/finance/voucher/audit', params: { id } }),
  /** 记账入账。入账后不可修改，只能红冲 */
  postVoucher: (id: number) => request.put({ url: '/law/finance/voucher/post', params: { id } }),
  reverseVoucher: (id: number) => request.post({ url: '/law/finance/voucher/reverse', params: { id } }),
  getVoucher: (id: number) => request.get({ url: '/law/finance/voucher/get', params: { id } }),
  getVoucherEntryList: (voucherId: number) =>
    request.get({ url: '/law/finance/voucher/entry-list', params: { voucherId } }),
  getVoucherPage: (params: any) => request.get({ url: '/law/finance/voucher/page', params }),

  // ========== 收付款 ==========
  createReceipt: (data: any) => request.post({ url: '/law/finance/receipt/create', data }),
  deleteReceipt: (id: number) => request.delete({ url: '/law/finance/receipt/delete', params: { id } }),
  getReceipt: (id: number) => request.get({ url: '/law/finance/receipt/get', params: { id } }),
  getReceiptPage: (params: any) => request.get({ url: '/law/finance/receipt/page', params }),

  createPayment: (data: any) => request.post({ url: '/law/finance/payment/create', data }),
  submitPayment: (id: number) => request.put({ url: '/law/finance/payment/submit', params: { id } }),
  confirmPayment: (id: number) => request.put({ url: '/law/finance/payment/confirm', params: { id } }),
  deletePayment: (id: number) => request.delete({ url: '/law/finance/payment/delete', params: { id } }),
  getPayment: (id: number) => request.get({ url: '/law/finance/payment/get', params: { id } }),
  getPaymentPage: (params: any) => request.get({ url: '/law/finance/payment/page', params }),

  // ========== 律师提成结算 ==========
  /** 依据案件收款、成本与各方比例自动试算 */
  calculateSettlement: (caseId: number, period?: string) =>
    request.get({ url: '/law/finance/settlement/calculate', params: { caseId, period } }),
  createSettlement: (data: any) => request.post({ url: '/law/finance/settlement/create', data }),
  submitSettlement: (id: number) => request.put({ url: '/law/finance/settlement/submit', params: { id } }),
  deleteSettlement: (id: number) =>
    request.delete({ url: '/law/finance/settlement/delete', params: { id } }),
  getSettlement: (id: number) => request.get({ url: '/law/finance/settlement/get', params: { id } }),
  getSettlementPage: (params: any) => request.get({ url: '/law/finance/settlement/page', params }),

  // ========== 发票 ==========
  createInvoice: (data: any) => request.post({ url: '/law/finance/invoice/create', data }),
  submitInvoice: (id: number) => request.put({ url: '/law/finance/invoice/submit', params: { id } }),
  issueInvoice: (params: any) => request.put({ url: '/law/finance/invoice/issue', params }),
  deleteInvoice: (id: number) => request.delete({ url: '/law/finance/invoice/delete', params: { id } }),
  getInvoice: (id: number) => request.get({ url: '/law/finance/invoice/get', params: { id } }),
  getInvoicePage: (params: any) => request.get({ url: '/law/finance/invoice/page', params })
}
