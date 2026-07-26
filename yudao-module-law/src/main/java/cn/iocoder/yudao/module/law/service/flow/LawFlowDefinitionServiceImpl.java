package cn.iocoder.yudao.module.law.service.flow;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowDefinitionPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowDefinitionSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowNodeSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowDefinitionDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowNodeDO;
import cn.iocoder.yudao.module.law.dal.mysql.flow.LawFlowDefinitionMapper;
import cn.iocoder.yudao.module.law.dal.mysql.flow.LawFlowNodeMapper;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 审批流程定义 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LawFlowDefinitionServiceImpl implements LawFlowDefinitionService {

    @Resource
    private LawFlowDefinitionMapper definitionMapper;
    @Resource
    private LawFlowNodeMapper nodeMapper;
    @Resource
    private LawOfficeService officeService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDefinition(LawFlowDefinitionSaveReqVO createReqVO) {
        validateForCreateOrUpdate(null, createReqVO);
        LawFlowDefinitionDO definition = BeanUtils.toBean(createReqVO, LawFlowDefinitionDO.class);
        definition.setVersion(1);
        definitionMapper.insert(definition);
        // 保存节点
        saveNodes(definition.getId(), createReqVO.getNodes());
        return definition.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDefinition(LawFlowDefinitionSaveReqVO updateReqVO) {
        LawFlowDefinitionDO oldDefinition = validateDefinitionExists(updateReqVO.getId());
        validateForCreateOrUpdate(updateReqVO.getId(), updateReqVO);
        LawFlowDefinitionDO definition = BeanUtils.toBean(updateReqVO, LawFlowDefinitionDO.class);
        // 版本号自增：已发起的历史实例保留旧版本快照，不受本次修改影响
        definition.setVersion(oldDefinition.getVersion() == null ? 1 : oldDefinition.getVersion() + 1);
        definitionMapper.updateById(definition);
        // 全量重建节点
        nodeMapper.deleteByDefinitionId(updateReqVO.getId());
        saveNodes(updateReqVO.getId(), updateReqVO.getNodes());
    }

    private void saveNodes(Long definitionId, List<LawFlowNodeSaveReqVO> nodeVOList) {
        List<LawFlowNodeDO> nodes = convertList(nodeVOList, nodeVO -> {
            LawFlowNodeDO node = BeanUtils.toBean(nodeVO, LawFlowNodeDO.class);
            node.setId(null);
            node.setDefinitionId(definitionId);
            return node;
        });
        nodeMapper.insertBatch(nodes);
    }

    private void validateForCreateOrUpdate(Long id, LawFlowDefinitionSaveReqVO reqVO) {
        // 至少一个节点
        if (CollUtil.isEmpty(reqVO.getNodes())) {
            throw exception(FLOW_DEFINITION_NODE_EMPTY);
        }
        // 流程标识唯一
        LawFlowDefinitionDO definition = definitionMapper.selectByCode(reqVO.getCode());
        if (definition != null && !Objects.equals(definition.getId(), id)) {
            throw exception(FLOW_DEFINITION_KEY_DUPLICATE);
        }
        // 适用分所有效
        officeService.validateOfficeList(reqVO.getOfficeIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDefinition(Long id) {
        validateDefinitionExists(id);
        definitionMapper.deleteById(id);
        nodeMapper.deleteByDefinitionId(id);
    }

    @Override
    public void updateDefinitionStatus(Long id, Integer status) {
        validateDefinitionExists(id);
        definitionMapper.updateById(new LawFlowDefinitionDO().setId(id).setStatus(status));
    }

    private LawFlowDefinitionDO validateDefinitionExists(Long id) {
        LawFlowDefinitionDO definition = definitionMapper.selectById(id);
        if (definition == null) {
            throw exception(FLOW_DEFINITION_NOT_EXISTS);
        }
        return definition;
    }

    @Override
    public LawFlowDefinitionDO getDefinition(Long id) {
        return definitionMapper.selectById(id);
    }

    @Override
    public PageResult<LawFlowDefinitionDO> getDefinitionPage(LawFlowDefinitionPageReqVO pageReqVO) {
        return definitionMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawFlowNodeDO> getNodeListByDefinitionId(Long definitionId) {
        return nodeMapper.selectListByDefinitionId(definitionId);
    }

    @Override
    public List<LawFlowNodeDO> getNodeListByDefinitionIds(Collection<Long> definitionIds) {
        if (CollUtil.isEmpty(definitionIds)) {
            return Collections.emptyList();
        }
        return nodeMapper.selectListByDefinitionIds(definitionIds);
    }

    @Override
    public List<LawFlowDefinitionDO> getEnableDefinitionListByBizType(Integer bizType) {
        return definitionMapper.selectListByBizType(bizType, CommonStatusEnum.ENABLE.getStatus());
    }

}
