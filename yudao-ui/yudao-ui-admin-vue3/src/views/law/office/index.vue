<!--
  总分所架构管理

  一个租户 = 一家律师事务所，其下有且仅有一个总所，总所之下挂载各分所。
  分所决定业务数据的归属（office_id），配合人事档案上的数据范围，
  实现"总所看全所、分所看本所"的隔离。
-->
<template>
  <ContentWrap>
    <el-form class="-mb-15px" :model="queryParams" ref="queryFormRef" :inline="true" label-width="68px">
      <el-form-item label="名称" prop="name">
        <el-input
          v-model="queryParams.name"
          placeholder="请输入分所名称"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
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
        <el-button type="primary" plain @click="openForm()" v-hasPermi="['law:office:create']">
          <Icon icon="ep:plus" class="mr-5px" /> 新增分所
        </el-button>
        <el-button type="danger" plain @click="toggleExpandAll">
          <Icon icon="ep:sort" class="mr-5px" /> 展开/折叠
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table
      v-if="refreshTable"
      v-loading="loading"
      :data="list"
      row-key="id"
      :default-expand-all="isExpandAll"
      :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
    >
      <el-table-column label="分所名称" prop="name" min-width="220" />
      <el-table-column label="编码" prop="code" width="100" />
      <el-table-column label="类型" align="center" width="120">
        <template #default="scope">
          <dict-tag :type="'law_office_type'" :value="scope.row.type" />
        </template>
      </el-table-column>
      <el-table-column label="分所主任" prop="leaderUserName" width="120" />
      <el-table-column label="人员数量" prop="staffCount" align="center" width="100" />
      <el-table-column label="所在城市" prop="city" width="110" />
      <el-table-column label="联系电话" prop="phone" width="140" />
      <el-table-column label="执业许可证号" prop="licenseNo" min-width="160" />
      <el-table-column label="排序" prop="sort" align="center" width="80" />
      <el-table-column label="状态" align="center" width="90">
        <template #default="scope">
          <el-tag :type="scope.row.status === 0 ? 'success' : 'info'" size="small">
            {{ scope.row.status === 0 ? '开启' : '关闭' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="160" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openForm(scope.row.id)" v-hasPermi="['law:office:update']">
            修改
          </el-button>
          <el-button
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['law:office:delete']"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </ContentWrap>

  <LawOfficeForm ref="formRef" @success="getList" />
</template>

<script setup lang="ts">
import { handleTree } from '@/utils/tree'
import { LawOfficeApi } from '@/api/law/office'
import LawOfficeForm from './LawOfficeForm.vue'

defineOptions({ name: 'LawOffice' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref<any[]>([])
const queryParams = reactive({ name: undefined, status: undefined })
const queryFormRef = ref()
const isExpandAll = ref(true)
const refreshTable = ref(true)

const getList = async () => {
  loading.value = true
  try {
    const data = await LawOfficeApi.getOfficeList(queryParams)
    // 后端返回扁平列表，前端组装为组织树；总所的 parentId 为 0
    list.value = handleTree(data, 'id', 'parentId')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  getList()
}

const resetQuery = () => {
  queryFormRef.value?.resetFields()
  handleQuery()
}

const toggleExpandAll = async () => {
  refreshTable.value = false
  isExpandAll.value = !isExpandAll.value
  await nextTick()
  refreshTable.value = true
}

const formRef = ref()
const openForm = (id?: number) => {
  formRef.value.open(id)
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await LawOfficeApi.deleteOffice(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

onMounted(() => {
  getList()
})
</script>
