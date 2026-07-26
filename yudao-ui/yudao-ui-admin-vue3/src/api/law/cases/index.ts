import request from '@/config/axios'
import type { LawCasePartyVO } from '@/api/law/conflict'

/** 案件团队成员 */
export interface LawCaseMemberVO {
  id?: number
  caseId?: number
  userId: number
  /** 办案角色：1-主办 2-协办 3-助理 4-实习 5-督办 6-行政 */
  memberRole: number
  writePermission?: boolean
  shareRatio?: number
  workHours?: number
  remark?: string
}

/** 案件 */
export interface LawCaseVO {
  id?: number
  caseNo?: string
  name: string
  clientId: number
  clientName?: string
  caseType: number
  cause?: string
  stage?: string
  courtName?: string
  courtCaseNo?: string
  judgeName?: string
  leaderUserId: number
  leaderUserName?: string
  sourceUserId?: number
  sourceUserName?: string
  sourceType?: number
  officeId?: number
  officeName?: string
  targetAmount?: number
  chargeType: number
  contractAmount?: number
  receivedAmount?: number
  riskRatio?: number
  hourlyRate?: number
  entrustDate?: string
  contractNo?: string
  filingDate?: string
  closeDate?: string
  closeType?: string
  closeResult?: string
  status?: number
  /** 必须先通过利冲审查才能登记案件 */
  conflictCheckId?: number
  conflictResult?: number
  secretLevel?: number
  important?: boolean
  lastProgressTime?: string
  archiveNo?: string
  description?: string
  remark?: string
  parties?: LawCasePartyVO[]
  members?: LawCaseMemberVO[]
  memberNames?: string[]
}

export const LawCaseApi = {
  createCase: (data: LawCaseVO) => request.post({ url: '/law/case/create', data }),

  updateCase: (data: LawCaseVO) => request.put({ url: '/law/case/update', data }),

  deleteCase: (id: number) => request.delete({ url: '/law/case/delete', params: { id } }),

  /** 提交立案审批 */
  submitCase: (id: number) => request.put({ url: '/law/case/submit', params: { id } }),

  closeCase: (data: any) => request.put({ url: '/law/case/close', data }),

  archiveCase: (id: number, archiveNo?: string) =>
    request.put({ url: '/law/case/archive', params: { id, archiveNo } }),

  updateCaseStatus: (id: number, status: number) =>
    request.put({ url: '/law/case/update-status', params: { id, status } }),

  getCase: (id: number) => request.get({ url: '/law/case/get', params: { id } }),

  getCasePage: (params: any) => request.get({ url: '/law/case/page', params }),

  exportCase: (params: any) => request.download({ url: '/law/case/export-excel', params }),

  // ========== 办案团队 ==========

  createCaseMember: (data: LawCaseMemberVO) => request.post({ url: '/law/case/member/create', data }),

  updateCaseMember: (data: LawCaseMemberVO) => request.put({ url: '/law/case/member/update', data }),

  deleteCaseMember: (id: number) => request.delete({ url: '/law/case/member/delete', params: { id } }),

  getCaseMemberList: (caseId: number) => request.get({ url: '/law/case/member/list', params: { caseId } })
}

/** 案件在线协作：进展、任务、日程 */
export const LawCaseCollaborationApi = {
  createProgress: (data: any) => request.post({ url: '/law/case-collaboration/progress/create', data }),

  deleteProgress: (id: number) =>
    request.delete({ url: '/law/case-collaboration/progress/delete', params: { id } }),

  getProgressPage: (params: any) => request.get({ url: '/law/case-collaboration/progress/page', params }),

  createTask: (data: any) => request.post({ url: '/law/case-collaboration/task/create', data }),

  updateTask: (data: any) => request.put({ url: '/law/case-collaboration/task/update', data }),

  finishTask: (id: number, result?: string) =>
    request.put({ url: '/law/case-collaboration/task/finish', params: { id, result } }),

  deleteTask: (id: number) => request.delete({ url: '/law/case-collaboration/task/delete', params: { id } }),

  getTaskPage: (params: any) => request.get({ url: '/law/case-collaboration/task/page', params }),

  getMyTodoTaskCount: () => request.get({ url: '/law/case-collaboration/task/my-todo-count' }),

  createSchedule: (data: any) => request.post({ url: '/law/case-collaboration/schedule/create', data }),

  updateSchedule: (data: any) => request.put({ url: '/law/case-collaboration/schedule/update', data }),

  finishSchedule: (id: number) =>
    request.put({ url: '/law/case-collaboration/schedule/finish', params: { id } }),

  deleteSchedule: (id: number) =>
    request.delete({ url: '/law/case-collaboration/schedule/delete', params: { id } }),

  getSchedulePage: (params: any) => request.get({ url: '/law/case-collaboration/schedule/page', params }),

  /** 日历视图 */
  getScheduleCalendar: (params: any) =>
    request.get({ url: '/law/case-collaboration/schedule/calendar', params }),

  /** 临近到期的关键期限（开庭/举证/上诉等） */
  getDeadlineAlert: (days = 7) =>
    request.get({ url: '/law/case-collaboration/schedule/deadline-alert', params: { days } })
}
