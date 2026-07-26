<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="720px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="110px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="上级分所" prop="parentId">
            <el-tree-select
              v-model="formData.parentId"
              :data="officeTree"
              :props="{ value: 'id', label: 'name', children: 'children' }"
              check-strictly
              default-expand-all
              placeholder="总所请选择「顶级」"
              class="!w-full"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分所名称" prop="name">
            <el-input v-model="formData.name" placeholder="如：上海分所" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分所编码" prop="code">
            <el-input v-model="formData.code" placeholder="如 SH，用作案件与单据编号前缀" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分所类型" prop="type">
            <el-select v-model="formData.type" class="!w-full">
              <el-option
                v-for="dict in getIntDictOptions('law_office_type')"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分所主任" prop="leaderUserId">
            <el-select v-model="formData.leaderUserId" filterable clearable class="!w-full">
              <el-option v-for="u in userList" :key="u.id" :label="u.nickname" :value="u.id" />
            </el-select>
            <div class="text-12px text-gray-400">审批流程中"分所主任"节点将解析到该用户</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="执业许可证号" prop="licenseNo">
            <el-input v-model="formData.licenseNo" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="信用代码" prop="creditCode">
            <el-input v-model="formData.creditCode" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="所在城市" prop="city">
            <el-input v-model="formData.city" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="formData.phone" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="成立日期" prop="establishDate">
            <el-date-picker
              v-model="formData.establishDate"
              type="date"
              value-format="YYYY-MM-DD"
              class="!w-full"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="通讯地址" prop="address">
            <el-input v-model="formData.address" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="显示顺序" prop="sort">
            <el-input-number v-model="formData.sort" :min="0" class="!w-full" />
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
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="formData.remark" type="textarea" :rows="2" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="submitForm" type="primary" :disabled="formLoading">确 定</el-button>
      <el-button @click="dialogVisible = false">取 消</el-button>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { getIntDictOptions } from '@/utils/dict'
import { handleTree } from '@/utils/tree'
import { LawOfficeApi } from '@/api/law/office'
import * as UserApi from '@/api/system/user'

defineOptions({ name: 'LawOfficeForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const officeTree = ref<any[]>([])
const userList = ref<any[]>([])

const formData = ref<any>({
  id: undefined,
  parentId: 0,
  name: undefined,
  code: undefined,
  type: 2,
  leaderUserId: undefined,
  licenseNo: undefined,
  creditCode: undefined,
  phone: undefined,
  address: undefined,
  city: undefined,
  establishDate: undefined,
  sort: 0,
  status: 0,
  remark: undefined
})

const formRules = reactive({
  parentId: [{ required: true, message: '上级分所不能为空', trigger: 'change' }],
  name: [{ required: true, message: '分所名称不能为空', trigger: 'blur' }],
  code: [{ required: true, message: '分所编码不能为空', trigger: 'blur' }],
  type: [{ required: true, message: '分所类型不能为空', trigger: 'change' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
})
const formRef = ref()

const open = async (id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = id ? '修改分所' : '新增分所'
  formType.value = id ? 'update' : 'create'
  resetForm()
  await buildOfficeTree()
  userList.value = await UserApi.getSimpleUserList()
  if (id) {
    formLoading.value = true
    try {
      formData.value = await LawOfficeApi.getOffice(id)
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

const emit = defineEmits(['success'])

const buildOfficeTree = async () => {
  const data = await LawOfficeApi.getSimpleOfficeList()
  // 追加一个虚拟顶级节点，用于新建总所
  const root = { id: 0, name: '顶级（总所）', parentId: -1, children: [] as any[] }
  root.children = handleTree(data, 'id', 'parentId')
  officeTree.value = [root]
}

const submitForm = async () => {
  await formRef.value.validate()
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await LawOfficeApi.createOffice(formData.value)
    } else {
      await LawOfficeApi.updateOffice(formData.value)
    }
    message.success(t('common.updateSuccess'))
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}

const resetForm = () => {
  formData.value = {
    id: undefined,
    parentId: 0,
    name: undefined,
    code: undefined,
    type: 2,
    leaderUserId: undefined,
    licenseNo: undefined,
    creditCode: undefined,
    phone: undefined,
    address: undefined,
    city: undefined,
    establishDate: undefined,
    sort: 0,
    status: 0,
    remark: undefined
  }
  formRef.value?.resetFields()
}
</script>
