import request from '@/config/axios'

/** 律所分所（总分所组织架构） */
export interface LawOfficeVO {
  id?: number
  parentId: number
  name: string
  code: string
  /** 分所类型：1-总所 2-分所 3-办公室/团队 */
  type: number
  leaderUserId?: number
  leaderUserName?: string
  licenseNo?: string
  creditCode?: string
  phone?: string
  address?: string
  city?: string
  establishDate?: string
  staffCount?: number
  sort?: number
  status: number
  remark?: string
  createTime?: string
}

export const LawOfficeApi = {
  createOffice: (data: LawOfficeVO) => request.post({ url: '/law/office/create', data }),

  updateOffice: (data: LawOfficeVO) => request.put({ url: '/law/office/update', data }),

  deleteOffice: (id: number) => request.delete({ url: '/law/office/delete', params: { id } }),

  getOffice: (id: number) => request.get({ url: '/law/office/get', params: { id } }),

  /** 获得分所列表，前端可用 handleTree 转为组织树 */
  getOfficeList: (params?: any) => request.get({ url: '/law/office/list', params }),

  getSimpleOfficeList: () => request.get({ url: '/law/office/simple-list' }),

  /** 获得指定分所及其所有下级分所编号 */
  getChildOfficeIds: (id: number) => request.get({ url: '/law/office/child-ids', params: { id } })
}
