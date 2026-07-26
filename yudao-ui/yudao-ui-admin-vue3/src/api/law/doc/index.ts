import request from '@/config/axios'

export interface LawDocFolderVO {
  id?: number
  parentId: number
  name: string
  path?: string
  bizType?: number
  bizId?: number
  secretLevel?: number
  systemFlag?: boolean
  sort?: number
  remark?: string
}

export interface LawDocFileVO {
  id?: number
  folderId: number
  bizType?: number
  bizId?: number
  name: string
  docType?: number
  suffix?: string
  size?: number
  url: string
  fileHash?: string
  version?: number
  secretLevel?: number
  ownerUserId?: number
  lockUserId?: number
  downloadCount?: number
  viewCount?: number
  tags?: string
  changeLog?: string
  remark?: string
}

export const LawDocApi = {
  createFolder: (data: LawDocFolderVO) => request.post({ url: '/law/doc/folder/create', data }),
  updateFolder: (data: LawDocFolderVO) => request.put({ url: '/law/doc/folder/update', data }),
  deleteFolder: (id: number) => request.delete({ url: '/law/doc/folder/delete', params: { id } }),
  getFolderList: (bizType: number, bizId?: number) =>
    request.get({ url: '/law/doc/folder/list', params: { bizType, bizId } }),
  /** 为案件初始化标准卷宗目录 */
  initCaseFolders: (caseId: number, caseNo: string) =>
    request.post({ url: '/law/doc/folder/init-case', params: { caseId, caseNo } }),

  createFile: (data: LawDocFileVO) => request.post({ url: '/law/doc/file/create', data }),
  /** 更新文档，文件变更时自动生成新版本 */
  updateFile: (data: LawDocFileVO) => request.put({ url: '/law/doc/file/update', data }),
  deleteFile: (id: number) => request.delete({ url: '/law/doc/file/delete', params: { id } }),
  getFile: (id: number) => request.get({ url: '/law/doc/file/get', params: { id } }),
  /** 获得下载地址，后端会校验下载权限并记录留痕 */
  getDownloadUrl: (id: number) => request.get({ url: '/law/doc/file/download-url', params: { id } }),
  getFilePage: (params: any) => request.get({ url: '/law/doc/file/page', params }),
  getFileListByFolder: (folderId: number) =>
    request.get({ url: '/law/doc/file/list-by-folder', params: { folderId } }),
  getVersionList: (fileId: number) => request.get({ url: '/law/doc/file/version-list', params: { fileId } }),
  lockFile: (id: number) => request.put({ url: '/law/doc/file/lock', params: { id } }),
  unlockFile: (id: number) => request.put({ url: '/law/doc/file/unlock', params: { id } }),

  createShare: (data: any) => request.post({ url: '/law/doc/share/create', data }),
  deleteShare: (id: number) => request.delete({ url: '/law/doc/share/delete', params: { id } }),
  getShareList: (targetType: number, targetId: number) =>
    request.get({ url: '/law/doc/share/list', params: { targetType, targetId } }),

  /** 卷宗借阅留痕 */
  getLogPage: (params: any) => request.get({ url: '/law/doc/log/page', params })
}

export const LawKnowledgeApi = {
  createCategory: (data: any) => request.post({ url: '/law/knowledge/category/create', data }),
  updateCategory: (data: any) => request.put({ url: '/law/knowledge/category/update', data }),
  deleteCategory: (id: number) => request.delete({ url: '/law/knowledge/category/delete', params: { id } }),
  getCategoryList: (params?: any) => request.get({ url: '/law/knowledge/category/list', params }),

  createArticle: (data: any) => request.post({ url: '/law/knowledge/article/create', data }),
  updateArticle: (data: any) => request.put({ url: '/law/knowledge/article/update', data }),
  updateArticleStatus: (id: number, status: number) =>
    request.put({ url: '/law/knowledge/article/update-status', params: { id, status } }),
  deleteArticle: (id: number) => request.delete({ url: '/law/knowledge/article/delete', params: { id } }),
  getArticle: (id: number) => request.get({ url: '/law/knowledge/article/get', params: { id } }),
  getArticlePage: (params: any) => request.get({ url: '/law/knowledge/article/page', params })
}
