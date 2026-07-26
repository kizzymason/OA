<!--
  印章台账

  印章是律所最高风险的实物资产之一：谁保管、能否外带、能否在线电子盖章，
  都在此登记，并作为用章审批流程的解析依据。
-->
<template>
  <ContentWrap>
    <el-form class="-mb-15px" :model="queryParams" ref="queryFormRef" :inline="true" label-width="68px">
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入印章名称"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="类型" prop="sealType">
        <el-select v-model="queryParams.sealType" placeholder="全部" clearable class="!w-160px">
          <el-option
            v-for="dict in getIntDictOptions('law_seal_type')"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button type="primary" plain @click="openForm()" v-hasPermi="['law:seal:create']">
          <Icon icon="ep:plus" class="mr-5px" /> 新增印章
        </el-button>
        <el-button type="warning" plain @click="verifyVisible = true">
          <Icon icon="ep:search" class="mr-5px" /> 用印防伪核验
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column label="印章名称" prop="name" min-width="180" />
      <el-table-column label="编码" prop="code" width="120" />
      <el-table-column label="类型" align="center" width="130">
        <template #default="scope">
          <dict-tag :type="'law_seal_type'" :value="scope.row.sealType" />
        </template>
      </el-table-column>
      <el-table-column label="电子印章" align="center" width="100">
        <template #default="scope">
          <el-image
            v-if="scope.row.imageUrl"
            :src="scope.row.imageUrl"
            :preview-src-list="[scope.row.imageUrl]"
            preview-teleported
            class="h-40px w-40px"
          />
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="存放位置" prop="storageLocation" min-width="150" />
      <el-table-column label="在线盖章" align="center" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.allowOnline ? 'success' : 'info'" size="small">
            {{ scope.row.allowOnline ? '允许' : '禁止' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="允许外带" align="center" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.allowTakeOut ? 'warning' : 'info'" size="small">
            {{ scope.row.allowTakeOut ? '允许' : '禁止' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="累计用印" prop="useCount" align="center" width="100" />
      <el-table-column label="状态" align="center" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'" size="small">
            {{ scope.row.status === 0 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="150" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openForm(scope.row.id)" v-hasPermi="['law:seal:update']">
            修改
          </el-button>
          <el-button link type="danger" @click="handleDelete(scope.row.id)" v-hasPermi="['law:seal:delete']">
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

  <!-- 防伪核验：任何人可凭盖章文件上的校验码核对用印真实性 -->
  <Dialog title="用印防伪核验" v-model="verifyVisible" width="640px">
    <el-form :inline="true">
      <el-form-item label="防伪校验码">
        <el-input v-model="verifyCode" placeholder="请输入盖章文件上的校验码" class="!w-320px" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleVerify">核 验</el-button>
      </el-form-item>
    </el-form>
    <el-descriptions v-if="verifyResult" :column="1" border>
      <el-descriptions-item label="印章名称">{{ verifyResult.sealName }}</el-descriptions-item>
      <el-descriptions-item label="用章文件">{{ verifyResult.fileName }}</el-descriptions-item>
      <el-descriptions-item label="用印时间">{{ formatDate(verifyResult.useTime) }}</el-descriptions-item>
      <el-descriptions-item label="用章份数">{{ verifyResult.copies }}</el-descriptions-item>
    </el-descriptions>
  </Dialog>

  <LawSealForm ref="formRef" @success="getList" />
</template>

<script setup lang="ts">
import { formatDate } from '@/utils/formatTime'
import { getIntDictOptions } from '@/utils/dict'
import { LawSealApi } from '@/api/law/seal'
import LawSealForm from './LawSealForm.vue'

defineOptions({ name: 'LawSeal' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref<any[]>([])
const total = ref(0)
const queryParams = reactive({ pageNo: 1, pageSize: 10, name: undefined, sealType: undefined })
const queryFormRef = ref()

const verifyVisible = ref(false)
const verifyCode = ref('')
const verifyResult = ref<any>()

const getList = async () => {
  loading.value = true
  try {
    const data = await LawSealApi.getSealPage(queryParams)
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

const handleVerify = async () => {
  if (!verifyCode.value) {
    message.warning('请输入防伪校验码')
    return
  }
  verifyResult.value = await LawSealApi.verifyByCode(verifyCode.value)
  message.success('核验通过，该用印记录真实有效')
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await LawSealApi.deleteSeal(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

onMounted(() => {
  getList()
})
</script>
