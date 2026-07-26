<!--
  审批流程设计

  "流程审批标准化可自定义"的配置入口：同一业务类型可配置多套流程，
  按【适用分所 + 优先级】匹配；节点支持金额区间与表达式条件，
  实现报销等场景的多级自动分流（如 <5000 部门负责人；5000~20000 增加分所主任）。
-->
<template>
  <ContentWrap>
    <el-form class="-mb-15px" :model="queryParams" ref="queryFormRef" :inline="true" label-width="82px">
      <el-form-item label="流程名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入流程名称"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="业务类型" prop="bizType">
        <el-select v-model="queryParams.bizType" placeholder="全部" clearable class="!w-200px">
          <el-option
            v-for="item in bizTypeList"
            :key="item.type"
            :label="item.name"
            :value="item.type"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-140px">
          <el-option label="开启" :value="0" />
          <el-option label="关闭" :value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          @click="openForm()"
          v-hasPermi="['law:flow-definition:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新建流程
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column label="流程名称" prop="name" min-width="200" />
      <el-table-column label="流程标识" prop="code" min-width="150" />
      <el-table-column label="业务类型" prop="bizTypeName" min-width="130" />
      <el-table-column label="适用分所" min-width="180">
        <template #default="scope">
          <template v-if="scope.row.officeNames?.length">
            <el-tag v-for="name in scope.row.officeNames" :key="name" size="small" class="mr-4px">
              {{ name }}
            </el-tag>
          </template>
          <el-tag v-else type="info" size="small">全所通用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="审批链路" min-width="360">
        <template #default="scope">
          <span v-if="!scope.row.nodes?.length" class="text-gray-400">未配置节点</span>
          <template v-else>
            <template v-for="(node, index) in scope.row.nodes" :key="node.id">
              <el-tag size="small" :type="nodeTagType(node)">
                {{ node.name }}<template v-if="nodeConditionText(node)">（{{ nodeConditionText(node) }}）</template>
              </el-tag>
              <Icon
                v-if="index < scope.row.nodes.length - 1"
                icon="ep:arrow-right"
                class="mx-4px text-gray-400"
              />
            </template>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="优先级" prop="priority" align="center" width="90" />
      <el-table-column label="版本" prop="version" align="center" width="80" />
      <el-table-column label="状态" align="center" width="100">
        <template #default="scope">
          <el-switch
            v-model="scope.row.status"
            :active-value="0"
            :inactive-value="1"
            @change="handleStatusChange(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" fixed="right">
        <template #default="scope">
          <el-button
            link
            type="primary"
            @click="openForm(scope.row.id)"
            v-hasPermi="['law:flow-definition:update']"
          >
            设计
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['law:flow-definition:delete']"
          >
            删除
          </el-button>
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

  <LawFlowDefinitionForm ref="formRef" @success="getList" />
</template>

<script setup lang="ts">
import { LawFlowDefinitionApi } from '@/api/law/flow'
import LawFlowDefinitionForm from './LawFlowDefinitionForm.vue'

defineOptions({ name: 'LawFlowDefinition' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref<any[]>([])
const total = ref(0)
const bizTypeList = ref<any[]>([])
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  name: undefined,
  code: undefined,
  bizType: undefined,
  status: undefined
})
const queryFormRef = ref()

/** 会签/或签用不同颜色区分，抄送节点弱化显示 */
const nodeTagType = (node: any) => {
  if (node.nodeType === 5) return 'info'
  if (node.nodeType === 2) return 'warning'
  if (node.nodeType === 3) return 'success'
  return 'primary'
}

/** 把节点的执行条件翻译成一句人话，让配置一眼可读 */
const nodeConditionText = (node: any) => {
  if (node.conditionType === 1) {
    const min = node.amountMin
    const max = node.amountMax
    if (min != null && max != null) return `${min} ≤ 金额 < ${max}`
    if (min != null) return `金额 ≥ ${min}`
    if (max != null) return `金额 < ${max}`
    return ''
  }
  if (node.conditionType === 2 && node.conditionExpression) {
    return node.conditionExpression
  }
  return ''
}

const getList = async () => {
  loading.value = true
  try {
    const data = await LawFlowDefinitionApi.getDefinitionPage(queryParams)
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

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const formRef = ref()
const openForm = (id?: number) => {
  formRef.value.open(id)
}

const handleStatusChange = async (row: any) => {
  try {
    await LawFlowDefinitionApi.updateStatus(row.id, row.status)
    message.success('操作成功')
  } catch {
    // 失败时回滚开关状态，避免界面与后端不一致
    row.status = row.status === 0 ? 1 : 0
  }
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await LawFlowDefinitionApi.deleteDefinition(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

onMounted(async () => {
  bizTypeList.value = await LawFlowDefinitionApi.getBizTypeList()
  await getList()
})
</script>
