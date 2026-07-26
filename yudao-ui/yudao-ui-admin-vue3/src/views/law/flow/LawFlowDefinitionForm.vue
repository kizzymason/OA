<!--
  审批流程设计表单

  节点是流程可自定义的核心：每个节点独立配置审批人来源、多人审批规则与执行条件。
  条件不满足的节点会在运行时被跳过，这正是"多级审批自动分流"的实现方式。
-->
<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1100px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="110px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="流程名称" prop="name">
            <el-input v-model="formData.name" placeholder="如：费用报销审批流程（标准）" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="流程标识" prop="code">
            <el-input v-model="formData.code" placeholder="租户内唯一，如 expense_normal" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="业务类型" prop="bizType">
            <el-select v-model="formData.bizType" placeholder="请选择" class="!w-full">
              <el-option
                v-for="item in bizTypeList"
                :key="item.type"
                :label="item.name"
                :value="item.type"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="适用分所" prop="officeIds">
            <el-select
              v-model="formData.officeIds"
              multiple
              clearable
              placeholder="留空表示全所通用"
              class="!w-full"
            >
              <el-option
                v-for="office in officeList"
                :key="office.id"
                :label="office.name"
                :value="office.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="匹配优先级" prop="priority">
            <el-input-number v-model="formData.priority" :min="1" class="!w-full" />
            <div class="text-12px text-gray-400">数值越小越优先，分所专属流程建议小于全所通用流程</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="驳回处理" prop="rejectHandleType">
            <el-select v-model="formData.rejectHandleType" class="!w-full">
              <el-option label="回到发起人（流程结束）" :value="1" />
              <el-option label="回退到上一节点" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :label="0">开启</el-radio>
              <el-radio :label="1">关闭</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="允许操作">
            <el-checkbox v-model="formData.allowWithdraw">撤回</el-checkbox>
            <el-checkbox v-model="formData.allowAddSign">加签</el-checkbox>
            <el-checkbox v-model="formData.allowTransfer">转办</el-checkbox>
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">审批节点</el-divider>
      <el-button type="primary" plain size="small" class="mb-10px" @click="addNode">
        <Icon icon="ep:plus" class="mr-5px" /> 新增节点
      </el-button>

      <el-table :data="formData.nodes" border size="small">
        <el-table-column label="顺序" width="80">
          <template #default="scope">
            <el-input-number v-model="scope.row.sort" :min="1" size="small" controls-position="right" />
          </template>
        </el-table-column>
        <el-table-column label="节点名称" min-width="150">
          <template #default="scope">
            <el-input v-model="scope.row.name" size="small" placeholder="如：分所主任审批" />
          </template>
        </el-table-column>
        <el-table-column label="审批规则" width="130">
          <template #default="scope">
            <el-select v-model="scope.row.nodeType" size="small">
              <el-option label="单人审批" :value="1" />
              <el-option label="会签" :value="2" />
              <el-option label="或签" :value="3" />
              <el-option label="依次审批" :value="4" />
              <el-option label="抄送" :value="5" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="审批人来源" width="170">
          <template #default="scope">
            <el-select v-model="scope.row.approverType" size="small">
              <el-option label="指定用户" :value="1" />
              <el-option label="指定角色" :value="2" />
              <el-option label="指定岗位" :value="3" />
              <el-option label="发起人部门负责人" :value="4" />
              <el-option label="发起人所属分所主任" :value="5" />
              <el-option label="总所主任" :value="6" />
              <el-option label="发起人自选" :value="7" />
              <el-option label="发起人本人" :value="8" />
              <el-option label="案件主办律师" :value="9" />
              <el-option label="印章保管人" :value="10" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="审批人" min-width="180">
          <template #default="scope">
            <el-select
              v-if="scope.row.approverType === 1"
              v-model="scope.row.approverIds"
              multiple
              filterable
              size="small"
              placeholder="选择用户"
              class="!w-full"
            >
              <el-option v-for="u in userList" :key="u.id" :label="u.nickname" :value="u.id" />
            </el-select>
            <el-select
              v-else-if="scope.row.approverType === 2"
              v-model="scope.row.approverIds"
              multiple
              size="small"
              placeholder="选择角色"
              class="!w-full"
            >
              <el-option v-for="r in roleList" :key="r.id" :label="r.name" :value="r.id" />
            </el-select>
            <span v-else class="text-gray-400 text-12px">运行时自动解析</span>
          </template>
        </el-table-column>
        <el-table-column label="执行条件" width="120">
          <template #default="scope">
            <el-select v-model="scope.row.conditionType" size="small">
              <el-option label="始终执行" :value="0" />
              <el-option label="金额区间" :value="1" />
              <el-option label="表达式" :value="2" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="条件配置" min-width="230">
          <template #default="scope">
            <div v-if="scope.row.conditionType === 1" class="flex items-center">
              <el-input-number
                v-model="scope.row.amountMin"
                size="small"
                :min="0"
                placeholder="下限"
                controls-position="right"
                class="!w-100px"
              />
              <span class="mx-4px">~</span>
              <el-input-number
                v-model="scope.row.amountMax"
                size="small"
                :min="0"
                placeholder="上限"
                controls-position="right"
                class="!w-100px"
              />
            </div>
            <el-input
              v-else-if="scope.row.conditionType === 2"
              v-model="scope.row.conditionExpression"
              size="small"
              placeholder="#amount > 10000 and #urgent == true"
            />
            <span v-else class="text-gray-400 text-12px">—</span>
          </template>
        </el-table-column>
        <el-table-column label="超时(小时)" width="110">
          <template #default="scope">
            <el-input-number
              v-model="scope.row.timeoutHours"
              size="small"
              :min="1"
              controls-position="right"
              class="!w-full"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="70" fixed="right">
          <template #default="scope">
            <el-button link type="danger" size="small" @click="removeNode(scope.$index)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="text-12px text-gray-400 mt-8px">
        提示：金额区间为左闭右开 [下限, 上限)。例如报销流程可配置
        「部门负责人：0~5000」「分所主任：5000~20000」「总所主任：20000 以上」，
        提交时按金额自动分流，无需人工选择审批人。
      </div>
    </el-form>

    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { LawFlowDefinitionApi } from '@/api/law/flow'
import { LawOfficeApi } from '@/api/law/office'
import * as UserApi from '@/api/system/user'
import * as RoleApi from '@/api/system/role'

defineOptions({ name: 'LawFlowDefinitionForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')

const bizTypeList = ref<any[]>([])
const officeList = ref<any[]>([])
const userList = ref<any[]>([])
const roleList = ref<any[]>([])

const defaultForm = () => ({
  id: undefined,
  code: undefined,
  name: undefined,
  bizType: undefined,
  officeIds: [],
  priority: 100,
  description: undefined,
  allowWithdraw: true,
  allowAddSign: true,
  allowTransfer: true,
  rejectHandleType: 1,
  status: 0,
  nodes: [] as any[]
})

const formData = ref<any>(defaultForm())
const formRules = reactive({
  name: [{ required: true, message: '流程名称不能为空', trigger: 'blur' }],
  code: [{ required: true, message: '流程标识不能为空', trigger: 'blur' }],
  bizType: [{ required: true, message: '业务类型不能为空', trigger: 'change' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
})
const formRef = ref()

const addNode = () => {
  formData.value.nodes.push({
    name: undefined,
    sort: formData.value.nodes.length + 1,
    nodeType: 1,
    approverType: 5,
    approverIds: [],
    conditionType: 0,
    emptyHandleType: 1,
    allowReject: true
  })
}

const removeNode = (index: number) => {
  formData.value.nodes.splice(index, 1)
}

const open = async (id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = id ? '流程设计' : '新建审批流程'
  formType.value = id ? 'update' : 'create'
  formData.value = defaultForm()
  formRef.value?.resetFields()

  const [bizTypes, offices, users, roles] = await Promise.all([
    LawFlowDefinitionApi.getBizTypeList(),
    LawOfficeApi.getSimpleOfficeList(),
    UserApi.getSimpleUserList(),
    RoleApi.getSimpleRoleList()
  ])
  bizTypeList.value = bizTypes
  officeList.value = offices
  userList.value = users
  roleList.value = roles

  if (id) {
    formLoading.value = true
    try {
      const data = await LawFlowDefinitionApi.getDefinition(id)
      formData.value = { ...data, officeIds: data.officeIds ?? [], nodes: data.nodes ?? [] }
    } finally {
      formLoading.value = false
    }
  } else {
    addNode()
  }
}
defineExpose({ open })

const emit = defineEmits(['success'])

const submitForm = async () => {
  await formRef.value.validate()
  if (!formData.value.nodes?.length) {
    message.warning('请至少配置一个审批节点')
    return
  }
  if (formData.value.nodes.some((node: any) => !node.name)) {
    message.warning('节点名称不能为空')
    return
  }
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await LawFlowDefinitionApi.createDefinition(formData.value)
    } else {
      await LawFlowDefinitionApi.updateDefinition(formData.value)
    }
    message.success(t('common.updateSuccess'))
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}
</script>
