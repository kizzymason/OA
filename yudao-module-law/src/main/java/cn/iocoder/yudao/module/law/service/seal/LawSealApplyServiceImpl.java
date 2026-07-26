package cn.iocoder.yudao.module.law.service.seal;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealApplyPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealApplySaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealStampReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealApplyDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealApplyFileDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealUsageDO;
import cn.iocoder.yudao.module.law.dal.mysql.seal.LawSealApplyFileMapper;
import cn.iocoder.yudao.module.law.dal.mysql.seal.LawSealApplyMapper;
import cn.iocoder.yudao.module.law.dal.mysql.seal.LawSealMapper;
import cn.iocoder.yudao.module.law.dal.mysql.seal.LawSealUsageMapper;
import cn.iocoder.yudao.module.law.dal.redis.no.LawNoRedisDAO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum;
import cn.iocoder.yudao.module.law.enums.seal.LawSealUseTypeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.service.flow.LawFlowService;
import cn.iocoder.yudao.module.law.service.flow.bo.LawFlowStartReqBO;
import cn.iocoder.yudao.module.law.service.flow.handler.LawFlowBizHandler;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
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
 * 用章申请 Service 实现类
 *
 * <h3>用章全链路</h3>
 * 申请（选印章、上传待盖章文件、标注盖章位置）→ 多级审批（可按印章类型/是否外带配置不同流程）
 * → 保管人执行用印（现场用印拍照留痕 / 在线电子盖章生成带防伪码的文件）
 * → 外带印章归还确认 → 用印台账可追溯、可校验。
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawSealApplyServiceImpl implements LawSealApplyService, LawFlowBizHandler {

    /**
     * 用印状态：未用印
     */
    private static final Integer USE_STATUS_NONE = 0;
    /**
     * 用印状态：部分用印
     */
    private static final Integer USE_STATUS_PART = 1;
    /**
     * 用印状态：已完成
     */
    private static final Integer USE_STATUS_DONE = 2;

    @Resource
    private LawSealApplyMapper sealApplyMapper;
    @Resource
    private LawSealApplyFileMapper sealApplyFileMapper;
    @Resource
    private LawSealUsageMapper sealUsageMapper;
    @Resource
    private LawSealMapper sealMapper;

    @Resource
    private LawNoRedisDAO noRedisDAO;
    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    private AdminUserApi adminUserApi;
    @Resource
    @Lazy
    private LawFlowService flowService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSealApply(LawSealApplySaveReqVO createReqVO, Long userId) {
        LawSealDO seal = validateSealEnable(createReqVO.getSealId());
        AdminUserRespDTO user = adminUserApi.getUser(userId);

        LawSealApplyDO apply = BeanUtils.toBean(createReqVO, LawSealApplyDO.class);
        apply.setApplyNo(noRedisDAO.generate(LawNoRedisDAO.SEAL_APPLY_NO_PREFIX));
        apply.setSealName(seal.getName());
        apply.setApplyUserId(userId);
        apply.setApplyDeptId(user != null ? user.getDeptId() : null);
        apply.setApplyTime(LocalDateTime.now());
        apply.setStatus(LawAuditStatusEnum.DRAFT.getStatus());
        apply.setUseStatus(USE_STATUS_NONE);
        apply.setUsedTimes(0);
        apply.setApplyTimes(ObjUtil.defaultIfNull(createReqVO.getApplyTimes(), 1));
        apply.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        sealApplyMapper.insert(apply);

        saveFiles(apply.getId(), createReqVO);
        return apply.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSealApply(LawSealApplySaveReqVO updateReqVO) {
        LawSealApplyDO apply = validateSealApplyExists(updateReqVO.getId());
        if (!LawAuditStatusEnum.isDraft(apply.getStatus())) {
            throw exception(SEAL_APPLY_NOT_DRAFT);
        }
        LawSealDO seal = validateSealEnable(updateReqVO.getSealId());
        LawSealApplyDO update = BeanUtils.toBean(updateReqVO, LawSealApplyDO.class);
        update.setSealName(seal.getName());
        sealApplyMapper.updateById(update);
        sealApplyFileMapper.deleteByApplyId(updateReqVO.getId());
        saveFiles(updateReqVO.getId(), updateReqVO);
    }

    private void saveFiles(Long applyId, LawSealApplySaveReqVO reqVO) {
        if (CollUtil.isEmpty(reqVO.getFiles())) {
            // 在线电子盖章必须有待盖章文件，现场用印可以只登记事项
            if (LawSealUseTypeEnum.isOnline(reqVO.getUseType())) {
                throw exception(SEAL_APPLY_FILE_EMPTY);
            }
            return;
        }
        List<LawSealApplyFileDO> files = convertList(reqVO.getFiles(), fileVO -> {
            LawSealApplyFileDO file = BeanUtils.toBean(fileVO, LawSealApplyFileDO.class);
            file.setId(null);
            file.setApplyId(applyId);
            file.setSealed(Boolean.FALSE);
            return file;
        });
        sealApplyFileMapper.insertBatch(files);
    }

    private LawSealDO validateSealEnable(Long sealId) {
        LawSealDO seal = sealMapper.selectById(sealId);
        if (seal == null) {
            throw exception(SEAL_NOT_EXISTS);
        }
        if (!CommonStatusEnum.ENABLE.getStatus().equals(seal.getStatus())) {
            throw exception(SEAL_NOT_ENABLE, seal.getName());
        }
        return seal;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSealApply(Long id) {
        LawSealApplyDO apply = validateSealApplyExists(id);
        if (!LawAuditStatusEnum.isDraft(apply.getStatus())) {
            throw exception(SEAL_APPLY_NOT_DRAFT);
        }
        sealApplyMapper.deleteById(id);
        sealApplyFileMapper.deleteByApplyId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitSealApply(Long id, Long userId) {
        LawSealApplyDO apply = validateSealApplyExists(id);
        if (!LawAuditStatusEnum.isDraft(apply.getStatus())) {
            throw exception(SEAL_APPLY_NOT_DRAFT);
        }
        LawSealDO seal = validateSealEnable(apply.getSealId());
        // 印章类型、是否外带作为流程变量：公章外带这类高风险场景可配置为必须主任审批
        Map<String, Object> variables = new HashMap<>();
        variables.put("sealId", apply.getSealId());
        variables.put("sealType", seal.getSealType());
        variables.put("useType", apply.getUseType());
        variables.put("takeOut", LawSealUseTypeEnum.isTakeOut(apply.getUseType()));
        variables.put("urgent", Boolean.TRUE.equals(apply.getUrgent()));
        variables.put("caseId", apply.getCaseId());
        Long instanceId = flowService.startFlow(new LawFlowStartReqBO()
                .setBizType(LawFlowBizTypeEnum.SEAL_APPLY.getType())
                .setBizId(id)
                .setBizTitle(StrUtil.format("用章申请：{}（{}）", apply.getFileName(), seal.getName()))
                .setStartUserId(userId)
                .setVariables(variables));
        sealApplyMapper.updateById(new LawSealApplyDO().setId(id)
                .setStatus(LawAuditStatusEnum.PROCESS.getStatus()).setFlowInstanceId(instanceId));
    }

    @Override
    public void updateSealApplyStatus(Long id, Integer status, String reason) {
        if (sealApplyMapper.selectById(id) == null) {
            log.error("[updateSealApplyStatus][用章申请({}) 不存在]", id);
            return;
        }
        sealApplyMapper.updateById(new LawSealApplyDO().setId(id).setStatus(status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long stamp(LawSealStampReqVO reqVO, Long userId) {
        LawSealApplyDO apply = validateSealApplyExists(reqVO.getApplyId());
        // 1. 必须审批通过才能用印
        if (!LawAuditStatusEnum.isApprove(apply.getStatus())) {
            throw exception(SEAL_APPLY_NOT_APPROVED);
        }
        // 2. 用章次数不得超过申请上限，防止"一次审批、反复用章"
        int usedTimes = ObjUtil.defaultIfNull(apply.getUsedTimes(), 0);
        int applyTimes = ObjUtil.defaultIfNull(apply.getApplyTimes(), 1);
        if (usedTimes >= applyTimes) {
            throw exception(SEAL_APPLY_TIMES_EXCEED, applyTimes);
        }
        // 3. 只有印章保管人（或备用保管人）才能执行用印
        LawSealDO seal = sealMapper.selectById(apply.getSealId());
        if (seal == null) {
            throw exception(SEAL_NOT_EXISTS);
        }
        if (!ObjUtil.equal(seal.getKeeperUserId(), userId)
                && !ObjUtil.equal(seal.getBackupKeeperUserId(), userId)) {
            throw exception(SEAL_KEEPER_ONLY);
        }

        // 4. 生成用印记录，含防伪校验码
        boolean takeOut = LawSealUseTypeEnum.isTakeOut(apply.getUseType());
        LawSealUsageDO usage = new LawSealUsageDO()
                .setApplyId(apply.getId())
                .setSealId(seal.getId())
                .setSealName(seal.getName())
                .setUseType(apply.getUseType())
                .setFileName(apply.getFileName())
                .setSealedFileUrl(reqVO.getSealedFileUrl())
                .setCopies(ObjUtil.defaultIfNull(reqVO.getCopies(), 1))
                .setUseTime(LocalDateTime.now())
                .setOperatorUserId(userId)
                .setApplyUserId(apply.getApplyUserId())
                .setSupervisorUserId(reqVO.getSupervisorUserId())
                .setVerifyCode(generateVerifyCode())
                .setPhotos(reqVO.getPhotos())
                .setNeedReturn(takeOut)
                .setRemark(reqVO.getRemark());
        usage.setOfficeId(apply.getOfficeId());
        sealUsageMapper.insert(usage);

        // 5. 回写盖章后的文件
        if (reqVO.getFileId() != null) {
            sealApplyFileMapper.updateById(new LawSealApplyFileDO().setId(reqVO.getFileId())
                    .setSealedUrl(reqVO.getSealedFileUrl()).setSealed(Boolean.TRUE));
        }

        // 6. 更新申请单的用印进度与印章的累计用印次数
        int newUsedTimes = usedTimes + 1;
        sealApplyMapper.updateById(new LawSealApplyDO().setId(apply.getId())
                .setUsedTimes(newUsedTimes)
                .setUseStatus(newUsedTimes >= applyTimes ? USE_STATUS_DONE : USE_STATUS_PART));
        sealMapper.updateById(new LawSealDO().setId(seal.getId())
                .setUseCount(ObjUtil.defaultIfNull(seal.getUseCount(), 0) + 1));
        return usage.getId();
    }

    /**
     * 生成防伪校验码
     *
     * 打印在盖章文件上，任何人可凭该码在系统中核验这份文件的用印真实性，
     * 有效对抗"私自加盖印章"与"伪造盖章文件"。
     */
    private String generateVerifyCode() {
        return StrUtil.upperFirst(IdUtil.fastSimpleUUID().substring(0, 16)).toUpperCase();
    }

    @Override
    public void returnSeal(Long usageId, Long userId) {
        LawSealUsageDO usage = sealUsageMapper.selectById(usageId);
        if (usage == null) {
            throw exception(SEAL_USAGE_NOT_EXISTS);
        }
        if (usage.getReturnTime() != null) {
            throw exception(SEAL_USAGE_ALREADY_RETURN);
        }
        sealUsageMapper.updateById(new LawSealUsageDO().setId(usageId)
                .setReturnTime(LocalDateTime.now()).setReturnConfirmUserId(userId));
    }

    @Override
    public LawSealUsageDO verifyByCode(String verifyCode) {
        LawSealUsageDO usage = sealUsageMapper.selectByVerifyCode(verifyCode);
        if (usage == null) {
            throw exception(SEAL_VERIFY_CODE_INVALID);
        }
        return usage;
    }

    private LawSealApplyDO validateSealApplyExists(Long id) {
        LawSealApplyDO apply = sealApplyMapper.selectById(id);
        if (apply == null) {
            throw exception(SEAL_APPLY_NOT_EXISTS);
        }
        return apply;
    }

    @Override
    public LawSealApplyDO getSealApply(Long id) {
        return sealApplyMapper.selectById(id);
    }

    @Override
    public PageResult<LawSealApplyDO> getSealApplyPage(LawSealApplyPageReqVO pageReqVO) {
        return sealApplyMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawSealApplyFileDO> getFileListByApplyId(Long applyId) {
        return sealApplyFileMapper.selectListByApplyId(applyId);
    }

    @Override
    public List<LawSealUsageDO> getUsageListByApplyId(Long applyId) {
        return sealUsageMapper.selectListByApplyId(applyId);
    }

    @Override
    public PageResult<LawSealUsageDO> getSealUsagePage(cn.iocoder.yudao.framework.common.pojo.PageParam pageParam,
                                                       Long sealId, Long applyUserId,
                                                       LocalDateTime[] useTime, Boolean needReturn) {
        return sealUsageMapper.selectPage(pageParam, sealId, applyUserId, useTime, needReturn);
    }

    @Override
    public List<LawSealUsageDO> getUnreturnedUsageList() {
        return sealUsageMapper.selectUnreturnedList();
    }

    // ==================== 审批回调 ====================

    @Override
    public Integer getBizType() {
        return LawFlowBizTypeEnum.SEAL_APPLY.getType();
    }

    @Override
    public void onFlowFinish(Long bizId, Integer status, String reason) {
        updateSealApplyStatus(bizId, status, reason);
    }

}
