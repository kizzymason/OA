package cn.iocoder.yudao.module.law.dal.mysql.flow;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.instance.LawFlowInstancePageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowInstanceDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 审批流程实例 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFlowInstanceMapper extends BaseMapperX<LawFlowInstanceDO> {

    default LawFlowInstanceDO selectByBiz(Integer bizType, Long bizId) {
        return selectOne(new LambdaQueryWrapperX<LawFlowInstanceDO>()
                .eq(LawFlowInstanceDO::getBizType, bizType)
                .eq(LawFlowInstanceDO::getBizId, bizId)
                .orderByDesc(LawFlowInstanceDO::getId)
                .last("LIMIT 1"));
    }

    default LawFlowInstanceDO selectRunningByBiz(Integer bizType, Long bizId) {
        return selectOne(new LambdaQueryWrapperX<LawFlowInstanceDO>()
                .eq(LawFlowInstanceDO::getBizType, bizType)
                .eq(LawFlowInstanceDO::getBizId, bizId)
                .eq(LawFlowInstanceDO::getStatus, LawAuditStatusEnum.PROCESS.getStatus())
                .last("LIMIT 1"));
    }

    default PageResult<LawFlowInstanceDO> selectPage(LawFlowInstancePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawFlowInstanceDO>()
                .likeIfPresent(LawFlowInstanceDO::getBizTitle, reqVO.getBizTitle())
                .eqIfPresent(LawFlowInstanceDO::getBizType, reqVO.getBizType())
                .eqIfPresent(LawFlowInstanceDO::getStatus, reqVO.getStatus())
                .eqIfPresent(LawFlowInstanceDO::getStartUserId, reqVO.getStartUserId())
                .eqIfPresent(LawFlowInstanceDO::getOfficeId, reqVO.getOfficeId())
                .betweenIfPresent(LawFlowInstanceDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(LawFlowInstanceDO::getId));
    }

    default List<LawFlowInstanceDO> selectListByStatus(Integer status) {
        return selectList(LawFlowInstanceDO::getStatus, status);
    }

}
