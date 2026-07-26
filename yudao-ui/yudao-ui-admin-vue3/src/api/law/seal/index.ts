import request from '@/config/axios'

/** 印章 */
export interface LawSealVO {
  id?: number
  name: string
  code?: string
  /** 印章类型：1-公章 2-合同章 3-财务章 4-发票章 5-法人章 6-分所章 7-案件章 8-执业章 */
  sealType: number
  imageUrl?: string
  keeperUserId: number
  backupKeeperUserId?: number
  storageLocation?: string
  enableDate?: string
  recordNo?: string
  allowOnline?: boolean
  allowTakeOut?: boolean
  useCount?: number
  status: number
  remark?: string
}

/** 待盖章文件，含在线盖章的坐标信息 */
export interface LawSealApplyFileVO {
  id?: number
  name: string
  url: string
  size?: number
  sealedUrl?: string
  sealPage?: number
  /** 盖章位置 X，按页面宽度百分比 0-100 */
  sealX?: number
  /** 盖章位置 Y，按页面高度百分比 0-100 */
  sealY?: number
  sealScale?: number
  acrossPage?: boolean
  sealed?: boolean
}

/** 用章申请 */
export interface LawSealApplyVO {
  id?: number
  applyNo?: string
  sealId: number
  sealName?: string
  /** 用章方式：1-现场用印 2-在线电子盖章 3-印章外带 */
  useType: number
  applyUserId?: number
  applyTime?: string
  fileName: string
  purpose: string
  caseId?: number
  clientId?: number
  copies?: number
  applyTimes?: number
  usedTimes?: number
  planUseTime?: string
  planReturnTime?: string
  takeOutPlace?: string
  urgent?: boolean
  status?: number
  useStatus?: number
  remark?: string
  files?: LawSealApplyFileVO[]
}

export const LawSealApi = {
  createSeal: (data: LawSealVO) => request.post({ url: '/law/seal/create', data }),
  updateSeal: (data: LawSealVO) => request.put({ url: '/law/seal/update', data }),
  deleteSeal: (id: number) => request.delete({ url: '/law/seal/delete', params: { id } }),
  getSeal: (id: number) => request.get({ url: '/law/seal/get', params: { id } }),
  getSealPage: (params: any) => request.get({ url: '/law/seal/page', params }),
  getSealSimpleList: () => request.get({ url: '/law/seal/simple-list' }),

  createSealApply: (data: LawSealApplyVO) => request.post({ url: '/law/seal/apply/create', data }),
  updateSealApply: (data: LawSealApplyVO) => request.put({ url: '/law/seal/apply/update', data }),
  deleteSealApply: (id: number) => request.delete({ url: '/law/seal/apply/delete', params: { id } }),
  submitSealApply: (id: number) => request.put({ url: '/law/seal/apply/submit', params: { id } }),
  getSealApply: (id: number) => request.get({ url: '/law/seal/apply/get', params: { id } }),
  getApplyFileList: (applyId: number) =>
    request.get({ url: '/law/seal/apply/file-list', params: { applyId } }),
  getSealApplyPage: (params: any) => request.get({ url: '/law/seal/apply/page', params }),

  /** 执行盖章：现场用印或在线电子盖章 */
  stamp: (data: any) => request.post({ url: '/law/seal/stamp', data }),

  /** 外带印章归还确认 */
  returnSeal: (usageId: number) => request.put({ url: '/law/seal/return', params: { usageId } }),

  getSealUsagePage: (params: any) => request.get({ url: '/law/seal/usage/page', params }),

  getUnreturnedUsageList: () => request.get({ url: '/law/seal/usage/unreturned' }),

  /** 凭防伪校验码核验用印真实性 */
  verifyByCode: (verifyCode: string) => request.get({ url: '/law/seal/verify', params: { verifyCode } })
}
