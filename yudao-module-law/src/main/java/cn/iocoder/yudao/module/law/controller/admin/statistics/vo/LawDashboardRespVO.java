package cn.iocoder.yudao.module.law.controller.admin.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "管理后台 - 律所管理驾驶舱 Response VO")
@Data
public class LawDashboardRespVO {

    @Schema(description = "核心指标")
    private Summary summary;

    @Schema(description = "收结案趋势（近 12 个月）")
    private List<TrendItem> caseTrend;

    @Schema(description = "案件类型分布")
    private List<NameValueItem> caseTypeDist;

    @Schema(description = "案件状态分布")
    private List<NameValueItem> caseStatusDist;

    @Schema(description = "案由 TOP10")
    private List<NameValueItem> causeTop;

    @Schema(description = "分所对比")
    private List<OfficeItem> officeCompare;

    @Schema(description = "律师业绩排行 TOP10")
    private List<LawyerItem> lawyerRank;

    @Schema(description = "财务收支趋势（近 12 个月）")
    private List<FinanceTrendItem> financeTrend;

    @Schema(description = "利冲拦截统计")
    private List<NameValueItem> conflictStat;

    @Schema(description = "用章统计")
    private List<NameValueItem> sealStat;

    @Schema(description = "风险预警")
    private RiskAlert riskAlert;

    @Schema(description = "核心指标")
    @Data
    public static class Summary {

        @Schema(description = "案件总数", example = "1286")
        private Long caseTotal;

        @Schema(description = "在办案件数", example = "342")
        private Long caseRunning;

        @Schema(description = "本年新增案件数", example = "268")
        private Long caseYearNew;

        @Schema(description = "本年结案数", example = "195")
        private Long caseYearClosed;

        @Schema(description = "客户总数", example = "526")
        private Long clientTotal;

        @Schema(description = "执业律师数", example = "88")
        private Long lawyerTotal;

        @Schema(description = "分所数量", example = "6")
        private Long officeTotal;

        @Schema(description = "合同总金额")
        private BigDecimal contractAmount;

        @Schema(description = "本年已收金额")
        private BigDecimal receivedAmount;

        @Schema(description = "本年支出金额")
        private BigDecimal paymentAmount;

        @Schema(description = "本年结余")
        private BigDecimal profitAmount;

        @Schema(description = "待办审批数", example = "12")
        private Long todoCount;

    }

    @Schema(description = "趋势项")
    @Data
    public static class TrendItem {

        @Schema(description = "月份", example = "2026-07")
        private String month;

        @Schema(description = "收案数", example = "28")
        private Long newCount;

        @Schema(description = "结案数", example = "21")
        private Long closedCount;

    }

    @Schema(description = "名称-数值项")
    @Data
    public static class NameValueItem {

        @Schema(description = "名称", example = "民事诉讼")
        private String name;

        @Schema(description = "数值", example = "128")
        private Long value;

        @Schema(description = "金额")
        private BigDecimal amount;

    }

    @Schema(description = "分所对比项")
    @Data
    public static class OfficeItem {

        @Schema(description = "分所编号", example = "2")
        private Long officeId;

        @Schema(description = "分所名称", example = "上海分所")
        private String officeName;

        @Schema(description = "案件数", example = "186")
        private Long caseCount;

        @Schema(description = "在办案件数", example = "62")
        private Long runningCount;

        @Schema(description = "律师人数", example = "24")
        private Long lawyerCount;

        @Schema(description = "合同金额")
        private BigDecimal contractAmount;

        @Schema(description = "已收金额")
        private BigDecimal receivedAmount;

        @Schema(description = "人均创收")
        private BigDecimal perCapitaAmount;

    }

    @Schema(description = "律师业绩项")
    @Data
    public static class LawyerItem {

        @Schema(description = "用户编号", example = "1024")
        private Long userId;

        @Schema(description = "姓名", example = "王律师")
        private String userName;

        @Schema(description = "分所名称", example = "上海分所")
        private String officeName;

        @Schema(description = "主办案件数", example = "36")
        private Long caseCount;

        @Schema(description = "在办案件数", example = "12")
        private Long runningCount;

        @Schema(description = "合同金额")
        private BigDecimal contractAmount;

        @Schema(description = "已收金额")
        private BigDecimal receivedAmount;

        @Schema(description = "年度目标")
        private BigDecimal yearTarget;

        @Schema(description = "目标完成率（%）")
        private BigDecimal targetRate;

    }

    @Schema(description = "财务趋势项")
    @Data
    public static class FinanceTrendItem {

        @Schema(description = "月份", example = "2026-07")
        private String month;

        @Schema(description = "收入")
        private BigDecimal income;

        @Schema(description = "支出")
        private BigDecimal expense;

        @Schema(description = "结余")
        private BigDecimal profit;

    }

    @Schema(description = "风险预警")
    @Data
    public static class RiskAlert {

        @Schema(description = "7 天内到期的关键期限数", example = "5")
        private Long deadlineCount;

        @Schema(description = "超期未办的关键期限数", example = "1")
        private Long overdueCount;

        @Schema(description = "90 天未更新进展的在办案件数", example = "8")
        private Long staleCaseCount;

        @Schema(description = "禁止级利冲拦截数", example = "3")
        private Long conflictBlockedCount;

        @Schema(description = "外带未归还印章数", example = "2")
        private Long sealUnreturnedCount;

        @Schema(description = "超时未审批单据数", example = "4")
        private Long flowTimeoutCount;

    }

}
