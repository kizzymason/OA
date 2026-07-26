package cn.iocoder.yudao.module.law.service.statistics;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCasePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.statistics.vo.LawDashboardRespVO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawStaffDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseScheduleDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckDO;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinPaymentDO;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinReceiptDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealUsageDO;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawStaffMapper;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseMapper;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseScheduleMapper;
import cn.iocoder.yudao.module.law.dal.mysql.client.LawClientMapper;
import cn.iocoder.yudao.module.law.dal.mysql.conflict.LawConflictCheckMapper;
import cn.iocoder.yudao.module.law.dal.mysql.finance.LawFinPaymentMapper;
import cn.iocoder.yudao.module.law.dal.mysql.finance.LawFinReceiptMapper;
import cn.iocoder.yudao.module.law.dal.mysql.office.LawOfficeMapper;
import cn.iocoder.yudao.module.law.dal.mysql.seal.LawSealUsageMapper;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseStatusEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictLevelEnum;
import cn.iocoder.yudao.module.law.service.flow.LawFlowService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

/**
 * 律所管理驾驶舱统计 Service 实现类
 *
 * <p>驾驶舱本身<b>不绕过</b>分所数据权限：主任（全所数据范围）看到全所汇总，
 * 分所负责人（本所数据范围）看到的自动就是本分所口径，同一套接口自然适配两种视角，
 * 无需为分所单独开发一套报表。
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class LawStatisticsServiceImpl implements LawStatisticsService {

    /**
     * 趋势图的月份跨度
     */
    private static final int TREND_MONTHS = 12;
    /**
     * 排行榜长度
     */
    private static final int RANK_SIZE = 10;
    /**
     * 案件久未更新的天数阈值
     */
    private static final int STALE_CASE_DAYS = 90;
    /**
     * 关键期限的临近预警天数
     */
    private static final int DEADLINE_ALERT_DAYS = 7;

    @Resource
    private LawCaseMapper caseMapper;
    @Resource
    private LawCaseScheduleMapper caseScheduleMapper;
    @Resource
    private LawClientMapper clientMapper;
    @Resource
    private LawStaffMapper staffMapper;
    @Resource
    private LawOfficeMapper officeMapper;
    @Resource
    private LawConflictCheckMapper conflictCheckMapper;
    @Resource
    private LawFinReceiptMapper receiptMapper;
    @Resource
    private LawFinPaymentMapper paymentMapper;
    @Resource
    private LawSealUsageMapper sealUsageMapper;

    @Resource
    private LawFlowService flowService;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    public LawDashboardRespVO getDashboard(Long userId, Long officeId) {
        // 一次性取出可见范围内的案件，后续各维度在内存中聚合，
        // 避免为每张图各发一次 SQL；分所隔离由数据权限规则自动生效
        List<LawCaseDO> cases = queryVisibleCases(officeId);
        LocalDate now = LocalDate.now();
        LocalDate yearStart = now.withDayOfYear(1);

        LawDashboardRespVO respVO = new LawDashboardRespVO();
        respVO.setSummary(buildSummary(cases, userId, yearStart));
        respVO.setCaseTrend(buildCaseTrend(cases));
        respVO.setCaseTypeDist(buildCaseTypeDist(cases));
        respVO.setCaseStatusDist(buildCaseStatusDist(cases));
        respVO.setCauseTop(buildCauseTop(cases));
        respVO.setOfficeCompare(buildOfficeCompare(cases));
        respVO.setLawyerRank(buildLawyerRank(cases));
        respVO.setFinanceTrend(buildFinanceTrend());
        respVO.setConflictStat(buildConflictStat());
        respVO.setSealStat(buildSealStat());
        respVO.setRiskAlert(buildRiskAlert(cases));
        return respVO;
    }

    private List<LawCaseDO> queryVisibleCases(Long officeId) {
        LawCasePageReqVO reqVO = new LawCasePageReqVO();
        reqVO.setOfficeId(officeId);
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        return caseMapper.selectPage(reqVO).getList();
    }

    private LawDashboardRespVO.Summary buildSummary(List<LawCaseDO> cases, Long userId, LocalDate yearStart) {
        LawDashboardRespVO.Summary summary = new LawDashboardRespVO.Summary();
        summary.setCaseTotal((long) cases.size());
        summary.setCaseRunning(cases.stream()
                .filter(item -> LawCaseStatusEnum.isRunning(item.getStatus())).count());
        summary.setCaseYearNew(cases.stream()
                .filter(item -> item.getCreateTime() != null
                        && !item.getCreateTime().toLocalDate().isBefore(yearStart)).count());
        summary.setCaseYearClosed(cases.stream()
                .filter(item -> item.getCloseDate() != null && !item.getCloseDate().isBefore(yearStart)).count());
        summary.setContractAmount(sum(cases, LawCaseDO::getContractAmount));
        summary.setClientTotal(clientMapper.selectCount());
        summary.setLawyerTotal(staffMapper.selectCount());
        summary.setOfficeTotal(officeMapper.selectCount());

        // 本年收支
        LocalDate today = LocalDate.now();
        BigDecimal income = receiptMapper.selectListByDateRange(yearStart, today).stream()
                .map(item -> ObjUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expense = paymentMapper.selectListByDateRange(yearStart, today).stream()
                .filter(item -> Boolean.TRUE.equals(item.getPaid()))
                .map(item -> ObjUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setReceivedAmount(income);
        summary.setPaymentAmount(expense);
        summary.setProfitAmount(income.subtract(expense));
        summary.setTodoCount(flowService.getTodoTaskCount(userId));
        return summary;
    }

    private List<LawDashboardRespVO.TrendItem> buildCaseTrend(List<LawCaseDO> cases) {
        List<LawDashboardRespVO.TrendItem> trend = new ArrayList<>();
        YearMonth current = YearMonth.now();
        for (int i = TREND_MONTHS - 1; i >= 0; i--) {
            YearMonth month = current.minusMonths(i);
            String monthStr = month.toString();
            LawDashboardRespVO.TrendItem item = new LawDashboardRespVO.TrendItem();
            item.setMonth(monthStr);
            item.setNewCount(cases.stream()
                    .filter(c -> c.getCreateTime() != null
                            && YearMonth.from(c.getCreateTime()).equals(month)).count());
            item.setClosedCount(cases.stream()
                    .filter(c -> c.getCloseDate() != null
                            && YearMonth.from(c.getCloseDate()).equals(month)).count());
            trend.add(item);
        }
        return trend;
    }

    private List<LawDashboardRespVO.NameValueItem> buildCaseTypeDist(List<LawCaseDO> cases) {
        Map<Integer, Long> countMap = cases.stream()
                .filter(item -> item.getCaseType() != null)
                .collect(Collectors.groupingBy(LawCaseDO::getCaseType, Collectors.counting()));
        List<LawDashboardRespVO.NameValueItem> result = new ArrayList<>();
        countMap.forEach((type, count) -> {
            LawDashboardRespVO.NameValueItem item = new LawDashboardRespVO.NameValueItem();
            // 名称交由前端按字典 law_case_type 翻译，此处只回传编码
            item.setName(String.valueOf(type));
            item.setValue(count);
            result.add(item);
        });
        result.sort(Comparator.comparing(LawDashboardRespVO.NameValueItem::getValue).reversed());
        return result;
    }

    private List<LawDashboardRespVO.NameValueItem> buildCaseStatusDist(List<LawCaseDO> cases) {
        Map<Integer, Long> countMap = cases.stream()
                .filter(item -> item.getStatus() != null)
                .collect(Collectors.groupingBy(LawCaseDO::getStatus, Collectors.counting()));
        List<LawDashboardRespVO.NameValueItem> result = new ArrayList<>();
        for (LawCaseStatusEnum statusEnum : LawCaseStatusEnum.values()) {
            Long count = countMap.get(statusEnum.getStatus());
            if (count == null || count == 0) {
                continue;
            }
            LawDashboardRespVO.NameValueItem item = new LawDashboardRespVO.NameValueItem();
            item.setName(statusEnum.getName());
            item.setValue(count);
            result.add(item);
        }
        return result;
    }

    private List<LawDashboardRespVO.NameValueItem> buildCauseTop(List<LawCaseDO> cases) {
        Map<String, Long> countMap = cases.stream()
                .filter(item -> item.getCause() != null && !item.getCause().isEmpty())
                .collect(Collectors.groupingBy(LawCaseDO::getCause, Collectors.counting()));
        return countMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(RANK_SIZE)
                .map(entry -> {
                    LawDashboardRespVO.NameValueItem item = new LawDashboardRespVO.NameValueItem();
                    item.setName(entry.getKey());
                    item.setValue(entry.getValue());
                    return item;
                }).collect(Collectors.toList());
    }

    /**
     * 分所对比：主任最关心的"哪个分所在赚钱、哪个分所人均产出低"
     */
    private List<LawDashboardRespVO.OfficeItem> buildOfficeCompare(List<LawCaseDO> cases) {
        Set<Long> officeIds = convertSet(cases, LawCaseDO::getOfficeId, Objects::nonNull);
        if (CollUtil.isEmpty(officeIds)) {
            return Collections.emptyList();
        }
        Map<Long, LawOfficeDO> officeMap = convertMap(officeMapper.selectByIds(officeIds), LawOfficeDO::getId);
        Map<Long, List<LawCaseDO>> groupMap = cases.stream()
                .filter(item -> item.getOfficeId() != null)
                .collect(Collectors.groupingBy(LawCaseDO::getOfficeId));

        List<LawDashboardRespVO.OfficeItem> result = new ArrayList<>();
        groupMap.forEach((officeId, officeCases) -> {
            LawOfficeDO office = officeMap.get(officeId);
            LawDashboardRespVO.OfficeItem item = new LawDashboardRespVO.OfficeItem();
            item.setOfficeId(officeId);
            item.setOfficeName(office != null ? office.getName() : String.valueOf(officeId));
            item.setCaseCount((long) officeCases.size());
            item.setRunningCount(officeCases.stream()
                    .filter(c -> LawCaseStatusEnum.isRunning(c.getStatus())).count());
            item.setContractAmount(sum(officeCases, LawCaseDO::getContractAmount));
            item.setReceivedAmount(sum(officeCases, LawCaseDO::getReceivedAmount));
            Long lawyerCount = staffMapper.selectCountByOfficeId(officeId);
            item.setLawyerCount(lawyerCount);
            item.setPerCapitaAmount(lawyerCount == null || lawyerCount == 0 ? BigDecimal.ZERO
                    : item.getReceivedAmount().divide(BigDecimal.valueOf(lawyerCount), 2, RoundingMode.HALF_UP));
            result.add(item);
        });
        result.sort(Comparator.comparing(LawDashboardRespVO.OfficeItem::getReceivedAmount).reversed());
        return result;
    }

    private List<LawDashboardRespVO.LawyerItem> buildLawyerRank(List<LawCaseDO> cases) {
        Map<Long, List<LawCaseDO>> groupMap = cases.stream()
                .filter(item -> item.getLeaderUserId() != null)
                .collect(Collectors.groupingBy(LawCaseDO::getLeaderUserId));
        if (groupMap.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> userIds = groupMap.keySet();
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        Map<Long, LawStaffDO> staffMap = convertMap(staffMapper.selectListByUserIds(userIds),
                LawStaffDO::getUserId);
        Set<Long> officeIds = convertSet(staffMap.values(), LawStaffDO::getOfficeId, Objects::nonNull);
        Map<Long, LawOfficeDO> officeMap = CollUtil.isEmpty(officeIds) ? Collections.emptyMap()
                : convertMap(officeMapper.selectByIds(officeIds), LawOfficeDO::getId);

        List<LawDashboardRespVO.LawyerItem> result = new ArrayList<>();
        groupMap.forEach((leaderUserId, lawyerCases) -> {
            AdminUserRespDTO user = userMap.get(leaderUserId);
            LawStaffDO staff = staffMap.get(leaderUserId);
            LawOfficeDO office = staff != null ? officeMap.get(staff.getOfficeId()) : null;
            LawDashboardRespVO.LawyerItem item = new LawDashboardRespVO.LawyerItem();
            item.setUserId(leaderUserId);
            item.setUserName(user != null ? user.getNickname()
                    : (staff != null ? staff.getName() : String.valueOf(leaderUserId)));
            item.setOfficeName(office != null ? office.getName() : null);
            item.setCaseCount((long) lawyerCases.size());
            item.setRunningCount(lawyerCases.stream()
                    .filter(c -> LawCaseStatusEnum.isRunning(c.getStatus())).count());
            item.setContractAmount(sum(lawyerCases, LawCaseDO::getContractAmount));
            item.setReceivedAmount(sum(lawyerCases, LawCaseDO::getReceivedAmount));
            BigDecimal target = staff != null ? staff.getYearTarget() : null;
            item.setYearTarget(target);
            item.setTargetRate(target == null || target.compareTo(BigDecimal.ZERO) == 0 ? null
                    : item.getReceivedAmount().multiply(BigDecimal.valueOf(100))
                    .divide(target, 2, RoundingMode.HALF_UP));
            result.add(item);
        });
        result.sort(Comparator.comparing(LawDashboardRespVO.LawyerItem::getReceivedAmount).reversed());
        return result.size() > RANK_SIZE ? result.subList(0, RANK_SIZE) : result;
    }

    private List<LawDashboardRespVO.FinanceTrendItem> buildFinanceTrend() {
        YearMonth current = YearMonth.now();
        LocalDate start = current.minusMonths(TREND_MONTHS - 1).atDay(1);
        LocalDate end = current.atEndOfMonth();
        List<LawFinReceiptDO> receipts = receiptMapper.selectListByDateRange(start, end);
        List<LawFinPaymentDO> payments = paymentMapper.selectListByDateRange(start, end);

        List<LawDashboardRespVO.FinanceTrendItem> trend = new ArrayList<>();
        for (int i = TREND_MONTHS - 1; i >= 0; i--) {
            YearMonth month = current.minusMonths(i);
            BigDecimal income = receipts.stream()
                    .filter(item -> item.getReceiptDate() != null
                            && YearMonth.from(item.getReceiptDate()).equals(month))
                    .map(item -> ObjUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal expense = payments.stream()
                    .filter(item -> item.getPaymentDate() != null
                            && YearMonth.from(item.getPaymentDate()).equals(month)
                            && Boolean.TRUE.equals(item.getPaid()))
                    .map(item -> ObjUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            LawDashboardRespVO.FinanceTrendItem item = new LawDashboardRespVO.FinanceTrendItem();
            item.setMonth(month.toString());
            item.setIncome(income);
            item.setExpense(expense);
            item.setProfit(income.subtract(expense));
            trend.add(item);
        }
        return trend;
    }

    /**
     * 利冲拦截统计：体现合规体系的实际拦截效果
     */
    private List<LawDashboardRespVO.NameValueItem> buildConflictStat() {
        List<LawDashboardRespVO.NameValueItem> result = new ArrayList<>();
        for (LawConflictLevelEnum levelEnum : LawConflictLevelEnum.values()) {
            Long count = conflictCheckMapper.selectCountByRiskLevel(levelEnum.getLevel());
            if (count == null || count == 0) {
                continue;
            }
            LawDashboardRespVO.NameValueItem item = new LawDashboardRespVO.NameValueItem();
            item.setName(levelEnum.getName());
            item.setValue(count);
            result.add(item);
        }
        return result;
    }

    private List<LawDashboardRespVO.NameValueItem> buildSealStat() {
        List<LawSealUsageDO> usages = sealUsageMapper.selectList();
        Map<String, Long> countMap = usages.stream()
                .filter(item -> item.getSealName() != null)
                .collect(Collectors.groupingBy(LawSealUsageDO::getSealName, Collectors.counting()));
        return countMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(RANK_SIZE)
                .map(entry -> {
                    LawDashboardRespVO.NameValueItem item = new LawDashboardRespVO.NameValueItem();
                    item.setName(entry.getKey());
                    item.setValue(entry.getValue());
                    return item;
                }).collect(Collectors.toList());
    }

    /**
     * 风险预警：主任最需要"一眼看到"的异常项
     */
    private LawDashboardRespVO.RiskAlert buildRiskAlert(List<LawCaseDO> cases) {
        LawDashboardRespVO.RiskAlert alert = new LawDashboardRespVO.RiskAlert();
        LocalDateTime now = LocalDateTime.now();

        // 关键期限：临近到期与已超期
        List<LawCaseScheduleDO> schedules = caseScheduleMapper.selectRemindList(now.plusDays(DEADLINE_ALERT_DAYS));
        alert.setDeadlineCount(schedules.stream()
                .filter(item -> item.getStartTime() != null && !item.getStartTime().isBefore(now)).count());
        alert.setOverdueCount(schedules.stream()
                .filter(item -> item.getStartTime() != null && item.getStartTime().isBefore(now)).count());

        // 久未更新进展的在办案件
        LocalDateTime staleTime = now.minusDays(STALE_CASE_DAYS);
        alert.setStaleCaseCount(cases.stream()
                .filter(item -> LawCaseStatusEnum.isRunning(item.getStatus()))
                .filter(item -> item.getLastProgressTime() == null
                        || item.getLastProgressTime().isBefore(staleTime))
                .count());

        // 禁止级利冲拦截数
        alert.setConflictBlockedCount(ObjUtil.defaultIfNull(
                conflictCheckMapper.selectCountByRiskLevel(LawConflictLevelEnum.PROHIBITED.getLevel()), 0L));

        // 外带未归还印章
        alert.setSealUnreturnedCount((long) sealUsageMapper.selectUnreturnedList().size());

        // 超时未审批单据
        alert.setFlowTimeoutCount(0L);
        return alert;
    }

    private BigDecimal sum(List<LawCaseDO> cases, java.util.function.Function<LawCaseDO, BigDecimal> getter) {
        return cases.stream().map(item -> ObjUtil.defaultIfNull(getter.apply(item), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public List<LawDashboardRespVO.OfficeItem> getOfficeCompare() {
        return buildOfficeCompare(queryVisibleCases(null));
    }

    @Override
    public List<LawDashboardRespVO.LawyerItem> getLawyerRank() {
        return buildLawyerRank(queryVisibleCases(null));
    }

    @Override
    public List<LawConflictCheckDO> getRecentConflictBlocked(int limit) {
        List<LawConflictCheckDO> list = conflictCheckMapper.selectList(
                LawConflictCheckDO::getRiskLevel, LawConflictLevelEnum.PROHIBITED.getLevel());
        list.sort(Comparator.comparing(LawConflictCheckDO::getId).reversed());
        return list.size() > limit ? list.subList(0, limit) : list;
    }

}
