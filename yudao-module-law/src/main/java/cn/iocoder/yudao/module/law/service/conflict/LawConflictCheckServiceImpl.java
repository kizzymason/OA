package cn.iocoder.yudao.module.law.service.conflict;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.party.LawCasePartySaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.LawConflictCheckAuditReqVO;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.LawConflictCheckPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.LawConflictCheckSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckItemDO;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCasePartyMapper;
import cn.iocoder.yudao.module.law.dal.mysql.conflict.LawConflictCheckItemMapper;
import cn.iocoder.yudao.module.law.dal.mysql.conflict.LawConflictCheckMapper;
import cn.iocoder.yudao.module.law.dal.redis.no.LawNoRedisDAO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictLevelEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawConflictResultEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.service.flow.LawFlowService;
import cn.iocoder.yudao.module.law.service.flow.bo.LawFlowStartReqBO;
import cn.iocoder.yudao.module.law.service.flow.handler.LawFlowBizHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 利益冲突审查 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawConflictCheckServiceImpl implements LawConflictCheckService, LawFlowBizHandler {

    /**
     * 人工复核结果：确认冲突
     */
    private static final Integer REVIEW_CONFIRMED = 1;

    @Resource
    private LawConflictCheckMapper conflictCheckMapper;
    @Resource
    private LawConflictCheckItemMapper conflictCheckItemMapper;
    @Resource
    private LawCasePartyMapper casePartyMapper;

    @Resource
    private LawConflictEngine conflictEngine;
    @Resource
    private LawFlowService flowService;
    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    private LawNoRedisDAO noRedisDAO;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConflictCheck(LawConflictCheckSaveReqVO createReqVO, Long userId) {
        if (CollUtil.isEmpty(createReqVO.getParties())) {
            throw exception(CONFLICT_CHECK_PARTY_EMPTY);
        }
        // 1. 创建审查单
        LawConflictCheckDO check = BeanUtils.toBean(createReqVO, LawConflictCheckDO.class);
        check.setCheckNo(noRedisDAO.generate(LawNoRedisDAO.CONFLICT_CHECK_NO_PREFIX));
        check.setApplyUserId(userId);
        check.setApplyTime(LocalDateTime.now());
        check.setStatus(LawAuditStatusEnum.DRAFT.getStatus());
        check.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        conflictCheckMapper.insert(check);

        // 2. 保存当事人
        savePartyList(check.getId(), check.getOfficeId(), createReqVO.getParties());

        // 3. 立即执行利冲检索
        doCheck(check);
        return check.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConflictCheck(LawConflictCheckSaveReqVO updateReqVO) {
        LawConflictCheckDO check = validateConflictCheckExists(updateReqVO.getId());
        if (!LawAuditStatusEnum.isDraft(check.getStatus())) {
            throw exception(CONFLICT_CHECK_NOT_DRAFT);
        }
        conflictCheckMapper.updateById(BeanUtils.toBean(updateReqVO, LawConflictCheckDO.class));
        // 重建当事人后重新检索
        casePartyMapper.deleteByConflictCheckId(updateReqVO.getId());
        savePartyList(updateReqVO.getId(), check.getOfficeId(), updateReqVO.getParties());
        doCheck(conflictCheckMapper.selectById(updateReqVO.getId()));
    }

    /**
     * 保存当事人，并预先计算归一化名称（利冲检索的匹配键）
     */
    private void savePartyList(Long checkId, Long officeId, List<LawCasePartySaveReqVO> partyVOList) {
        List<LawCasePartyDO> parties = convertList(partyVOList, partyVO -> {
            LawCasePartyDO party = BeanUtils.toBean(partyVO, LawCasePartyDO.class);
            party.setId(null);
            party.setConflictCheckId(checkId);
            party.setOfficeId(officeId);
            party.setNameNormalized(LawNameNormalizer.normalizeParty(party));
            return party;
        });
        casePartyMapper.insertBatch(parties);
    }

    @Override
    public Integer recheckConflict(Long id) {
        LawConflictCheckDO check = validateConflictCheckExists(id);
        doCheck(check);
        return conflictCheckMapper.selectById(id).getRiskLevel();
    }

    /**
     * 执行检索并回写结果
     */
    private void doCheck(LawConflictCheckDO check) {
        List<LawCasePartyDO> parties = casePartyMapper.selectListByConflictCheckId(check.getId());
        if (CollUtil.isEmpty(parties)) {
            throw exception(CONFLICT_CHECK_PARTY_EMPTY);
        }
        LawConflictEngine.LawConflictResult result = conflictEngine.check(
                check.getId(), parties, check.getCourtCaseNo());

        // 重建命中明细
        conflictCheckItemMapper.deleteByCheckId(check.getId());
        if (CollUtil.isNotEmpty(result.getItems())) {
            conflictCheckItemMapper.insertBatch(result.getItems());
        }
        // 无冲突时直接给出"通过"的初判结论，有冲突则待人工裁定
        Integer checkResult = null;
        if (LawConflictLevelEnum.NONE.getLevel().equals(result.getRiskLevel())) {
            checkResult = LawConflictResultEnum.PASS.getResult();
        } else if (LawConflictLevelEnum.isProhibited(result.getRiskLevel())) {
            checkResult = LawConflictResultEnum.PROHIBITED.getResult();
        }
        conflictCheckMapper.updateById(new LawConflictCheckDO().setId(check.getId())
                .setRiskLevel(result.getRiskLevel())
                .setHitCount(result.getItems().size())
                .setScanCount(result.getScanCount())
                .setCheckCost(result.getCost())
                .setCheckTime(LocalDateTime.now())
                .setCheckResult(checkResult));
    }

    @Override
    public void deleteConflictCheck(Long id) {
        LawConflictCheckDO check = validateConflictCheckExists(id);
        if (!LawAuditStatusEnum.isDraft(check.getStatus())) {
            throw exception(CONFLICT_CHECK_NOT_DRAFT);
        }
        conflictCheckMapper.deleteById(id);
        conflictCheckItemMapper.deleteByCheckId(id);
        casePartyMapper.deleteByConflictCheckId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitConflictCheck(Long id, Long userId) {
        LawConflictCheckDO check = validateConflictCheckExists(id);
        if (!LawAuditStatusEnum.isDraft(check.getStatus())) {
            throw exception(CONFLICT_CHECK_NOT_DRAFT);
        }
        // 禁止级冲突直接拦截：依据律师执业规范不得承办，不允许通过审批豁免
        if (LawConflictLevelEnum.isProhibited(check.getRiskLevel()) && hasBlockingItem(id)) {
            throw exception(CONFLICT_CHECK_PROHIBITED);
        }
        // 发起审批。风险等级作为流程变量，可用于配置"高风险需总所主任审批"的条件路由
        Map<String, Object> variables = new HashMap<>();
        variables.put("riskLevel", check.getRiskLevel());
        variables.put("hitCount", check.getHitCount());
        variables.put("caseType", check.getCaseType());
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.CONFLICT_CHECK.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("利冲审查：{}（{}）", check.getCaseName(),
                        LawConflictLevelEnum.valueOfLevel(check.getRiskLevel()).getName()))
                .setAmount(check.getTargetAmount())
                .setStartUserId(userId)
                .setVariables(variables));
        conflictCheckMapper.updateById(new LawConflictCheckDO().setId(id)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus())
                .setFlowInstanceId(instanceId));
    }

    /**
     * 是否存在未被人工排除的禁止级命中
     */
    private boolean hasBlockingItem(Long checkId) {
        List<LawConflictCheckItemDO> items = conflictCheckItemMapper.selectListByCheckId(checkId);
        return items.stream().anyMatch(item ->
                LawConflictLevelEnum.isProhibited(item.getRiskLevel())
                        && (item.getReviewResult() == null || REVIEW_CONFIRMED.equals(item.getReviewResult())));
    }

    @Override
    public void auditConflictCheck(LawConflictCheckAuditReqVO reqVO) {
        validateConflictCheckExists(reqVO.getId());
        conflictCheckMapper.updateById(new LawConflictCheckDO().setId(reqVO.getId())
                .setCheckResult(reqVO.getCheckResult())
                .setConclusion(reqVO.getConclusion())
                .setIsolationMeasure(reqVO.getIsolationMeasure())
                .setConsentFileUrl(reqVO.getConsentFileUrl()));
    }

    @Override
    public void updateConflictCheckStatus(Long id, Integer status, String reason) {
        LawConflictCheckDO check = conflictCheckMapper.selectById(id);
        if (check == null) {
            log.error("[updateConflictCheckStatus][利冲审查单({}) 不存在]", id);
            return;
        }
        LawConflictCheckDO update = new LawConflictCheckDO().setId(id).setStatus(status);
        // 审批通过但未填结论时，按风险等级给出默认结论
        if (LawAuditStatusEnum.isApprove(status) && check.getCheckResult() == null) {
            update.setCheckResult(LawConflictLevelEnum.NONE.getLevel().equals(check.getRiskLevel())
                    ? LawConflictResultEnum.PASS.getResult()
                    : LawConflictResultEnum.PASS_WITH_CONDITION.getResult());
        }
        if (LawAuditStatusEnum.REJECT.getStatus().equals(status)) {
            update.setCheckResult(LawConflictResultEnum.REJECT.getResult()).setConclusion(reason);
        }
        conflictCheckMapper.updateById(update);
    }

    private LawConflictCheckDO validateConflictCheckExists(Long id) {
        LawConflictCheckDO check = conflictCheckMapper.selectById(id);
        if (check == null) {
            throw exception(CONFLICT_CHECK_NOT_EXISTS);
        }
        return check;
    }

    @Override
    public LawConflictCheckDO getConflictCheck(Long id) {
        return conflictCheckMapper.selectById(id);
    }

    @Override
    public PageResult<LawConflictCheckDO> getConflictCheckPage(LawConflictCheckPageReqVO pageReqVO) {
        return conflictCheckMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawCasePartyDO> getPartyListByCheckId(Long checkId) {
        return casePartyMapper.selectListByConflictCheckId(checkId);
    }

    @Override
    public List<LawConflictCheckItemDO> getItemListByCheckId(Long checkId) {
        return conflictCheckItemMapper.selectListByCheckId(checkId);
    }

    @Override
    public void reviewConflictItem(Long itemId, Integer reviewResult, String remark, Long userId) {
        conflictCheckItemMapper.updateById(new LawConflictCheckItemDO().setId(itemId)
                .setReviewResult(reviewResult).setReviewRemark(remark).setReviewUserId(userId));
    }

    // ==================== 审批回调 ====================

    @Override
    public Integer getBizType() {
        return LawFlowBizTypeEnum.CONFLICT_CHECK.getType();
    }

    @Override
    public void onFlowFinish(Long bizId, Integer status, String reason) {
        updateConflictCheckStatus(bizId, status, reason);
    }

}
