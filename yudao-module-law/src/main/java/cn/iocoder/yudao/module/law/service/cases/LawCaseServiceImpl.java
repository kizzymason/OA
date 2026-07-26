package cn.iocoder.yudao.module.law.service.cases;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCaseCloseReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCasePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCaseSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.member.LawCaseMemberSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.party.LawCasePartySaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseMemberDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseProgressDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.dal.mysql.cases.*;
import cn.iocoder.yudao.module.law.dal.redis.no.LawNoRedisDAO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseMemberRoleEnum;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseStatusEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictResultEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawPartyRoleEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScope;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.service.conflict.LawConflictCheckService;
import cn.iocoder.yudao.module.law.service.conflict.LawNameNormalizer;
import cn.iocoder.yudao.module.law.service.flow.LawFlowService;
import cn.iocoder.yudao.module.law.service.flow.bo.LawFlowStartReqBO;
import cn.iocoder.yudao.module.law.service.flow.handler.LawFlowBizHandler;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 案件 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawCaseServiceImpl implements LawCaseService, LawFlowBizHandler {

    /**
     * 进展类型：系统事件
     */
    private static final Integer PROGRESS_TYPE_SYSTEM = 3;

    @Resource
    private LawCaseMapper caseMapper;
    @Resource
    private LawCasePartyMapper casePartyMapper;
    @Resource
    private LawCaseMemberMapper caseMemberMapper;
    @Resource
    private LawCaseProgressMapper caseProgressMapper;
    @Resource
    private LawCaseTaskMapper caseTaskMapper;
    @Resource
    private LawCaseScheduleMapper caseScheduleMapper;

    @Resource
    private LawOfficeService officeService;
    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    private LawNoRedisDAO noRedisDAO;
    @Resource
    @Lazy
    private LawFlowService flowService;
    @Resource
    @Lazy
    private LawConflictCheckService conflictCheckService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCase(LawCaseSaveReqVO createReqVO, Long userId) {
        Long officeId = dataScopeProvider.getLoginUserOfficeId();
        // 1. 校验利冲审查已通过。这是律所执业合规的硬性前置，不允许绕过
        validateConflictCheck(createReqVO.getConflictCheckId());

        // 2. 生成案件流水号：分所编码-年度-流水，便于跨分所识别案件归属
        LawOfficeDO office = officeService.getOffice(officeId);
        String officeCode = office != null && StrUtil.isNotBlank(office.getCode())
                ? office.getCode() : "LAW";

        LawCaseDO caseDO = BeanUtils.toBean(createReqVO, LawCaseDO.class);
        caseDO.setCaseNo(noRedisDAO.generateCaseNo(officeCode));
        caseDO.setStatus(LawCaseStatusEnum.DRAFT.getStatus());
        caseDO.setReceivedAmount(BigDecimal.ZERO);
        caseDO.setOfficeId(officeId);
        caseDO.setLastProgressTime(LocalDateTime.now());
        if (createReqVO.getConflictCheckId() != null) {
            caseDO.setConflictResult(LawConflictResultEnum.PASS.getResult());
        }
        caseMapper.insert(caseDO);

        // 3. 保存当事人。若来源于利冲审查单，则把审查阶段录入的当事人挂到案件上，避免重复录入
        saveParties(caseDO, createReqVO);

        // 4. 保存办案团队，主办律师自动入组
        saveMembers(caseDO.getId(), createReqVO.getMembers(), createReqVO.getLeaderUserId());

        // 5. 记录一条系统进展
        saveSystemProgress(caseDO.getId(), userId, "案件登记", "案件已登记，等待提交立案审批");

        // 6. 回写利冲审查单的案件编号
        if (createReqVO.getConflictCheckId() != null) {
            conflictCheckService.getConflictCheck(createReqVO.getConflictCheckId());
        }
        return caseDO.getId();
    }

    /**
     * 校验利冲审查单：必须存在、审批通过且结论为通过
     */
    private void validateConflictCheck(Long conflictCheckId) {
        if (conflictCheckId == null) {
            throw exception(CASE_CONFLICT_NOT_SUBMIT);
        }
        LawConflictCheckDO check = conflictCheckService.getConflictCheck(conflictCheckId);
        if (check == null) {
            throw exception(CONFLICT_CHECK_NOT_EXISTS);
        }
        if (!LawAuditStatusEnum.isApprove(check.getStatus())
                || !LawConflictResultEnum.isPass(check.getCheckResult())) {
            throw exception(CASE_CONFLICT_NOT_PASS);
        }
    }

    private void saveParties(LawCaseDO caseDO, LawCaseSaveReqVO reqVO) {
        // 优先使用利冲审查单中已录入的当事人
        if (reqVO.getConflictCheckId() != null) {
            List<LawCasePartyDO> parties = casePartyMapper.selectListByConflictCheckId(reqVO.getConflictCheckId());
            if (CollUtil.isNotEmpty(parties)) {
                List<LawCasePartyDO> updates = convertList(parties, party ->
                        new LawCasePartyDO().setId(party.getId()).setCaseId(caseDO.getId())
                                .setOfficeId(caseDO.getOfficeId()));
                casePartyMapper.updateBatch(updates);
                return;
            }
        }
        if (CollUtil.isEmpty(reqVO.getParties())) {
            throw exception(CASE_PARTY_EMPTY);
        }
        casePartyMapper.insertBatch(buildParties(caseDO, reqVO.getParties()));
    }

    private List<LawCasePartyDO> buildParties(LawCaseDO caseDO, List<LawCasePartySaveReqVO> partyVOList) {
        boolean hasOurs = partyVOList.stream()
                .anyMatch(party -> LawPartyRoleEnum.isOurs(party.getPartyRole()));
        if (!hasOurs) {
            throw exception(CASE_PARTY_EMPTY);
        }
        return convertList(partyVOList, partyVO -> {
            LawCasePartyDO party = BeanUtils.toBean(partyVO, LawCasePartyDO.class);
            party.setId(null);
            party.setCaseId(caseDO.getId());
            party.setOfficeId(caseDO.getOfficeId());
            party.setNameNormalized(LawNameNormalizer.normalizeParty(party));
            return party;
        });
    }

    /**
     * 保存团队成员，并确保主办律师在团队中
     */
    private void saveMembers(Long caseId, List<LawCaseMemberSaveReqVO> memberVOList, Long leaderUserId) {
        List<LawCaseMemberDO> members = new ArrayList<>();
        Set<Long> userIds = new HashSet<>();
        if (CollUtil.isNotEmpty(memberVOList)) {
            for (LawCaseMemberSaveReqVO memberVO : memberVOList) {
                if (!userIds.add(memberVO.getUserId())) {
                    continue; // 去重
                }
                LawCaseMemberDO member = BeanUtils.toBean(memberVO, LawCaseMemberDO.class);
                member.setId(null);
                member.setCaseId(caseId);
                member.setWorkHours(BigDecimal.ZERO);
                members.add(member);
            }
        }
        // 主办律师自动加入团队
        if (leaderUserId != null && !userIds.contains(leaderUserId)) {
            members.add(new LawCaseMemberDO().setCaseId(caseId).setUserId(leaderUserId)
                    .setMemberRole(LawCaseMemberRoleEnum.LEADER.getRole())
                    .setWritePermission(Boolean.TRUE).setWorkHours(BigDecimal.ZERO));
        }
        if (CollUtil.isNotEmpty(members)) {
            caseMemberMapper.insertBatch(members);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCase(LawCaseSaveReqVO updateReqVO) {
        LawCaseDO caseDO = validateCaseExists(updateReqVO.getId());
        // 已归档的案件不允许修改
        if (ObjUtil.equal(caseDO.getStatus(), LawCaseStatusEnum.ARCHIVED.getStatus())) {
            throw exception(CASE_STATUS_NOT_DRAFT);
        }
        LawCaseDO update = BeanUtils.toBean(updateReqVO, LawCaseDO.class);
        update.setCaseNo(null); // 案件流水号不允许修改
        caseMapper.updateById(update);
        // 重建当事人
        if (CollUtil.isNotEmpty(updateReqVO.getParties())) {
            casePartyMapper.deleteByCaseId(updateReqVO.getId());
            caseDO.setOfficeId(caseDO.getOfficeId());
            casePartyMapper.insertBatch(buildParties(caseDO, updateReqVO.getParties()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCase(Long id) {
        LawCaseDO caseDO = validateCaseExists(id);
        // 只有草稿状态可删除，已立案的案件须走结案/终止流程，保证档案完整
        if (!LawCaseStatusEnum.isDraft(caseDO.getStatus())) {
            throw exception(CASE_STATUS_NOT_DRAFT);
        }
        caseMapper.deleteById(id);
        casePartyMapper.deleteByCaseId(id);
        caseMemberMapper.deleteByCaseId(id);
        caseProgressMapper.deleteByCaseId(id);
        caseTaskMapper.deleteByCaseId(id);
        caseScheduleMapper.deleteByCaseId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitCase(Long id, Long userId) {
        LawCaseDO caseDO = validateCaseExists(id);
        if (!LawCaseStatusEnum.isDraft(caseDO.getStatus())) {
            throw exception(CASE_STATUS_NOT_DRAFT);
        }
        Map<String, Object> variables = new HashMap<>();
        variables.put("caseId", id);
        variables.put("caseType", caseDO.getCaseType());
        variables.put("chargeType", caseDO.getChargeType());
        variables.put("important", Boolean.TRUE.equals(caseDO.getImportant()));
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.CASE_FILING.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("立案申请：{}", caseDO.getName()))
                .setAmount(caseDO.getContractAmount())
                .setStartUserId(userId)
                .setVariables(variables));
        caseMapper.updateById(new LawCaseDO().setId(id)
                .setStatus(LawCaseStatusEnum.FILING.getStatus()).setFlowInstanceId(instanceId));
        saveSystemProgress(id, userId, "提交立案", "已提交立案审批");
    }

    @Override
    public void updateCaseStatusByFlow(Long id, Integer auditStatus, String reason) {
        LawCaseDO caseDO = caseMapper.selectById(id);
        if (caseDO == null) {
            log.error("[updateCaseStatusByFlow][案件({}) 不存在]", id);
            return;
        }
        if (LawAuditStatusEnum.isApprove(auditStatus)) {
            caseMapper.updateById(new LawCaseDO().setId(id)
                    .setStatus(LawCaseStatusEnum.PROCESSING.getStatus())
                    .setFilingDate(LocalDate.now()));
            saveSystemProgress(id, null, "立案通过", "立案审批通过，案件转入办理中");
            return;
        }
        // 驳回或撤销，回到草稿状态，允许修改后重新提交
        caseMapper.updateById(new LawCaseDO().setId(id).setStatus(LawCaseStatusEnum.DRAFT.getStatus()));
        saveSystemProgress(id, null, "立案未通过", StrUtil.blankToDefault(reason, "立案审批未通过"));
    }

    @Override
    public void closeCase(LawCaseCloseReqVO reqVO) {
        LawCaseDO caseDO = validateCaseExists(reqVO.getId());
        if (!LawCaseStatusEnum.isRunning(caseDO.getStatus())) {
            throw exception(CASE_STATUS_NOT_ALLOW_CLOSE);
        }
        caseMapper.updateById(new LawCaseDO().setId(reqVO.getId())
                .setStatus(LawCaseStatusEnum.CLOSED.getStatus())
                .setCloseDate(reqVO.getCloseDate())
                .setCloseType(reqVO.getCloseType())
                .setCloseResult(reqVO.getCloseResult()));
        saveSystemProgress(reqVO.getId(), null, "结案",
                StrUtil.format("案件已结案，结案方式：{}", reqVO.getCloseType()));
    }

    @Override
    public void archiveCase(Long id, String archiveNo) {
        LawCaseDO caseDO = validateCaseExists(id);
        if (!LawCaseStatusEnum.isClosed(caseDO.getStatus())) {
            throw exception(CASE_STATUS_NOT_ALLOW_ARCHIVE);
        }
        caseMapper.updateById(new LawCaseDO().setId(id)
                .setStatus(LawCaseStatusEnum.ARCHIVED.getStatus())
                .setArchiveNo(archiveNo)
                .setArchiveTime(LocalDateTime.now()));
        saveSystemProgress(id, null, "归档", StrUtil.format("案件已归档，归档号：{}", archiveNo));
    }

    @Override
    public void updateCaseStatus(Long id, Integer status) {
        validateCaseExists(id);
        caseMapper.updateById(new LawCaseDO().setId(id).setStatus(status));
    }

    private void saveSystemProgress(Long caseId, Long userId, String node, String content) {
        caseProgressMapper.insert(new LawCaseProgressDO()
                .setCaseId(caseId).setProgressType(PROGRESS_TYPE_SYSTEM)
                .setNode(node).setContent(content)
                .setHappenTime(LocalDateTime.now()).setUserId(userId)
                .setClientVisible(Boolean.FALSE));
        caseMapper.updateById(new LawCaseDO().setId(caseId).setLastProgressTime(LocalDateTime.now()));
    }

    private LawCaseDO validateCaseExists(Long id) {
        LawCaseDO caseDO = caseMapper.selectById(id);
        if (caseDO == null) {
            throw exception(CASE_NOT_EXISTS);
        }
        return caseDO;
    }

    @Override
    public LawCaseDO getCase(Long id) {
        return caseMapper.selectById(id);
    }

    @Override
    public PageResult<LawCaseDO> getCasePage(LawCasePageReqVO pageReqVO, Long userId) {
        // 场景：我参与的案件，先按团队成员关系筛出案件编号
        if (ObjUtil.equal(pageReqVO.getScene(), LawCasePageReqVO.SCENE_JOIN)) {
            List<LawCaseMemberDO> members = caseMemberMapper.selectListByUserId(userId);
            List<Long> caseIds = convertList(members, LawCaseMemberDO::getCaseId);
            pageReqVO.setCaseIds(CollUtil.isEmpty(caseIds)
                    ? Collections.singletonList(-1L) : caseIds);
        } else if (ObjUtil.equal(pageReqVO.getScene(), LawCasePageReqVO.SCENE_MINE)) {
            pageReqVO.setLeaderUserId(userId);
        }
        return caseMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawCaseDO> getCaseList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return caseMapper.selectListByIds(ids);
    }

    @Override
    public Map<Long, LawCaseDO> getCaseMap(Collection<Long> ids) {
        return convertMap(getCaseList(ids), LawCaseDO::getId);
    }

    @Override
    public List<LawCasePartyDO> getPartyListByCaseId(Long caseId) {
        return casePartyMapper.selectListByCaseId(caseId);
    }

    // ==================== 办案团队 ====================

    @Override
    public List<LawCaseMemberDO> getMemberListByCaseId(Long caseId) {
        return caseMemberMapper.selectListByCaseId(caseId);
    }

    @Override
    public Long createCaseMember(LawCaseMemberSaveReqVO reqVO) {
        validateCaseExists(reqVO.getCaseId());
        if (caseMemberMapper.selectByCaseIdAndUserId(reqVO.getCaseId(), reqVO.getUserId()) != null) {
            throw exception(CASE_MEMBER_DUPLICATE);
        }
        LawCaseMemberDO member = BeanUtils.toBean(reqVO, LawCaseMemberDO.class);
        member.setWorkHours(BigDecimal.ZERO);
        caseMemberMapper.insert(member);
        return member.getId();
    }

    @Override
    public void updateCaseMember(LawCaseMemberSaveReqVO reqVO) {
        validateCaseMemberExists(reqVO.getId());
        caseMemberMapper.updateById(BeanUtils.toBean(reqVO, LawCaseMemberDO.class));
    }

    @Override
    public void deleteCaseMember(Long id) {
        LawCaseMemberDO member = validateCaseMemberExists(id);
        // 主办律师不允许移出团队，否则案件将失去负责人
        if (LawCaseMemberRoleEnum.isLeader(member.getMemberRole())) {
            throw exception(CASE_MEMBER_LEADER_CANNOT_DELETE);
        }
        caseMemberMapper.deleteById(id);
    }

    private LawCaseMemberDO validateCaseMemberExists(Long id) {
        LawCaseMemberDO member = caseMemberMapper.selectById(id);
        if (member == null) {
            throw exception(CASE_MEMBER_NOT_EXISTS);
        }
        return member;
    }

    @Override
    public void validateCasePermission(Long caseId, Long userId, boolean write) {
        LawCaseDO caseDO = validateCaseExists(caseId);
        // 主办律师拥有全部权限
        if (ObjUtil.equal(caseDO.getLeaderUserId(), userId)) {
            return;
        }
        // 拥有全所数据范围的管理者（主任、管委会）可查看所有案件
        LawDataScope dataScope = dataScopeProvider.getDataScope(userId);
        if (dataScope != null && Boolean.TRUE.equals(dataScope.getAll()) && !write) {
            return;
        }
        // 团队成员按授权判断
        LawCaseMemberDO member = caseMemberMapper.selectByCaseIdAndUserId(caseId, userId);
        if (member == null) {
            throw exception(CASE_NO_PERMISSION);
        }
        if (write && !Boolean.TRUE.equals(member.getWritePermission())) {
            throw exception(CASE_NO_PERMISSION);
        }
    }

    @Override
    public void addReceivedAmount(Long caseId, BigDecimal amount) {
        LawCaseDO caseDO = caseMapper.selectById(caseId);
        if (caseDO == null || amount == null) {
            return;
        }
        BigDecimal received = ObjUtil.defaultIfNull(caseDO.getReceivedAmount(), BigDecimal.ZERO);
        caseMapper.updateById(new LawCaseDO().setId(caseId).setReceivedAmount(received.add(amount)));
    }

    // ==================== 审批回调 ====================

    @Override
    public Integer getBizType() {
        return LawFlowBizTypeEnum.CASE_FILING.getType();
    }

    @Override
    public void onFlowFinish(Long bizId, Integer status, String reason) {
        updateCaseStatusByFlow(bizId, status, reason);
    }

}
