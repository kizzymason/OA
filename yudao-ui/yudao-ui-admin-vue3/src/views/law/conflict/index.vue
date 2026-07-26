<!--
  利益冲突审查

  案件登记的第一道关口。系统跨分所检索全所历史案件当事人，
  按角色交叉判定风险等级；命中禁止级冲突时后端强制拦截，不允许提交审批。
-->
<template>
  <ContentWrap>
    <el-form
      class="-mb-15px"
      :model="queryParams"
      ref="queryFormRef"
      :inline="true"
      label-width="82px"
    >
      <el-form-item label="案件名称" prop="caseName">
        <el-input
          v-model="queryParams.caseName"
          placeholder="请输入案件名称"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="审查单号" prop="checkNo">
        <el-input
          v-model="queryParams.checkNo"
          placeholder="请输入审查单号"
          clearable
          @keyup.enter="handleQuery"
          class="!w-240px"
        />
      </el-form-item>
      <el-form-item label="风险等级" prop="riskLevel">
        <el-select v-model="queryParams.riskLevel" placeholder="全部" clearable class="!w-160px">
          <el-option
            v-for="dict in getIntDictOptions('law_conflict_level')"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="审批状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="全部" clearable class="!w-160px">
          <el-option
            v-for="dict in getIntDictOptions('law_audit_status')"
            :key="dict.value"
            :label="dict.label"
            :value="dict.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button @click="handleQuery"><Icon icon="ep:search" class="mr-5px" /> 搜索</el-button>
        <el-button @click="resetQuery"><Icon icon="ep:refresh" class="mr-5px" /> 重置</el-button>
        <el-button
          type="primary"
          plain
          @click="openForm()"
          v-hasPermi="['law:conflict-check:create']"
        >
          <Icon icon="ep:plus" class="mr-5px" /> 新建利冲审查
        </el-button>
      </el-form-item>
    </el-form>
  </ContentWrap>

  <ContentWrap>
    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column label="审查单号" prop="checkNo" min-width="150" />
      <el-table-column label="案件名称" prop="caseName" min-width="200" show-overflow-tooltip />
      <el-table-column label="拟主办律师" prop="leaderUserName" min-width="110" />
      <el-table-column label="所属分所" prop="officeName" min-width="120" />
      <el-table-column label="风险等级" align="center" width="110">
        <template #default="scope">
          <el-tag :type="riskTagType(scope.row.riskLevel)" effect="dark">
            {{ scope.row.riskLevelName }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="命中条数" prop="hitCount" align="center" width="100">
        <template #default="scope">
          <span :class="scope.row.hitCount > 0 ? 'text-red-500 font-bold' : ''">
            {{ scope.row.hitCount ?? 0 }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="审查结论" align="center" width="130">
        <template #default="scope">
          <dict-tag :type="'law_conflict_result'" :value="scope.row.checkResult" />
        </template>
      </el-table-column>
      <el-table-column label="审批状态" align="center" width="110">
        <template #default="scope">
          <dict-tag :type="'law_audit_status'" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column
        label="申请时间"
        align="center"
        prop="applyTime"
        :formatter="dateFormatter"
        width="180"
      />
      <el-table-column label="操作" align="center" width="260" fixed="right">
        <template #default="scope">
          <el-button link type="primary" @click="openDetail(scope.row.id)">审查报告</el-button>
          <el-button
            link
            type="warning"
            @click="handleRecheck(scope.row.id)"
            v-hasPermi="['law:conflict-check:update']"
          >
            重新检索
          </el-button>
          <el-button
            v-if="scope.row.status === 0"
            link
            type="success"
            @click="handleSubmit(scope.row.id)"
            v-hasPermi="['law:conflict-check:update']"
          >
            提交审批
          </el-button>
          <el-button
            v-if="scope.row.status === 0"
            link
            type="danger"
            @click="handleDelete(scope.row.id)"
            v-hasPermi="['law:conflict-check:delete']"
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

  <!-- 利冲审查报告 -->
  <el-drawer v-model="detailVisible" title="利益冲突审查报告" size="1000px">
    <template v-if="detail">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="审查单号">{{ detail.checkNo }}</el-descriptions-item>
        <el-descriptions-item label="案件名称">{{ detail.caseName }}</el-descriptions-item>
        <el-descriptions-item label="拟主办律师">{{ detail.leaderUserName }}</el-descriptions-item>
        <el-descriptions-item label="所属分所">{{ detail.officeName }}</el-descriptions-item>
        <el-descriptions-item label="法院案号">{{ detail.courtCaseNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">
          {{ formatDate(detail.applyTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="检索范围">
          全所 {{ detail.scanCount ?? 0 }} 条历史当事人（跨全部分所）
        </el-descriptions-item>
        <el-descriptions-item label="检索耗时">{{ detail.checkCost ?? 0 }} ms</el-descriptions-item>
      </el-descriptions>

      <el-alert
        class="mt-16px"
        :type="riskAlertType(detail.riskLevel)"
        :closable="false"
        show-icon
      >
        <template #title>
          <span class="font-bold text-15px">
            审查结论：{{ detail.riskLevelName }} —— 共命中 {{ detail.hitCount ?? 0 }} 条
          </span>
        </template>
        <div class="mt-4px">{{ detail.riskSuggestion }}</div>
      </el-alert>

      <div class="mt-20px mb-8px font-bold">本次案件当事人</div>
      <el-table :data="detail.parties ?? []" border size="small">
        <el-table-column label="角色" align="center" width="170">
          <template #default="scope">
            <dict-tag :type="'law_party_role'" :value="scope.row.partyRole" />
          </template>
        </el-table-column>
        <el-table-column label="名称" prop="name" min-width="180" />
        <el-table-column label="主体类型" align="center" width="120">
          <template #default="scope">
            <dict-tag :type="'law_party_type'" :value="scope.row.partyType" />
          </template>
        </el-table-column>
        <el-table-column label="证件号/信用代码" min-width="180">
          <template #default="scope">
            {{ scope.row.idNumber || scope.row.creditCode || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="诉讼地位" prop="litigationStatus" width="110" />
      </el-table>

      <div class="mt-20px mb-8px font-bold">利益冲突命中明细</div>
      <el-empty v-if="!detail.items?.length" description="未检索到利益冲突" />
      <el-table v-else :data="detail.items" border size="small">
        <el-table-column label="风险" align="center" width="90">
          <template #default="scope">
            <el-tag :type="riskTagType(scope.row.riskLevel)" effect="dark" size="small">
              {{ riskLabel(scope.row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="命中规则" prop="ruleName" min-width="200" show-overflow-tooltip />
        <el-table-column label="匹配度" align="center" width="90">
          <template #default="scope">{{ scope.row.matchScore }}%</template>
        </el-table-column>
        <el-table-column label="冲突说明" prop="description" min-width="320" show-overflow-tooltip />
        <el-table-column label="命中分所" prop="targetOfficeName" width="120" />
        <el-table-column label="复核" align="center" width="150" fixed="right">
          <template #default="scope">
            <el-select
              v-model="scope.row.reviewResult"
              placeholder="待复核"
              size="small"
              @change="(val) => handleReview(scope.row.id, val)"
            >
              <el-option label="确认冲突" :value="1" />
              <el-option label="排除（同名不同人）" :value="2" />
              <el-option label="已豁免" :value="3" />
            </el-select>
          </template>
        </el-table-column>
      </el-table>
    </template>
  </el-drawer>

  <LawConflictForm ref="formRef" @success="getList" />
</template>

<script setup lang="ts">
import { dateFormatter, formatDate } from '@/utils/formatTime'
import { getIntDictOptions } from '@/utils/dict'
import { LawConflictApi } from '@/api/law/conflict'
import LawConflictForm from './LawConflictForm.vue'

defineOptions({ name: 'LawConflictCheck' })

const message = useMessage()
const { t } = useI18n()

const loading = ref(true)
const list = ref<any[]>([])
const total = ref(0)
const queryParams = reactive({
  pageNo: 1,
  pageSize: 10,
  caseName: undefined,
  checkNo: undefined,
  riskLevel: undefined,
  status: undefined
})
const queryFormRef = ref()

const detailVisible = ref(false)
const detail = ref<any>()

/** 风险等级 → 标签类型 */
const riskTagType = (level?: number) => {
  switch (level) {
    case 0:
      return 'success'
    case 1:
      return 'info'
    case 2:
      return 'warning'
    default:
      return 'danger'
  }
}

const riskAlertType = (level?: number) => {
  if (level === 0) return 'success'
  if (level === 1) return 'info'
  if (level === 2) return 'warning'
  return 'error'
}

const riskLabel = (level?: number) =>
  ['无冲突', '低风险', '中风险', '高风险', '禁止级'][level ?? 0] ?? '-'

const getList = async () => {
  loading.value = true
  try {
    const data = await LawConflictApi.getConflictCheckPage(queryParams)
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

const openDetail = async (id: number) => {
  detail.value = await LawConflictApi.getConflictCheck(id)
  detailVisible.value = true
}

const handleRecheck = async (id: number) => {
  await message.confirm('确认重新执行全所利益冲突检索？')
  const riskLevel = await LawConflictApi.recheckConflict(id)
  message.success(`检索完成，最高风险等级：${riskLabel(riskLevel)}`)
  await getList()
}

/** 提交审批。若存在未排除的禁止级冲突，后端会直接拦截并返回提示 */
const handleSubmit = async (id: number) => {
  await message.confirm('确认提交利益冲突审查审批？')
  await LawConflictApi.submitConflictCheck(id)
  message.success('提交成功')
  await getList()
}

const handleReview = async (itemId: number, reviewResult: number) => {
  await LawConflictApi.reviewItem(itemId, reviewResult)
  message.success('复核结果已保存')
}

const handleDelete = async (id: number) => {
  try {
    await message.delConfirm()
    await LawConflictApi.deleteConflictCheck(id)
    message.success(t('common.delSuccess'))
    await getList()
  } catch {}
}

onMounted(() => {
  getList()
})
</script>
