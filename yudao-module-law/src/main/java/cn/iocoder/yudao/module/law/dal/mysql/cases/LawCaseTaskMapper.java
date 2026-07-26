package cn.iocoder.yudao.module.law.dal.mysql.cases;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.task.LawCaseTaskPageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseTaskDO;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseTaskStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 案件任务 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawCaseTaskMapper extends BaseMapperX<LawCaseTaskDO> {

    default PageResult<LawCaseTaskDO> selectPage(LawCaseTaskPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawCaseTaskDO>()
                .likeIfPresent(LawCaseTaskDO::getTitle, reqVO.getTitle())
                .eqIfPresent(LawCaseTaskDO::getCaseId, reqVO.getCaseId())
                .eqIfPresent(LawCaseTaskDO::getAssigneeUserId, reqVO.getAssigneeUserId())
                .eqIfPresent(LawCaseTaskDO::getStatus, reqVO.getStatus())
                .eqIfPresent(LawCaseTaskDO::getPriority, reqVO.getPriority())
                .betweenIfPresent(LawCaseTaskDO::getPlanEndTime, reqVO.getPlanEndTime())
                .orderByDesc(LawCaseTaskDO::getId));
    }

    default List<LawCaseTaskDO> selectListByCaseId(Long caseId) {
        return selectList(LawCaseTaskDO::getCaseId, caseId);
    }

    default Long selectTodoCountByUserId(Long userId) {
        return selectCount(new LambdaQueryWrapperX<LawCaseTaskDO>()
                .eq(LawCaseTaskDO::getAssigneeUserId, userId)
                .in(LawCaseTaskDO::getStatus, LawCaseTaskStatusEnum.TODO.getStatus(),
                        LawCaseTaskStatusEnum.DOING.getStatus()));
    }

    default int deleteByCaseId(Long caseId) {
        return delete(new LambdaQueryWrapperX<LawCaseTaskDO>()
                .eq(LawCaseTaskDO::getCaseId, caseId));
    }

}
