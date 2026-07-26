package cn.iocoder.yudao.module.law.service.statistics;

import cn.iocoder.yudao.module.law.controller.admin.statistics.vo.LawDashboardRespVO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckDO;

import java.util.List;

/**
 * 律所管理驾驶舱统计 Service 接口
 *
 * @author 芋道源码
 */
public interface LawStatisticsService {

    /**
     * 获得管理驾驶舱数据
     *
     * @param userId   当前用户编号，用于统计其待办
     * @param officeId 分所编号；为空表示按当前用户的数据范围统计
     * @return 驾驶舱数据
     */
    LawDashboardRespVO getDashboard(Long userId, Long officeId);

    /**
     * 分所经营对比
     */
    List<LawDashboardRespVO.OfficeItem> getOfficeCompare();

    /**
     * 律师业绩排行
     */
    List<LawDashboardRespVO.LawyerItem> getLawyerRank();

    /**
     * 最近被拦截的禁止级利冲审查单
     */
    List<LawConflictCheckDO> getRecentConflictBlocked(int limit);

}
