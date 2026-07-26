import request from '@/config/axios'

/** 人事档案：分所归属与数据范围的唯一来源 */
export interface LawStaffVO {
  id?: number
  userId: number
  officeId: number
  officeName?: string
  staffNo?: string
  name: string
  sex?: number
  birthday?: string
  idNumber?: string
  mobile?: string
  email?: string
  title?: number
  licenseNo?: string
  licenseDate?: string
  practiceYears?: number
  practiceAreas?: string
  education?: string
  school?: string
  entryDate?: string
  regularDate?: string
  resignDate?: string
  staffStatus: number
  /** 数据范围：1-全所 2-本所及下属 3-本分所 4-仅本人 */
  dataScope: number
  commissionRatio?: number
  sourceCommissionRatio?: number
  baseSalary?: number
  yearTarget?: number
  avatar?: string
  introduction?: string
  emergencyContact?: string
  emergencyPhone?: string
  remark?: string
}

export const LawStaffApi = {
  createStaff: (data: LawStaffVO) => request.post({ url: '/law/staff/create', data }),
  updateStaff: (data: LawStaffVO) => request.put({ url: '/law/staff/update', data }),
  deleteStaff: (id: number) => request.delete({ url: '/law/staff/delete', params: { id } }),
  getStaff: (id: number) => request.get({ url: '/law/staff/get', params: { id } }),
  getMyStaff: () => request.get({ url: '/law/staff/get-me' }),
  getStaffPage: (params: any) => request.get({ url: '/law/staff/page', params }),
  getStaffListByOffice: (officeId: number) =>
    request.get({ url: '/law/staff/list-by-office', params: { officeId } }),
  exportStaff: (params: any) => request.download({ url: '/law/staff/export-excel', params })
}
