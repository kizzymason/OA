package cn.iocoder.yudao.module.law.controller.admin.flow;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowDefinitionPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowDefinitionRespVO;
import cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition.LawFlowDefinitionSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowDefinitionDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowNodeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import cn.iocoder.yudao.module.law.service.flow.LawFlowDefinitionService;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

@Tag(name = "管理后台 - 审批流程设计")
@RestController
@RequestMapping("/law/flow-definition")
@Validated
public class LawFlowDefinitionController {

    @Resource
    private LawFlowDefinitionService definitionService;
    @Resource
    private LawOfficeService officeService;

    @PostMapping("/create")
    @Operation(summary = "创建审批流程")
    @PreAuthorize("@ss.hasPermission('law:flow-definition:create')")
    public CommonResult<Long> createDefinition(@Valid @RequestBody LawFlowDefinitionSaveReqVO createReqVO) {
        return success(definitionService.createDefinition(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新审批流程")
    @PreAuthorize("@ss.hasPermission('law:flow-definition:update')")
    public CommonResult<Boolean> updateDefinition(@Valid @RequestBody LawFlowDefinitionSaveReqVO updateReqVO) {
        definitionService.updateDefinition(updateReqVO);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "启用/停用审批流程")
    @PreAuthorize("@ss.hasPermission('law:flow-definition:update')")
    public CommonResult<Boolean> updateStatus(@RequestParam("id") Long id, @RequestParam("status") Integer status) {
        definitionService.updateDefinitionStatus(id, status);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除审批流程")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:flow-definition:delete')")
    public CommonResult<Boolean> deleteDefinition(@RequestParam("id") Long id) {
        definitionService.deleteDefinition(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得审批流程（含节点）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:flow-definition:query')")
    public CommonResult<LawFlowDefinitionRespVO> getDefinition(@RequestParam("id") Long id) {
        LawFlowDefinitionDO definition = definitionService.getDefinition(id);
        LawFlowDefinitionRespVO respVO = BeanUtils.toBean(definition, LawFlowDefinitionRespVO.class);
        if (respVO != null) {
            respVO.setNodes(definitionService.getNodeListByDefinitionId(id));
            respVO.setBizTypeName(LawFlowBizTypeEnum.getNameByType(definition.getBizType()));
            respVO.setOfficeNames(buildOfficeNames(definition.getOfficeIds()));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得审批流程分页")
    @PreAuthorize("@ss.hasPermission('law:flow-definition:query')")
    public CommonResult<PageResult<LawFlowDefinitionRespVO>> getDefinitionPage(
            @Valid LawFlowDefinitionPageReqVO pageReqVO) {
        PageResult<LawFlowDefinitionDO> pageResult = definitionService.getDefinitionPage(pageReqVO);
        PageResult<LawFlowDefinitionRespVO> result = BeanUtils.toBean(pageResult, LawFlowDefinitionRespVO.class);
        // 批量填充节点，便于列表直接展示审批链路
        Map<Long, List<LawFlowNodeDO>> nodeMap = definitionService
                .getNodeListByDefinitionIds(convertSet(pageResult.getList(), LawFlowDefinitionDO::getId))
                .stream().collect(Collectors.groupingBy(LawFlowNodeDO::getDefinitionId));
        result.getList().forEach(item -> {
            item.setNodes(nodeMap.getOrDefault(item.getId(), new ArrayList<>()));
            item.setBizTypeName(LawFlowBizTypeEnum.getNameByType(item.getBizType()));
            item.setOfficeNames(buildOfficeNames(item.getOfficeIds()));
        });
        return success(result);
    }

    @GetMapping("/biz-type-list")
    @Operation(summary = "获得可配置的审批业务类型列表")
    public CommonResult<List<Map<String, Object>>> getBizTypeList() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (LawFlowBizTypeEnum bizType : LawFlowBizTypeEnum.values()) {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("type", bizType.getType());
            map.put("name", bizType.getName());
            map.put("tableName", bizType.getTableName());
            list.add(map);
        }
        return success(list);
    }

    private List<String> buildOfficeNames(List<Long> officeIds) {
        if (officeIds == null || officeIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<LawOfficeDO> offices = officeService.getOfficeList(officeIds);
        return convertList(offices, LawOfficeDO::getName);
    }

}
