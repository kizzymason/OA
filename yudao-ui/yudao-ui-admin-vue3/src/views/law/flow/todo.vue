<!--
  我的待办

  全部业务单据（利冲、立案、报销、用章、请假、出差、付款、开票、结算）
  的审批统一在此处理，用户无需在各业务模块之间来回切换。
-->
<template>
  <ContentWrap>
    <el-form class="-mb-15px" :model="queryParams" :inline="true" label-width="82px">
      <el-form-item label="业务类型" prop="bizType">
        <el-select v-model="queryParams.bizType" placeholder="全部" clearable class="!w-200px">
          <el-option v-for="i in bizTypeList" :key="i.type" :label="i.name" :value="i.type" />
        </el-select>
      </el-form-item>
      <el-form-item label="单据标题" prop="bizTitle">
        <el-input
          v-model="queryParams.bizTitle"
          placeholder="请输入单据标题"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column label="业务类型" prop="bizTypeName" width="130" />
      <el-table-column label="单据标题" prop="bizTitle" min-width="280" show-overflow-tooltip />
      <el-table-column label="金额" align="right" width="130">
        <template #default="scope">
          {{ scope.row.amount != null ? `¥${Number(scope.row.amount).toFixed(2)}` : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="发起人" prop="startUserName" width="110" />
      <el-table-column label="所属分所" prop="officeName" width="130" />
      <el-table-column label="当前节点" prop="nodeName" width="150" />
      <el-table-column
        label="送达时间"
        prop="createTime"
        :formatter="dateFormatter"
        align="center"
        width="180"
      />
      <el-table-column label="超时时间" align="center" width="180">
        <template #default="scope">
          <span v-if="!scope.row.timeoutTime" class="text-gray-400">-</span>
          <span v-else :class="isTimeout(scope.row.timeoutTime) ? 'text-red-500 font-bold' : ''">
            {{ formatDate(scope.row.timeoutTime) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="220" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openApprove(scope.row, true)">同意</el-button>
          <el-button link type="danger" @click="openApprove(scope.row, false)">驳回</el-button>
          <el-button link type="warning" @click="openDetail(scope.row.instanceId)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>
    <Pagination
      :total="total"
      v-model:page="queryParams.pageNo"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />
  </ContentWrap>

  <!-- 审批意见 -->
  <Dialog :title="approveTitle" v-model="approveVisible" width="600px">
    <el-form label-width="80px">
      <el-form-item label="审批意见">
        <el-input v-model="approveForm.opinion" type="textarea" :rows="4" placeholder="请输入审批意见" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button type="primary" @click="submitApprove" :disabled="approveLoading">确 定</el-button>
      <el-button @click="approveVisible = false">取 消</el-button>
    </template>
  </Dialog>

  <!-- 审批轨迹 -->
  <el-drawer v-model="detailVisible" title="审批详情" size="720px">
    <template v-if="instance">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="单据标题">{{ instance.bizTitle }}</el-descriptions-item>
        <el-descriptions-item label="业务类型">{{ instance.bizTypeName }}</el-descriptions-item>
        <el-descriptions-item label="发起人">{{ instance.startUserName }}</el-descriptions-item>
        <el-descriptions-item label="所属分所">{{ instance.officeName }}</el-descriptions-item>
        <el-descriptions-item label="流程">{{ instance.definitionName }}</el-descriptions-item>
        <el-descriptions-item label="当前节点">
          {{ instance.currentNodeName || '已结束' }}
        </el-descriptions-item>
      </el-descriptions>

      <div class="mt-20px mb-8px font-bold">审批轨迹</div>
      <el-timeline>
        <el-timeline-item
          v-for="record in instance.records ?? []"
          :key="record.id"
          :timestamp="formatDate(record.createTime)"
          :type="recordType(record.operateType)"
        >
          <div class="font-bold">
            {{ record.nodeName }} · {{ record.operateName }}
          </div>
          <div class="text-13px text-gray-600">
            {{ record.operateUserName || '系统' }}
            <span v-if="record.opinion"> ：{{ record.opinion }}</span>
          </div>
        </el-timeline-item>
      </el-timeline>
    </template>
  </el-drawer>
</template>

<script setup lang="ts">
import { dateFormatter, formatDate } from '@/utils/formatTime'
import { LawFlowDefinitionApi, LawFlowTaskApi } from '@/api/law/flow'

defineOptions({ name: 'LawFlowTodo' })

const message = useMessage()

const loading = ref(true)
const list = ref<any[]>([])
const total = ref(0)
const bizTypeList = ref<any[]>([])
const queryParams = reactive({ pageNo: 1, pageSize: 10, bizType: undefined, bizTitle: undefined })

const approveVisible = ref(false)
const approveLoading = ref(false)
const approveTitle = ref('')
const approveForm = reactive<{ id?: number; opinion?: string; approve: boolean }>({
  id: undefined,
  opinion: undefined,
  approve: true
})

const detailVisible = ref(false)
const instance = ref<any>()

const isTimeout = (timeoutTime: string) => new Date(timeoutTime).getTime() < Date.now()

const recordType = (operateType: number) => {
  if (operateType === 2 || operateType === 8) return 'success'
  if (operateType === 3) return 'danger'
  if (operateType === 4) return 'info'
  return 'primary'
}

const getList = async () => {
  loading.value = true
  try {
    const data = await LawFlowTaskApi.getTodoPage(queryParams)
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.pageNo = 1
  getList()
}

const openApprove = (row: any, approve: boolean) => {
  approveForm.id = row.id
  approveForm.opinion = approve ? '同意' : undefined
  approveForm.approve = approve
  approveTitle.value = approve ? '审批通过' : '审批驳回'
  approveVisible.value = true
}

const submitApprove = async () => {
  if (!approveForm.approve && !approveForm.opinion) {
    message.warning('驳回时请填写审批意见')
    return
  }
  approveLoading.value = true
  try {
    const data = { id: approveForm.id, opinion: approveForm.opinion }
    if (approveForm.approve) {
      await LawFlowTaskApi.approve(data)
    } else {
      await LawFlowTaskApi.reject(data)
    }
    message.success('审批成功')
    approveVisible.value = false
    await getList()
  } finally {
    approveLoading.value = false
  }
}

const openDetail = async (instanceId: number) => {
  instance.value = await LawFlowTaskApi.getInstance(instanceId)
  detailVisible.value = true
}

onMounted(async () => {
  bizTypeList.value = await LawFlowDefinitionApi.getBizTypeList()
  await getList()
})
</script>
