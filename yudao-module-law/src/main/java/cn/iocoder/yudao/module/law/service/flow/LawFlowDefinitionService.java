package cn.iocoder.yudao.module.law.service.flow;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowDefinitionPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowDefinitionSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowDefinitionDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowNodeDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;

/**
 * 审批流程定义 Service 接口
 *
 * @author 芋道源码
 */
public interface LawFlowDefinitionService {

    Long createDefinition(@Valid LawFlowDefinitionSaveReqVO createReqVO);

    void updateDefinition(@Valid LawFlowDefinitionSaveReqVO updateReqVO);

    void deleteDefinition(Long id);

    void updateDefinitionStatus(Long id, Integer status);

    LawFlowDefinitionDO getDefinition(Long id);

    PageResult<LawFlowDefinitionDO> getDefinitionPage(LawFlowDefinitionPageReqVO pageReqVO);

    List<LawFlowNodeDO> getNodeListByDefinitionId(Long definitionId);

    List<LawFlowNodeDO> getNodeListByDefinitionIds(Collection<Long> definitionIds);

    /**
     * 获得指定业务类型下所有启用的流程定义
     */
    List<LawFlowDefinitionDO> getEnableDefinitionListByBizType(Integer bizType);

}
