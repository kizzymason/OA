package cn.iocoder.yudao.module.law.dal.mysql.flow;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskPageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowTaskDO;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowTaskResultEnum;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 审批任务 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFlowTaskMapper extends BaseMapperX<LawFlowTaskDO> {

    default List<LawFlowTaskDO> selectListByInstanceId(Long instanceId) {
        return selectList(new LambdaQueryWrapperX<LawFlowTaskDO>()
                .eq(LawFlowTaskDO::getInstanceId, instanceId)
                .orderByAsc(LawFlowTaskDO::getNodeSort)
                .orderByAsc(LawFlowTaskDO::getId));
    }

    default List<LawFlowTaskDO> selectListByInstanceIds(Collection<Long> instanceIds) {
        return selectList(new LambdaQueryWrapperX<LawFlowTaskDO>()
                .in(LawFlowTaskDO::getInstanceId, instanceIds)
                .orderByAsc(LawFlowTaskDO::getNodeSort));
    }

    /**
     * 查询某个流程实例在某节点下所有待审批任务
     */
    default List<LawFlowTaskDO> selectRunningListByInstanceIdAndNodeId(Long instanceId, Long nodeId) {
        return selectList(new LambdaQueryWrapperX<LawFlowTaskDO>()
                .eq(LawFlowTaskDO::getInstanceId, instanceId)
                .eq(LawFlowTaskDO::getNodeId, nodeId)
                .eq(LawFlowTaskDO::getResult, LawFlowTaskResultEnum.RUNNING.getResult())
                .orderByAsc(LawFlowTaskDO::getSequenceOrder));
    }

    default List<LawFlowTaskDO> selectListByInstanceIdAndNodeId(Long instanceId, Long nodeId) {
        return selectList(new LambdaQueryWrapperX<LawFlowTaskDO>()
                .eq(LawFlowTaskDO::getInstanceId, instanceId)
                .eq(LawFlowTaskDO::getNodeId, nodeId)
                .orderByAsc(LawFlowTaskDO::getSequenceOrder));
    }

    /**
     * 我的待办分页
     */
    default PageResult<LawFlowTaskDO> selectTodoPage(LawFlowTaskPageReqVO reqVO, Long userId) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawFlowTaskDO>()
                .eq(LawFlowTaskDO::getAssigneeUserId, userId)
                .eq(LawFlowTaskDO::getResult, LawFlowTaskResultEnum.RUNNING.getResult())
                .inIfPresent(LawFlowTaskDO::getInstanceId, reqVO.getInstanceIds())
                .betweenIfPresent(LawFlowTaskDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(LawFlowTaskDO::getId));
    }

    /**
     * 我的已办分页
     */
    default PageResult<LawFlowTaskDO> selectDonePage(LawFlowTaskPageReqVO reqVO, Long userId) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawFlowTaskDO>()
                .inIfPresent(LawFlowTaskDO::getInstanceId, reqVO.getInstanceIds())
                .betweenIfPresent(LawFlowTaskDO::getCreateTime, reqVO.getCreateTime())
                .eq(LawFlowTaskDO::getAssigneeUserId, userId)
                .ne(LawFlowTaskDO::getResult, LawFlowTaskResultEnum.RUNNING.getResult())
                .orderByDesc(LawFlowTaskDO::getId));
    }

    default Long selectTodoCount(Long userId) {
        return selectCount(new LambdaQueryWrapperX<LawFlowTaskDO>()
                .eq(LawFlowTaskDO::getAssigneeUserId, userId)
                .eq(LawFlowTaskDO::getResult, LawFlowTaskResultEnum.RUNNING.getResult()));
    }

    /**
     * 查询已超时的待审批任务，供定时任务处理
     */
    default List<LawFlowTaskDO> selectTimeoutList(LocalDateTime now) {
        return selectList(new LambdaQueryWrapperX<LawFlowTaskDO>()
                .eq(LawFlowTaskDO::getResult, LawFlowTaskResultEnum.RUNNING.getResult())
                .isNotNull(LawFlowTaskDO::getTimeoutTime)
                .lt(LawFlowTaskDO::getTimeoutTime, now));
    }

}
