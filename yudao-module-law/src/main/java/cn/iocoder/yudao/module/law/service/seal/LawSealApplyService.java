package cn.iocoder.yudao.module.law.service.seal;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealApplyPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealApplySaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealStampReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealApplyDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealApplyFileDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealUsageDO;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用章申请 Service 接口
 *
 * @author 芋道源码
 */
public interface LawSealApplyService {

    Long createSealApply(@Valid LawSealApplySaveReqVO createReqVO, Long userId);

    void updateSealApply(@Valid LawSealApplySaveReqVO updateReqVO);

    void deleteSealApply(Long id);

    void submitSealApply(Long id, Long userId);

    /**
     * 审批回调
     */
    void updateSealApplyStatus(Long id, Integer status, String reason);

    /**
     * 执行盖章（现场用印 / 在线电子盖章）
     *
     * @return 用印记录编号
     */
    Long stamp(@Valid LawSealStampReqVO reqVO, Long userId);

    /**
     * 外带印章归还确认
     */
    void returnSeal(Long usageId, Long userId);

    /**
     * 凭防伪校验码核验用印真实性
     */
    LawSealUsageDO verifyByCode(String verifyCode);

    LawSealApplyDO getSealApply(Long id);

    PageResult<LawSealApplyDO> getSealApplyPage(LawSealApplyPageReqVO pageReqVO);

    List<LawSealApplyFileDO> getFileListByApplyId(Long applyId);

    List<LawSealUsageDO> getUsageListByApplyId(Long applyId);

    PageResult<LawSealUsageDO> getSealUsagePage(PageParam pageParam, Long sealId, Long applyUserId,
                                                LocalDateTime[] useTime, Boolean needReturn);

    /**
     * 查询外带未归还的用印记录，用于超期预警
     */
    List<LawSealUsageDO> getUnreturnedUsageList();

}
