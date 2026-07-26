<template>
  <Dialog :title="dialogTitle" v-model="dialogVisible" width="720px">
    <el-form
      ref="formRef"
      v-loading="formLoading"
      :model="formData"
      :rules="formRules"
      label-width="120px"
    >
      <el-row :gutter="20">
        <el-col :span="12">
          <el-form-item label="印章名称" prop="name">
            <el-input v-model="formData.name" placeholder="如：上海分所合同专用章" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="印章编码" prop="code">
            <el-input v-model="formData.code" placeholder="如 SH-HT-001" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="印章类型" prop="sealType">
            <el-select v-model="formData.sealType" class="!w-full">
              <el-option
                v-for="dict in getIntDictOptions('law_seal_type')"
                :key="dict.value"
                :label="dict.label"
                :value="dict.value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="保管人" prop="keeperUserId">
            <el-select v-model="formData.keeperUserId" filterable class="!w-full">
              <el-option v-for="u in userList" :key="u.id" :label="u.nickname" :value="u.id" />
            </el-select>
            <div class="text-12px text-gray-400">只有保管人可执行用印操作</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="备用保管人" prop="backupKeeperUserId">
            <el-select v-model="formData.backupKeeperUserId" filterable clearable class="!w-full">
              <el-option v-for="u in userList" :key="u.id" :label="u.nickname" :value="u.id" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="存放位置" prop="storageLocation">
            <el-input v-model="formData.storageLocation" placeholder="如：行政部保险柜" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="刻制备案号" prop="recordNo">
            <el-input v-model="formData.recordNo" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="启用日期" prop="enableDate">
            <el-date-picker
              v-model="formData.enableDate"
              type="date"
              value-format="YYYY-MM-DD"
              class="!w-full"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="电子印章图片" prop="imageUrl">
            <UploadImg v-model="formData.imageUrl" />
            <div class="text-12px text-gray-400">用于在线电子盖章时合成到文件指定位置</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="允许在线盖章" prop="allowOnline">
            <el-switch v-model="formData.allowOnline" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="允许外带" prop="allowTakeOut">
            <el-switch v-model="formData.allowTakeOut" />
            <div class="text-12px text-gray-400">外带属高风险场景，建议配置更高级别审批</div>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="formData.status">
              <el-radio :label="0">启用</el-radio>
              <el-radio :label="1">停用</el-radio>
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
import { LawSealApi } from '@/api/law/seal'
import * as UserApi from '@/api/system/user'

defineOptions({ name: 'LawSealForm' })

const { t } = useI18n()
const message = useMessage()

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formLoading = ref(false)
const formType = ref('')
const userList = ref<any[]>([])

const defaultForm = () => ({
  id: undefined,
  name: undefined,
  code: undefined,
  sealType: undefined,
  imageUrl: undefined,
  keeperUserId: undefined,
  backupKeeperUserId: undefined,
  storageLocation: undefined,
  enableDate: undefined,
  recordNo: undefined,
  allowOnline: false,
  allowTakeOut: false,
  status: 0,
  remark: undefined
})

const formData = ref<any>(defaultForm())
const formRules = reactive({
  name: [{ required: true, message: '印章名称不能为空', trigger: 'blur' }],
  sealType: [{ required: true, message: '印章类型不能为空', trigger: 'change' }],
  keeperUserId: [{ required: true, message: '保管人不能为空', trigger: 'change' }],
  status: [{ required: true, message: '状态不能为空', trigger: 'change' }]
})
const formRef = ref()

const open = async (id?: number) => {
  dialogVisible.value = true
  dialogTitle.value = id ? '修改印章' : '新增印章'
  formType.value = id ? 'update' : 'create'
  formData.value = defaultForm()
  formRef.value?.resetFields()
  userList.value = await UserApi.getSimpleUserList()
  if (id) {
    formLoading.value = true
    try {
      formData.value = await LawSealApi.getSeal(id)
    } finally {
      formLoading.value = false
    }
  }
}
defineExpose({ open })

const emit = defineEmits(['success'])

const submitForm = async () => {
  await formRef.value.validate()
  formLoading.value = true
  try {
    if (formType.value === 'create') {
      await LawSealApi.createSeal(formData.value)
    } else {
      await LawSealApi.updateSeal(formData.value)
    }
    message.success(t('common.updateSuccess'))
    dialogVisible.value = false
    emit('success')
  } finally {
    formLoading.value = false
  }
}
</script>
