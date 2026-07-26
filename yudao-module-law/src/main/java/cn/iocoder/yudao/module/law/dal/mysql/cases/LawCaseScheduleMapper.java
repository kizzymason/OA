package cn.iocoder.yudao.module.law.dal.mysql.cases;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.schedule.LawCaseSchedulePageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseScheduleDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 案件日程与法定期限 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawCaseScheduleMapper extends BaseMapperX<LawCaseScheduleDO> {

    default PageResult<LawCaseScheduleDO> selectPage(LawCaseSchedulePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawCaseScheduleDO>()
                .likeIfPresent(LawCaseScheduleDO::getTitle, reqVO.getTitle())
                .eqIfPresent(LawCaseScheduleDO::getCaseId, reqVO.getCaseId())
                .eqIfPresent(LawCaseScheduleDO::getScheduleType, reqVO.getScheduleType())
                .eqIfPresent(LawCaseScheduleDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(LawCaseScheduleDO::getStatus, reqVO.getStatus())
                .eqIfPresent(LawCaseScheduleDO::getCritical, reqVO.getCritical())
                .betweenIfPresent(LawCaseScheduleDO::getStartTime, reqVO.getStartTime())
                .orderByAsc(LawCaseScheduleDO::getStartTime));
    }

    default List<LawCaseScheduleDO> selectListByCaseId(Long caseId) {
        return selectList(new LambdaQueryWrapperX<LawCaseScheduleDO>()
                .eq(LawCaseScheduleDO::getCaseId, caseId)
                .orderByAsc(LawCaseScheduleDO::getStartTime));
    }

    /**
     * 查询时间区间内的日程，用于日历视图
     */
    default List<LawCaseScheduleDO> selectListByTimeRange(LocalDateTime startTime, LocalDateTime endTime,
                                                          Long ownerUserId) {
        return selectList(new LambdaQueryWrapperX<LawCaseScheduleDO>()
                .eqIfPresent(LawCaseScheduleDO::getOwnerUserId, ownerUserId)
                .betweenIfPresent(LawCaseScheduleDO::getStartTime, startTime, endTime)
                .orderByAsc(LawCaseScheduleDO::getStartTime));
    }

    /**
     * 查询即将到期且未提醒的关键期限，供定时任务推送提醒
     */
    default List<LawCaseScheduleDO> selectRemindList(LocalDateTime deadline) {
        return selectList(new LambdaQueryWrapperX<LawCaseScheduleDO>()
                .eq(LawCaseScheduleDO::getStatus, 1)
                .eq(LawCaseScheduleDO::getRemindStatus, false)
                .le(LawCaseScheduleDO::getStartTime, deadline));
    }

    default int deleteByCaseId(Long caseId) {
        return delete(new LambdaQueryWrapperX<LawCaseScheduleDO>()
                .eq(LawCaseScheduleDO::getCaseId, caseId));
    }

}
