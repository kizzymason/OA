import request from '@/config/axios'

export interface LawClientVO {
  id?: number
  clientNo?: string
  name: string
  clientType: number
  level?: number
  source?: number
  referrer?: string
  industry?: string
  idType?: number
  idNumber?: string
  creditCode?: string
  legalPerson?: string
  phone?: string
  email?: string
  address?: string
  ownerUserId?: number
  ownerUserName?: string
  officeId?: number
  officeName?: string
  caseCount?: number
  totalContractAmount?: number
  totalReceivedAmount?: number
  blacklist?: boolean
  blacklistReason?: string
  creditLevel?: number
  status?: number
  remark?: string
}

export const LawClientApi = {
  createClient: (data: LawClientVO) => request.post({ url: '/law/client/create', data }),
  updateClient: (data: LawClientVO) => request.put({ url: '/law/client/update', data }),
  deleteClient: (id: number) => request.delete({ url: '/law/client/delete', params: { id } }),
  getClient: (id: number) => request.get({ url: '/law/client/get', params: { id } }),
  getClientPage: (params: any) => request.get({ url: '/law/client/page', params }),
  exportClient: (params: any) => request.download({ url: '/law/client/export-excel', params }),

  /** 加入/移出黑名单，黑名单客户会在利冲审查中命中 */
  updateBlacklist: (id: number, blacklist: boolean, reason?: string) =>
    request.put({ url: '/law/client/blacklist', params: { id, blacklist, reason } }),

  transferClient: (id: number, ownerUserId: number) =>
    request.put({ url: '/law/client/transfer', params: { id, ownerUserId } }),

  createContact: (data: any) => request.post({ url: '/law/client/contact/create', data }),
  updateContact: (data: any) => request.put({ url: '/law/client/contact/update', data }),
  deleteContact: (id: number) => request.delete({ url: '/law/client/contact/delete', params: { id } }),
  getContactList: (clientId: number) => request.get({ url: '/law/client/contact/list', params: { clientId } }),

  createFollow: (data: any) => request.post({ url: '/law/client/follow/create', data }),
  deleteFollow: (id: number) => request.delete({ url: '/law/client/follow/delete', params: { id } }),
  getFollowPage: (params: any) => request.get({ url: '/law/client/follow/page', params })
}
