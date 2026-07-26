package cn.iocoder.yudao.module.law.controller.admin.conflict;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.LawConflictRuleSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictRuleDO;
import cn.iocoder.yudao.module.law.dal.mysql.conflict.LawConflictRuleMapper;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictRuleTypeEnum;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 利益冲突规则配置
 *
 * 各律所合规尺度不同，可在此调整每条规则的风险等级、是否强制拦截、检索范围，
 * 使利冲审查标准贴合本所的《利益冲突审查管理办法》。
 */
@Tag(name = "管理后台 - 利益冲突规则")
@RestController
@RequestMapping("/law/conflict-rule")
@Validated
public class LawConflictRuleController {

    @Resource
    private LawConflictRuleMapper conflictRuleMapper;

    @PostMapping("/create")
    @Operation(summary = "创建利冲规则")
    @PreAuthorize("@ss.hasPermission('law:conflict-rule:create')")
    public CommonResult<Long> createRule(@Valid @RequestBody LawConflictRuleSaveReqVO createReqVO) {
        LawConflictRuleDO rule = BeanUtils.toBean(createReqVO, LawConflictRuleDO.class);
        conflictRuleMapper.insert(rule);
        return success(rule.getId());
    }

    @PutMapping("/update")
    @Operation(summary = "更新利冲规则")
    @PreAuthorize("@ss.hasPermission('law:conflict-rule:update')")
    public CommonResult<Boolean> updateRule(@Valid @RequestBody LawConflictRuleSaveReqVO updateReqVO) {
        conflictRuleMapper.updateById(BeanUtils.toBean(updateReqVO, LawConflictRuleDO.class));
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除利冲规则")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:conflict-rule:delete')")
    public CommonResult<Boolean> deleteRule(@RequestParam("id") Long id) {
        conflictRuleMapper.deleteById(id);
        return success(true);
    }

    @GetMapping("/list")
    @Operation(summary = "获得利冲规则列表")
    @PreAuthorize("@ss.hasPermission('law:conflict-rule:query')")
    public CommonResult<List<LawConflictRuleDO>> getRuleList(
            @RequestParam(value = "status", required = false) Integer status) {
        return success(conflictRuleMapper.selectListByStatus(status));
    }

    @GetMapping("/rule-type-list")
    @Operation(summary = "获得可配置的利冲规则类型（含默认风险等级）")
    public CommonResult<List<Map<String, Object>>> getRuleTypeList() {
        List<Map<String, Object>> list = new ArrayList<>();
        for (LawConflictRuleTypeEnum ruleType : LawConflictRuleTypeEnum.values()) {
            Map<String, Object> map = new HashMap<>();
            map.put("type", ruleType.getType());
            map.put("name", ruleType.getName());
            map.put("sourceRole", ruleType.getSourceRole().getRole());
            map.put("targetRole", ruleType.getTargetRole().getRole());
            map.put("defaultLevel", ruleType.getDefaultLevel().getLevel());
            map.put("defaultLevelName", ruleType.getDefaultLevel().getName());
            map.put("suggestion", ruleType.getDefaultLevel().getSuggestion());
            list.add(map);
        }
        return success(list);
    }

}
