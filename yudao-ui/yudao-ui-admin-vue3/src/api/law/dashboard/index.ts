import request from '@/config/axios'

/** 管理驾驶舱数据 */
export interface LawDashboardVO {
  summary: {
    caseTotal: number
    caseRunning: number
    caseYearNew: number
    caseYearClosed: number
    clientTotal: number
    lawyerTotal: number
    officeTotal: number
    contractAmount: number
    receivedAmount: number
    paymentAmount: number
    profitAmount: number
    todoCount: number
  }
  caseTrend: Array<{ month: string; newCount: number; closedCount: number }>
  caseTypeDist: Array<{ name: string; value: number }>
  caseStatusDist: Array<{ name: string; value: number }>
  causeTop: Array<{ name: string; value: number }>
  officeCompare: Array<{
    officeId: number
    officeName: string
    caseCount: number
    runningCount: number
    lawyerCount: number
    contractAmount: number
    receivedAmount: number
    perCapitaAmount: number
  }>
  lawyerRank: Array<{
    userId: number
    userName: string
    officeName: string
    caseCount: number
    runningCount: number
    contractAmount: number
    receivedAmount: number
    yearTarget: number
    targetRate: number
  }>
  financeTrend: Array<{ month: string; income: number; expense: number; profit: number }>
  conflictStat: Array<{ name: string; value: number }>
  sealStat: Array<{ name: string; value: number }>
  riskAlert: {
    deadlineCount: number
    overdueCount: number
    staleCaseCount: number
    conflictBlockedCount: number
    sealUnreturnedCount: number
    flowTimeoutCount: number
  }
}

export const LawDashboardApi = {
  /**
   * 获得管理驾驶舱数据
   *
   * 主任看到全所汇总，分所负责人访问同一接口时数据自动收敛为本分所口径
   */
  getDashboard: (officeId?: number) =>
    request.get({ url: '/law/dashboard/get', params: { officeId } }),

  getOfficeCompare: () => request.get({ url: '/law/dashboard/office-compare' }),

  getLawyerRank: () => request.get({ url: '/law/dashboard/lawyer-rank' }),

  getConflictBlocked: (limit = 10) =>
    request.get({ url: '/law/dashboard/conflict-blocked', params: { limit } })
}
