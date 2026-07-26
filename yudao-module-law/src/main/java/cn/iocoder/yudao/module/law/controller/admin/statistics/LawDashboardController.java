package cn.iocoder.yudao.module.law.controller.admin.statistics;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.law.controller.admin.statistics.vo.LawDashboardRespVO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckDO;
import cn.iocoder.yudao.module.law.service.statistics.LawStatisticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 律所管理驾驶舱
 *
 * 主任/管委会一屏掌握全所经营：案件总览、收结案趋势、分所对比、律师业绩、
 * 财务收支、利冲拦截、用章统计与风险预警。分所负责人访问同一接口时，
 * 数据权限自动收敛为本分所口径。
 */
@Tag(name = "管理后台 - 律所管理驾驶舱")
@RestController
@RequestMapping("/law/dashboard")
@Validated
public class LawDashboardController {

    @Resource
    private LawStatisticsService statisticsService;

    @GetMapping("/get")
    @Operation(summary = "获得管理驾驶舱数据")
    @Parameter(name = "officeId", description = "分所编号，为空表示按当前用户数据范围统计")
    @PreAuthorize("@ss.hasPermission('law:dashboard:query')")
    public CommonResult<LawDashboardRespVO> getDashboard(
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(statisticsService.getDashboard(getLoginUserId(), officeId));
    }

    @GetMapping("/office-compare")
    @Operation(summary = "获得分所经营对比")
    @PreAuthorize("@ss.hasPermission('law:dashboard:query')")
    public CommonResult<List<LawDashboardRespVO.OfficeItem>> getOfficeCompare() {
        return success(statisticsService.getOfficeCompare());
    }

    @GetMapping("/lawyer-rank")
    @Operation(summary = "获得律师业绩排行")
    @PreAuthorize("@ss.hasPermission('law:dashboard:query')")
    public CommonResult<List<LawDashboardRespVO.LawyerItem>> getLawyerRank() {
        return success(statisticsService.getLawyerRank());
    }

    @GetMapping("/conflict-blocked")
    @Operation(summary = "获得最近被拦截的禁止级利冲")
    @PreAuthorize("@ss.hasPermission('law:dashboard:query')")
    public CommonResult<List<LawConflictCheckDO>> getConflictBlocked(
            @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        return success(statisticsService.getRecentConflictBlocked(limit));
    }

}
