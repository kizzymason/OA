import request from '@/config/axios'

/** 案件当事人 */
export interface LawCasePartyVO {
  id?: number
  /** 当事人角色：1-我方 2-对方 3-第三人 4-关联方 */
  partyRole: number
  /** 主体类型：1-自然人 2-法人 3-非法人组织 4-机关 */
  partyType: number
  name: string
  nameNormalized?: string
  idType?: number
  idNumber?: string
  creditCode?: string
  legalPerson?: string
  phone?: string
  address?: string
  litigationStatus?: string
  relatedPartyId?: number
  relationship?: string
  remark?: string
}

/** 利益冲突命中明细 */
export interface LawConflictCheckItemVO {
  id: number
  ruleType: number
  ruleName: string
  /** 风险等级：0-无 1-低 2-中 3-高 4-禁止 */
  riskLevel: number
  /** 匹配方式：1-证件号 2-名称完全一致 3-归一化名称 4-法院案号 */
  matchType: number
  matchScore: number
  sourceName: string
  sourceRole: number
  targetName: string
  targetRole: number
  targetCaseId?: number
  targetCaseNo?: string
  targetCaseName?: string
  targetCaseStatus?: number
  targetOfficeName?: string
  targetLeaderUserId?: number
  description: string
  /** 人工复核：1-确认冲突 2-排除 3-已豁免 */
  reviewResult?: number
  reviewRemark?: string
}

/** 利益冲突审查单 */
export interface LawConflictCheckVO {
  id?: number
  checkNo?: string
  caseName: string
  caseType?: number
  cause?: string
  courtCaseNo?: string
  clientId?: number
  clientName?: string
  leaderUserId: number
  leaderUserName?: string
  targetAmount?: number
  description?: string
  applyUserId?: number
  applyUserName?: string
  applyTime?: string
  officeId?: number
  officeName?: string
  riskLevel?: number
  riskLevelName?: string
  riskSuggestion?: string
  hitCount?: number
  checkTime?: string
  checkCost?: number
  scanCount?: number
  checkResult?: number
  conclusion?: string
  isolationMeasure?: string
  consentFileUrl?: string
  status?: number
  flowInstanceId?: number
  caseId?: number
  parties: LawCasePartyVO[]
  items?: LawConflictCheckItemVO[]
}

export const LawConflictApi = {
  /** 创建利冲审查单，后端会立即执行跨分所全所检索 */
  createConflictCheck: (data: LawConflictCheckVO) =>
    request.post({ url: '/law/conflict-check/create', data }),

  updateConflictCheck: (data: LawConflictCheckVO) =>
    request.put({ url: '/law/conflict-check/update', data }),

  deleteConflictCheck: (id: number) =>
    request.delete({ url: '/law/conflict-check/delete', params: { id } }),

  /** 重新执行利冲检索 */
  recheckConflict: (id: number) => request.put({ url: '/law/conflict-check/recheck', params: { id } }),

  /** 提交利冲审批。若存在禁止级冲突，后端会直接拦截 */
  submitConflictCheck: (id: number) => request.put({ url: '/law/conflict-check/submit', params: { id } }),

  /** 录入审查结论 */
  auditConflictCheck: (data: any) => request.put({ url: '/law/conflict-check/audit', data }),

  /** 人工复核某条命中 */
  reviewItem: (itemId: number, reviewResult: number, remark?: string) =>
    request.put({ url: '/law/conflict-check/review-item', params: { itemId, reviewResult, remark } }),

  getConflictCheck: (id: number) => request.get({ url: '/law/conflict-check/get', params: { id } }),

  getConflictCheckPage: (params: any) => request.get({ url: '/law/conflict-check/page', params }),

  // ========== 利冲规则配置 ==========

  getRuleList: (status?: number) => request.get({ url: '/law/conflict-rule/list', params: { status } }),

  getRuleTypeList: () => request.get({ url: '/law/conflict-rule/rule-type-list' }),

  createRule: (data: any) => request.post({ url: '/law/conflict-rule/create', data }),

  updateRule: (data: any) => request.put({ url: '/law/conflict-rule/update', data }),

  deleteRule: (id: number) => request.delete({ url: '/law/conflict-rule/delete', params: { id } })
}
