import request from '@/config/axios'

export interface LawExpenseItemVO {
  id?: number
  expenseType: number
  subjectId?: number
  expenseDate: string
  description?: string
  amount: number
  taxAmount?: number
  invoiceNo?: string
  invoiceCount?: number
  attachments?: string
  remark?: string
}

export interface LawExpenseVO {
  id?: number
  expenseNo?: string
  title: string
  applyUserId?: number
  applyUserName?: string
  applyDate: string
  caseId?: number
  caseName?: string
  clientId?: number
  chargeToClient?: boolean
  totalAmount: number
  approvedAmount?: number
  payeeName?: string
  payeeAccount?: string
  payeeBank?: string
  status?: number
  currentNodeName?: string
  paid?: boolean
  officeName?: string
  attachments?: string
  remark?: string
  items: LawExpenseItemVO[]
}

export const LawExpenseApi = {
  createExpense: (data: LawExpenseVO) => request.post({ url: '/law/expense/create', data }),
  updateExpense: (data: LawExpenseVO) => request.put({ url: '/law/expense/update', data }),
  deleteExpense: (id: number) => request.delete({ url: '/law/expense/delete', params: { id } }),
  /** 提交审批。金额驱动多级流程自动分流 */
  submitExpense: (id: number) => request.put({ url: '/law/expense/submit', params: { id } }),
  payExpense: (id: number, paymentId?: number) =>
    request.put({ url: '/law/expense/pay', params: { id, paymentId } }),
  getExpense: (id: number) => request.get({ url: '/law/expense/get', params: { id } }),
  getExpensePage: (params: any) => request.get({ url: '/law/expense/page', params }),
  exportExpense: (params: any) => request.download({ url: '/law/expense/export-excel', params })
}
