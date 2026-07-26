<!--
  律所管理驾驶舱

  主任 / 管委会一屏掌握全所经营。分所负责人访问同一页面时，
  后端数据权限自动把口径收敛为本分所，无需另做一套报表。
-->
<template>
  <div v-loading="loading">
    <!-- 分所筛选：仅拥有全所数据范围的用户才有多个选项 -->
    <ContentWrap>
      <el-form :inline="true">
        <el-form-item label="统计范围">
          <el-select
            v-model="queryOfficeId"
            placeholder="全所（按我的数据范围）"
            clearable
            class="!w-240px"
            @change="getDashboard"
          >
            <el-option
              v-for="office in officeList"
              :key="office.id"
              :label="office.name"
              :value="office.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button @click="getDashboard">
            <Icon icon="ep:refresh" class="mr-5px" /> 刷新
          </el-button>
        </el-form-item>
      </el-form>
    </ContentWrap>

    <!-- 风险预警：主任最需要一眼看到的异常 -->
    <ContentWrap v-if="dashboard?.riskAlert">
      <el-alert type="warning" :closable="false" class="mb-10px">
        <template #title>
          <span class="font-bold">风险预警</span>
        </template>
      </el-alert>
      <el-row :gutter="16">
        <el-col v-for="alert in riskAlertItems" :key="alert.label" :span="4">
          <el-card shadow="never" class="text-center" :body-style="{ padding: '14px' }">
            <div class="text-24px font-bold" :class="alert.value > 0 ? 'text-red-500' : 'text-gray-400'">
              {{ alert.value ?? 0 }}
            </div>
            <div class="text-13px text-gray-600 mt-4px">{{ alert.label }}</div>
          </el-card>
        </el-col>
      </el-row>
    </ContentWrap>

    <!-- 核心指标 -->
    <ContentWrap v-if="dashboard?.summary">
      <el-row :gutter="16">
        <el-col v-for="item in summaryItems" :key="item.label" :span="6" class="mb-16px">
          <el-card shadow="hover" :body-style="{ padding: '18px' }">
            <div class="flex items-center justify-between">
              <div>
                <div class="text-13px text-gray-500">{{ item.label }}</div>
                <div class="text-26px font-bold mt-6px">{{ item.value }}</div>
              </div>
              <Icon :icon="item.icon" :size="36" :color="item.color" />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </ContentWrap>

    <!-- 趋势与分布 -->
    <el-row :gutter="16">
      <el-col :span="16">
        <ContentWrap title="收结案趋势（近 12 个月）">
          <Echart :options="caseTrendOptions" :height="300" />
        </ContentWrap>
      </el-col>
      <el-col :span="8">
        <ContentWrap title="案件状态分布">
          <Echart :options="caseStatusOptions" :height="300" />
        </ContentWrap>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="16">
        <ContentWrap title="财务收支趋势（近 12 个月）">
          <Echart :options="financeTrendOptions" :height="300" />
        </ContentWrap>
      </el-col>
      <el-col :span="8">
        <ContentWrap title="利益冲突审查拦截统计">
          <Echart :options="conflictOptions" :height="300" />
        </ContentWrap>
      </el-col>
    </el-row>

    <!-- 分所经营对比 -->
    <ContentWrap title="分所经营对比">
      <el-table :data="dashboard?.officeCompare ?? []" stripe>
        <el-table-column label="分所" prop="officeName" min-width="140" />
        <el-table-column label="案件数" prop="caseCount" align="center" width="100" />
        <el-table-column label="在办案件" prop="runningCount" align="center" width="100" />
        <el-table-column label="律师人数" prop="lawyerCount" align="center" width="100" />
        <el-table-column label="合同金额" align="right" width="140">
          <template #default="scope">{{ fmtAmount(scope.row.contractAmount) }}</template>
        </el-table-column>
        <el-table-column label="已收金额" align="right" width="140">
          <template #default="scope">{{ fmtAmount(scope.row.receivedAmount) }}</template>
        </el-table-column>
        <el-table-column label="人均创收" align="right" width="140">
          <template #default="scope">
            <span class="font-bold">{{ fmtAmount(scope.row.perCapitaAmount) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </ContentWrap>

    <!-- 律师业绩排行 -->
    <ContentWrap title="律师业绩排行 TOP10">
      <el-table :data="dashboard?.lawyerRank ?? []" stripe>
        <el-table-column label="排名" type="index" align="center" width="70" />
        <el-table-column label="律师" prop="userName" min-width="110" />
        <el-table-column label="所属分所" prop="officeName" min-width="120" />
        <el-table-column label="主办案件" prop="caseCount" align="center" width="100" />
        <el-table-column label="在办案件" prop="runningCount" align="center" width="100" />
        <el-table-column label="已收金额" align="right" width="140">
          <template #default="scope">{{ fmtAmount(scope.row.receivedAmount) }}</template>
        </el-table-column>
        <el-table-column label="年度目标" align="right" width="140">
          <template #default="scope">{{ fmtAmount(scope.row.yearTarget) }}</template>
        </el-table-column>
        <el-table-column label="目标完成率" align="center" min-width="180">
          <template #default="scope">
            <el-progress
              v-if="scope.row.targetRate != null"
              :percentage="Math.min(100, Number(scope.row.targetRate))"
              :status="Number(scope.row.targetRate) >= 100 ? 'success' : undefined"
            />
            <span v-else class="text-gray-400">未设定目标</span>
          </template>
        </el-table-column>
      </el-table>
    </ContentWrap>
  </div>
</template>

<script setup lang="ts">
import { LawDashboardApi } from '@/api/law/dashboard'
import { LawOfficeApi } from '@/api/law/office'

defineOptions({ name: 'LawDashboard' })

const loading = ref(false)
const dashboard = ref<any>()
const officeList = ref<any[]>([])
const queryOfficeId = ref<number>()

/** 核心指标卡片 */
const summaryItems = computed(() => {
  const s = dashboard.value?.summary
  if (!s) return []
  return [
    { label: '案件总数', value: s.caseTotal ?? 0, icon: 'ep:folder-opened', color: '#409EFF' },
    { label: '在办案件', value: s.caseRunning ?? 0, icon: 'ep:opportunity', color: '#E6A23C' },
    { label: '本年新增', value: s.caseYearNew ?? 0, icon: 'ep:top-right', color: '#67C23A' },
    { label: '本年结案', value: s.caseYearClosed ?? 0, icon: 'ep:select', color: '#909399' },
    { label: '客户总数', value: s.clientTotal ?? 0, icon: 'ep:user', color: '#409EFF' },
    { label: '执业人员', value: s.lawyerTotal ?? 0, icon: 'ep:avatar', color: '#67C23A' },
    { label: '本年已收', value: fmtAmount(s.receivedAmount), icon: 'ep:money', color: '#67C23A' },
    { label: '本年结余', value: fmtAmount(s.profitAmount), icon: 'ep:wallet', color: '#E6A23C' }
  ]
})

/** 风险预警卡片 */
const riskAlertItems = computed(() => {
  const r = dashboard.value?.riskAlert
  if (!r) return []
  return [
    { label: '7日内到期期限', value: r.deadlineCount },
    { label: '已超期未办', value: r.overdueCount },
    { label: '90天未更新案件', value: r.staleCaseCount },
    { label: '禁止级利冲拦截', value: r.conflictBlockedCount },
    { label: '外带印章未归还', value: r.sealUnreturnedCount },
    { label: '超时未审批', value: r.flowTimeoutCount }
  ]
})

/** 收结案趋势 */
const caseTrendOptions = computed(() => {
  const trend = dashboard.value?.caseTrend ?? []
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收案数', '结案数'] },
    grid: { left: 40, right: 20, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: trend.map((i: any) => i.month) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        name: '收案数',
        type: 'bar',
        data: trend.map((i: any) => i.newCount),
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '结案数',
        type: 'line',
        smooth: true,
        data: trend.map((i: any) => i.closedCount),
        itemStyle: { color: '#67C23A' }
      }
    ]
  }
})

/** 案件状态分布 */
const caseStatusOptions = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { bottom: 0, type: 'scroll' },
  series: [
    {
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      label: { formatter: '{b}\n{c}' },
      data: (dashboard.value?.caseStatusDist ?? []).map((i: any) => ({
        name: i.name,
        value: i.value
      }))
    }
  ]
}))

/** 财务收支趋势 */
const financeTrendOptions = computed(() => {
  const trend = dashboard.value?.financeTrend ?? []
  return {
    tooltip: { trigger: 'axis' },
    legend: { data: ['收入', '支出', '结余'] },
    grid: { left: 60, right: 20, top: 40, bottom: 30 },
    xAxis: { type: 'category', data: trend.map((i: any) => i.month) },
    yAxis: { type: 'value' },
    series: [
      { name: '收入', type: 'bar', data: trend.map((i: any) => i.income), itemStyle: { color: '#67C23A' } },
      { name: '支出', type: 'bar', data: trend.map((i: any) => i.expense), itemStyle: { color: '#F56C6C' } },
      {
        name: '结余',
        type: 'line',
        smooth: true,
        data: trend.map((i: any) => i.profit),
        itemStyle: { color: '#E6A23C' }
      }
    ]
  }
})

/** 利冲拦截统计 */
const conflictOptions = computed(() => {
  const stat = dashboard.value?.conflictStat ?? []
  // 风险等级由低到高使用递进的告警色，禁止级用最深的红
  const colorMap: Record<string, string> = {
    无冲突: '#67C23A',
    低风险: '#409EFF',
    中风险: '#E6A23C',
    高风险: '#F56C6C',
    禁止级: '#C45656'
  }
  return {
    tooltip: { trigger: 'axis' },
    grid: { left: 60, right: 20, top: 20, bottom: 30 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: { type: 'category', data: stat.map((i: any) => i.name) },
    series: [
      {
        type: 'bar',
        data: stat.map((i: any) => ({
          value: i.value,
          itemStyle: { color: colorMap[i.name] ?? '#909399' }
        })),
        label: { show: true, position: 'right' }
      }
    ]
  }
})

/** 金额格式化：万元以上按万元展示，便于主任快速读数 */
function fmtAmount(amount?: number) {
  if (amount == null) return '-'
  const value = Number(amount)
  if (Math.abs(value) >= 10000) {
    return `${(value / 10000).toFixed(2)} 万`
  }
  return value.toFixed(2)
}

const getDashboard = async () => {
  loading.value = true
  try {
    dashboard.value = await LawDashboardApi.getDashboard(queryOfficeId.value)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  officeList.value = await LawOfficeApi.getSimpleOfficeList()
  await getDashboard()
})
</script>
