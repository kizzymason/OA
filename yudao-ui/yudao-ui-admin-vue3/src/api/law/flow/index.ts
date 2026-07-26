import request from '@/config/axios'

/** 审批流程节点 */
export interface LawFlowNodeVO {
  id?: number
  definitionId?: number
  name: string
  sort: number
  /** 节点类型：1-单人 2-会签 3-或签 4-依次 5-抄送 */
  nodeType: number
  /** 审批人类型：1-用户 2-角色 3-岗位 4-部门主管 5-分所主任 6-总所主任 7-发起人自选 8-发起人 9-案件主办 10-印章保管人 */
  approverType: number
  approverIds?: number[]
  /** 条件类型：0-始终 1-金额区间 2-表达式 */
  conditionType?: number
  amountMin?: number
  amountMax?: number
  conditionExpression?: string
  emptyHandleType?: number
  timeoutHours?: number
  timeoutHandleType?: number
  allowReject?: boolean
  remark?: string
}

/** 审批流程定义 */
export interface LawFlowDefinitionVO {
  id?: number
  code: string
  name: string
  bizType: number
  bizTypeName?: string
  /** 适用分所，为空表示全所通用；分所可拥有独立审批链路 */
  officeIds?: number[]
  officeNames?: string[]
  priority?: number
  description?: string
  allowWithdraw?: boolean
  allowAddSign?: boolean
  allowTransfer?: boolean
  rejectHandleType?: number
  status: number
  version?: number
  nodes: LawFlowNodeVO[]
}

/** 审批任务 */
export interface LawFlowTaskVO {
  id: number
  instanceId: number
  nodeId: number
  nodeName: string
  nodeSort: number
  assigneeUserId: number
  assigneeUserName?: string
  result: number
  opinion?: string
  attachments?: string
  signatureUrl?: string
  createTime?: string
  endTime?: string
  timeoutTime?: string
  bizType?: number
  bizTypeName?: string
  bizId?: number
  bizTitle?: string
  amount?: number
  startUserId?: number
  startUserName?: string
  startTime?: string
  officeName?: string
}

export const LawFlowDefinitionApi = {
  createDefinition: (data: LawFlowDefinitionVO) =>
    request.post({ url: '/law/flow-definition/create', data }),

  updateDefinition: (data: LawFlowDefinitionVO) =>
    request.put({ url: '/law/flow-definition/update', data }),

  updateStatus: (id: number, status: number) =>
    request.put({ url: '/law/flow-definition/update-status', params: { id, status } }),

  deleteDefinition: (id: number) =>
    request.delete({ url: '/law/flow-definition/delete', params: { id } }),

  getDefinition: (id: number) => request.get({ url: '/law/flow-definition/get', params: { id } }),

  getDefinitionPage: (params: any) => request.get({ url: '/law/flow-definition/page', params }),

  /** 获得可配置的审批业务类型 */
  getBizTypeList: () => request.get({ url: '/law/flow-definition/biz-type-list' })
}

export const LawFlowTaskApi = {
  getTodoPage: (params: any) => request.get({ url: '/law/flow-task/todo-page', params }),

  getDonePage: (params: any) => request.get({ url: '/law/flow-task/done-page', params }),

  getTodoCount: () => request.get({ url: '/law/flow-task/todo-count' }),

  getMyInstancePage: (params: any) => request.get({ url: '/law/flow-task/my-instance-page', params }),

  getInstancePage: (params: any) => request.get({ url: '/law/flow-task/instance-page', params }),

  /** 获得审批详情，含审批轨迹与流转记录 */
  getInstance: (id: number) => request.get({ url: '/law/flow-task/instance-get', params: { id } }),

  getInstanceByBiz: (bizType: number, bizId: number) =>
    request.get({ url: '/law/flow-task/instance-get-by-biz', params: { bizType, bizId } }),

  approve: (data: any) => request.put({ url: '/law/flow-task/approve', data }),

  reject: (data: any) => request.put({ url: '/law/flow-task/reject', data }),

  transfer: (data: any) => request.put({ url: '/law/flow-task/transfer', data }),

  addSign: (data: any) => request.put({ url: '/law/flow-task/add-sign', data }),

  withdraw: (instanceId: number, reason?: string) =>
    request.put({ url: '/law/flow-task/withdraw', params: { instanceId, reason } })
}
