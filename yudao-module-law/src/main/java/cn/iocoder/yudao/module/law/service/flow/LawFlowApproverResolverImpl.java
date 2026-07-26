package cn.iocoder.yudao.module.law.service.flow;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowInstanceDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowNodeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealDO;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseMapper;
import cn.iocoder.yudao.module.law.dal.mysql.office.LawOfficeMapper;
import cn.iocoder.yudao.module.law.dal.mysql.seal.LawSealMapper;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowApproverTypeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawOfficeContextHolder;
import cn.iocoder.yudao.module.system.api.dept.DeptApi;
import cn.iocoder.yudao.module.system.api.dept.dto.DeptRespDTO;
import cn.iocoder.yudao.module.system.api.permission.PermissionApi;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;

/**
 * 审批人解析器实现类
 *
 * @author 芋道源码
 */
@Component
@Slf4j
public class LawFlowApproverResolverImpl implements LawFlowApproverResolver {

    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    private DeptApi deptApi;
    @Resource
    private PermissionApi permissionApi;

    @Resource
    private LawOfficeMapper officeMapper;
    @Resource
    private LawSealMapper sealMapper;
    @Resource
    private LawCaseMapper caseMapper;

    @Override
    public List<Long> resolve(LawFlowNodeDO node, LawFlowInstanceDO instance, List<Long> selected) {
        LawFlowApproverTypeEnum approverType = LawFlowApproverTypeEnum.valueOfType(node.getApproverType());
        if (approverType == null) {
            log.error("[resolve][节点({}) 审批人类型({}) 不合法]", node.getId(), node.getApproverType());
            return Collections.emptyList();
        }
        List<Long> userIds;
        switch (approverType) {
            case USER:
                userIds = node.getApproverIds();
                break;
            case ROLE:
                userIds = resolveByRole(node.getApproverIds());
                break;
            case POST:
                userIds = resolveByPost(node.getApproverIds());
                break;
            case DEPT_LEADER:
                userIds = resolveDeptLeader(instance.getStartDeptId());
                break;
            case OFFICE_LEADER:
                userIds = resolveOfficeLeader(instance.getOfficeId());
                break;
            case HEAD_OFFICE_LEADER:
                userIds = resolveHeadOfficeLeader();
                break;
            case START_USER_SELECT:
                userIds = selected;
                break;
            case START_USER:
                userIds = Collections.singletonList(instance.getStartUserId());
                break;
            case CASE_LEADER:
                userIds = resolveCaseLeader(instance);
                break;
            case SEAL_KEEPER:
                userIds = resolveSealKeeper(instance);
                break;
            default:
                userIds = Collections.emptyList();
        }
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyList();
        }
        // 去重，并过滤掉空值，保持配置顺序（依次审批时顺序有意义）
        LinkedHashSet<Long> result = new LinkedHashSet<>();
        userIds.forEach(userId -> {
            if (userId != null) {
                result.add(userId);
            }
        });
        return new ArrayList<>(result);
    }

    private List<Long> resolveByRole(List<Long> roleIds) {
        if (CollUtil.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        Set<Long> userIds = permissionApi.getUserRoleIdListByRoleIds(roleIds);
        return CollUtil.isEmpty(userIds) ? Collections.emptyList() : new ArrayList<>(userIds);
    }

    private List<Long> resolveByPost(List<Long> postIds) {
        if (CollUtil.isEmpty(postIds)) {
            return Collections.emptyList();
        }
        List<AdminUserRespDTO> users = adminUserApi.getUserListByPostIds(postIds);
        return convertList(users, AdminUserRespDTO::getId);
    }

    private List<Long> resolveDeptLeader(Long deptId) {
        if (deptId == null) {
            return Collections.emptyList();
        }
        DeptRespDTO dept = deptApi.getDept(deptId);
        if (dept == null || dept.getLeaderUserId() == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(dept.getLeaderUserId());
    }

    /**
     * 解析分所主任。分所未设置主任时，逐级向上查找，最终回退到总所主任。
     */
    private List<Long> resolveOfficeLeader(Long officeId) {
        if (officeId == null) {
            return Collections.emptyList();
        }
        // 分所树的查询需要突破分所隔离，否则分所用户查不到上级分所
        return LawOfficeContextHolder.executeIgnore(() -> {
            Long currentId = officeId;
            int depth = 0;
            while (currentId != null && !LawOfficeDO.PARENT_ID_ROOT.equals(currentId) && depth++ < 16) {
                LawOfficeDO office = officeMapper.selectById(currentId);
                if (office == null) {
                    break;
                }
                if (office.getLeaderUserId() != null) {
                    return Collections.singletonList(office.getLeaderUserId());
                }
                currentId = office.getParentId();
            }
            return Collections.<Long>emptyList();
        });
    }

    private List<Long> resolveHeadOfficeLeader() {
        return LawOfficeContextHolder.executeIgnore(() -> {
            LawOfficeDO head = officeMapper.selectHeadOffice();
            if (head == null || head.getLeaderUserId() == null) {
                return Collections.<Long>emptyList();
            }
            return Collections.singletonList(head.getLeaderUserId());
        });
    }

    /**
     * 解析案件主办律师。适用于卷宗借阅、案件相关审批。
     */
    private List<Long> resolveCaseLeader(LawFlowInstanceDO instance) {
        Long caseId = getVariableAsLong(instance, "caseId");
        if (caseId == null) {
            return Collections.emptyList();
        }
        LawCaseDO caseDO = LawOfficeContextHolder.executeIgnore(() -> caseMapper.selectById(caseId));
        if (caseDO == null || caseDO.getLeaderUserId() == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(caseDO.getLeaderUserId());
    }

    /**
     * 解析印章保管人。用章申请的最后一环通常由保管人确认并执行用印。
     */
    private List<Long> resolveSealKeeper(LawFlowInstanceDO instance) {
        Long sealId = getVariableAsLong(instance, "sealId");
        if (sealId == null) {
            return Collections.emptyList();
        }
        LawSealDO seal = LawOfficeContextHolder.executeIgnore(() -> sealMapper.selectById(sealId));
        if (seal == null) {
            return Collections.emptyList();
        }
        List<Long> userIds = new ArrayList<>();
        if (seal.getKeeperUserId() != null) {
            userIds.add(seal.getKeeperUserId());
        }
        if (seal.getBackupKeeperUserId() != null) {
            userIds.add(seal.getBackupKeeperUserId());
        }
        return userIds;
    }

    private Long getVariableAsLong(LawFlowInstanceDO instance, String key) {
        Object value = LawFlowVariableUtils.getVariable(instance.getVariables(), key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
