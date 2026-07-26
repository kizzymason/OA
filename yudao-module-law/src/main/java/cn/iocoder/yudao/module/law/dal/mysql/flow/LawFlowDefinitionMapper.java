package cn.iocoder.yudao.module.law.dal.mysql.flow;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowDefinitionPageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowDefinitionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 审批流程定义 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFlowDefinitionMapper extends BaseMapperX<LawFlowDefinitionDO> {

    default LawFlowDefinitionDO selectByCode(String code) {
        return selectOne(LawFlowDefinitionDO::getCode, code);
    }

    default PageResult<LawFlowDefinitionDO> selectPage(LawFlowDefinitionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawFlowDefinitionDO>()
                .likeIfPresent(LawFlowDefinitionDO::getName, reqVO.getName())
                .likeIfPresent(LawFlowDefinitionDO::getCode, reqVO.getCode())
                .eqIfPresent(LawFlowDefinitionDO::getBizType, reqVO.getBizType())
                .eqIfPresent(LawFlowDefinitionDO::getStatus, reqVO.getStatus())
                .orderByAsc(LawFlowDefinitionDO::getBizType)
                .orderByAsc(LawFlowDefinitionDO::getPriority));
    }

    /**
     * 查询指定业务类型下所有启用的流程定义，按优先级升序
     */
    default List<LawFlowDefinitionDO> selectListByBizType(Integer bizType, Integer status) {
        return selectList(new LambdaQueryWrapperX<LawFlowDefinitionDO>()
                .eq(LawFlowDefinitionDO::getBizType, bizType)
                .eqIfPresent(LawFlowDefinitionDO::getStatus, status)
                .orderByAsc(LawFlowDefinitionDO::getPriority)
                .orderByAsc(LawFlowDefinitionDO::getId));
    }

}
