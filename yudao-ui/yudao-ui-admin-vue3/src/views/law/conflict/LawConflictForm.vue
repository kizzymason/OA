<!--
  利益冲突审查单表单

  录入拟承办案件与当事人后提交，后端立即执行跨分所全所检索并返回风险等级。
  当事人录入的完整程度直接决定利冲检索的准确性，因此表单强调：
  优先填写证件号 / 统一社会信用代码（强匹配），其次才依赖名称匹配。
-->
<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="1000px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="110px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="案件名称" prop="caseName">
            <el-input v-model="formData.caseName" placeholder="如：张三诉李四民间借贷纠纷" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="拟主办律师" prop="leaderUserId">
            <el-select v-model="formData.leaderUserId" placeholder="请选择" filterable class="!w-full">
              <el-option
                v-for="user in userList"
                :key="user.id"
                :label="user.nickname"
                :value="user.id"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="案件类型" prop="caseType">
            <el-select v-model="formData.caseType" placeholder="请选择" clearable class="!w-full">
              <el-option
                v-for="dict in getIntDictOptions('law_case_type')"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="案由" prop="cause">
            <el-input v-model="formData.cause" placeholder="如：民间借贷纠纷" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="法院案号" prop="courtCaseNo">
            <el-input
              v-model="formData.courtCaseNo"
              placeholder="已知时请填写，用于判定同案双方代理"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="标的额" prop="targetAmount">
            <el-input-number
              v-model="formData.targetAmount"
              :min="0"
              :precision="2"
              controls-position="right"
              class="!w-full"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="案件简介" prop="description">
            <el-input v-model="formData.description" type="textarea" :rows="2" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-divider content-position="left">
        当事人信息
        <el-tooltip
          content="利冲检索优先使用证件号 / 统一社会信用代码精确匹配，其次使用归一化名称匹配。请尽量填写证件信息以提升准确率。"
          placement="top"
        >
          <Icon icon="ep:question-filled" class="ml-4px" />
        </el-tooltip>
      </el-divider>

      <el-button type="primary" plain size="small" class="mb-10px" @click="addParty">
        <Icon icon="ep:plus" class="mr-5px" /> 新增当事人
      </el-button>

      <el-table :data="formData.parties" border size="small">
        <el-table-column label="角色" width="180">
          <template #default="scope">
            <el-select v-model="scope.row.partyRole" placeholder="请选择" size="small">
              <el-option
                v-for="dict in getIntDictOptions('law_party_role')"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="主体类型" width="130">
          <template #default="scope">
            <el-select v-model="scope.row.partyType" placeholder="请选择" size="small">
              <el-option
                v-for="dict in getIntDictOptions('law_party_type')"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="名称/姓名" min-width="180">
          <template #default="scope">
            <el-input v-model="scope.row.name" size="small" placeholder="必填" />
          </template>
        </el-table-column>
        <el-table-column label="证件号码" min-width="180">
          <template #default="scope">
            <el-input v-model="scope.row.idNumber" size="small" placeholder="自然人身份证号" />
          </template>
        </el-table-column>
        <el-table-column label="统一社会信用代码" min-width="180">
          <template #default="scope">
            <el-input v-model="scope.row.creditCode" size="small" placeholder="企业主体" />
          </template>
        </el-table-column>
        <el-table-column label="诉讼地位" width="130">
          <template #default="scope">
            <el-input v-model="scope.row.litigationStatus" size="small" placeholder="如：原告" />
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="70" fixed="right">
          <template #default="scope">
            <el-button link type="danger" size="small" @click="removeParty(scope.$index)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-form>

    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">
        保存并执行全所利冲检索
      </el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { getIntDictOptions } from '@/utils/dict'
import { LawConflictApi } from '@/api/law/conflict'
import * as UserApi from '@/api/system/user'

defineOptions({ name: 'LawConflictForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const userList = ref<any[]>([])

const formData = ref<any>({
  id: undefined,
  caseName: undefined,
  caseType: undefined,
  cause: undefined,
  courtCaseNo: undefined,
  clientId: undefined,
  leaderUserId: undefined,
  targetAmount: undefined,
  description: undefined,
  parties: []
})

const formRules = reactive({
  caseName: [{ required: true, message: '案件名称不能为空', trigger: 'blur' }],
  leaderUserId: [{ required: true, message: '拟主办律师不能为空', trigger: 'change' }]
})
const formRef = ref()

const addParty = () => {
  formData.value.parties.push({
    // 默认按"我方当事人 + 自然人"填充，覆盖最常见的录入场景
    partyRole: 1,
    partyType: 1,
    name: undefined,
    idNumber: undefined,
    creditCode: undefined,
    litigationStatus: undefined
  })
}

const removeParty = (index: number) => {
  formData.value.parties.splice(index, 1)
}

const open = async (id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = id ? '修改利冲审查单' : '新建利冲审查'
  formType.value = id ? 'update' : 'create'
  resetForm()
  if (id) {
    formLoading.value = true
    try {
      const data = await LawConflictApi.getConflictCheck(id)
      formData.value = { ...data, parties: data.parties ?? [] }
    } finally {
      formLoading.value = false
    }
  } else {
    addParty()
  }
  userList.value = await UserApi.getSimpleUserList()
}
defineExpose({ open })

const emit = defineEmits(['success'])

const submitForm = async () => {
  await formRef.value.validate()
  if (!formData.value.parties?.length) {
    message.warning('请至少录入一位当事人')
    return
  }
  if (formData.value.parties.some((party: any) => !party.name)) {
    message.warning('当事人名称不能为空')
    return
  }
  formLoading.value = true
  try {
    const data = formData.value
    if (formType.value === 'create') {
      await LawConflictApi.createConflictCheck(data)
    } else {
      await LawConflictApi.updateConflictCheck(data)
    }
    message.success(t('common.updateSuccess') + '，请在列表中查看利冲检索结果')
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    id: undefined,
    caseName: undefined,
    caseType: undefined,
    cause: undefined,
    courtCaseNo: undefined,
    clientId: undefined,
    leaderUserId: undefined,
    targetAmount: undefined,
    description: undefined,
    parties: []
  }
  formRef.value?.resetFields()
}
</script>
