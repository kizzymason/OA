import request from '@/config/axios'

export const LawAdminApi = {
  createLeave: (data: any) => request.post({ url: '/law/admin/leave/create', data }),
  updateLeave: (data: any) => request.put({ url: '/law/admin/leave/update', data }),
  deleteLeave: (id: number) => request.delete({ url: '/law/admin/leave/delete', params: { id } }),
  submitLeave: (id: number) => request.put({ url: '/law/admin/leave/submit', params: { id } }),
  getLeave: (id: number) => request.get({ url: '/law/admin/leave/get', params: { id } }),
  getLeavePage: (params: any) => request.get({ url: '/law/admin/leave/page', params }),

  createTravel: (data: any) => request.post({ url: '/law/admin/travel/create', data }),
  updateTravel: (data: any) => request.put({ url: '/law/admin/travel/update', data }),
  deleteTravel: (id: number) => request.delete({ url: '/law/admin/travel/delete', params: { id } }),
  submitTravel: (id: number) => request.put({ url: '/law/admin/travel/submit', params: { id } }),
  getTravel: (id: number) => request.get({ url: '/law/admin/travel/get', params: { id } }),
  getTravelPage: (params: any) => request.get({ url: '/law/admin/travel/page', params }),

  signIn: (params: any) => request.post({ url: '/law/admin/attendance/sign-in', params }),
  signOut: (location?: string) =>
    request.post({ url: '/law/admin/attendance/sign-out', params: { location } }),
  getTodayAttendance: () => request.get({ url: '/law/admin/attendance/today' }),
  getAttendancePage: (params: any) => request.get({ url: '/law/admin/attendance/page', params }),
  getAttendanceList: (params: any) => request.get({ url: '/law/admin/attendance/list', params })
}
