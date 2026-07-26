import request from '@/config/axios'

export const LawNoticeApi = {
  createNotice: (data: any) => request.post({ url: '/law/notice/create', data }),
  updateNotice: (data: any) => request.put({ url: '/law/notice/update', data }),
  deleteNotice: (id: number) => request.delete({ url: '/law/notice/delete', params: { id } }),
  /** 发布通知，后端按发布范围展开应读人员并生成已读回执 */
  publishNotice: (id: number) => request.put({ url: '/law/notice/publish', params: { id } }),
  revokeNotice: (id: number) => request.put({ url: '/law/notice/revoke', params: { id } }),
  getNotice: (id: number) => request.get({ url: '/law/notice/get', params: { id } }),
  getNoticePage: (params: any) => request.get({ url: '/law/notice/page', params }),
  getMyNoticePage: (params: any) => request.get({ url: '/law/notice/my-page', params }),
  readNotice: (noticeId: number, receiptContent?: string) =>
    request.put({ url: '/law/notice/read', params: { noticeId, receiptContent } }),
  getUnreadCount: () => request.get({ url: '/law/notice/unread-count' }),
  getNoticeReadList: (noticeId: number) =>
    request.get({ url: '/law/notice/read-list', params: { noticeId } }),

  createMeeting: (data: { meeting: any; attendeeUserIds?: number[] }) =>
    request.post({ url: '/law/notice/meeting/create', data }),
  updateMeeting: (data: { meeting: any; attendeeUserIds?: number[] }) =>
    request.put({ url: '/law/notice/meeting/update', data }),
  deleteMeeting: (id: number) => request.delete({ url: '/law/notice/meeting/delete', params: { id } }),
  publishMeeting: (id: number) => request.put({ url: '/law/notice/meeting/publish', params: { id } }),
  updateMeetingStatus: (id: number, status: number) =>
    request.put({ url: '/law/notice/meeting/update-status', params: { id, status } }),
  /** 律师会议签到 */
  signMeeting: (meetingId: number, signType = 1, location?: string) =>
    request.post({ url: '/law/notice/meeting/sign', params: { meetingId, signType, location } }),
  leaveMeeting: (meetingId: number, reason?: string) =>
    request.post({ url: '/law/notice/meeting/leave', params: { meetingId, reason } }),
  publishMinutes: (id: number, minutes: string, attachments?: string) =>
    request.put({ url: '/law/notice/meeting/minutes', params: { id, minutes, attachments } }),
  getMeeting: (id: number) => request.get({ url: '/law/notice/meeting/get', params: { id } }),
  getAttendeeList: (meetingId: number) =>
    request.get({ url: '/law/notice/meeting/attendee-list', params: { meetingId } }),
  getMeetingPage: (params: any) => request.get({ url: '/law/notice/meeting/page', params })
}
