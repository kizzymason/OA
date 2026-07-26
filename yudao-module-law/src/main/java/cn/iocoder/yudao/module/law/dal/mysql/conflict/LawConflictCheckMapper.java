package cn.iocoder.yudao.module.law.dal.mysql.conflict;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.LawConflictCheckPageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 利益冲突审查单 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawConflictCheckMapper extends BaseMapperX<LawConflictCheckDO> {

    default LawConflictCheckDO selectByCheckNo(String checkNo) {
        return selectOne(LawConflictCheckDO::getCheckNo, checkNo);
    }

    default PageResult<LawConflictCheckDO> selectPage(LawConflictCheckPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawConflictCheckDO>()
                .likeIfPresent(LawConflictCheckDO::getCaseName, reqVO.getCaseName())
                .likeIfPresent(LawConflictCheckDO::getCheckNo, reqVO.getCheckNo())
                .eqIfPresent(LawConflictCheckDO::getStatus, reqVO.getStatus())
                .eqIfPresent(LawConflictCheckDO::getCheckResult, reqVO.getCheckResult())
                .eqIfPresent(LawConflictCheckDO::getRiskLevel, reqVO.getRiskLevel())
                .eqIfPresent(LawConflictCheckDO::getApplyUserId, reqVO.getApplyUserId())
                .eqIfPresent(LawConflictCheckDO::getLeaderUserId, reqVO.getLeaderUserId())
                .eqIfPresent(LawConflictCheckDO::getOfficeId, reqVO.getOfficeId())
                .betweenIfPresent(LawConflictCheckDO::getApplyTime, reqVO.getApplyTime())
                .orderByDesc(LawConflictCheckDO::getId));
    }

    default Long selectCountByRiskLevel(Integer riskLevel) {
        return selectCount(LawConflictCheckDO::getRiskLevel, riskLevel);
    }

}
