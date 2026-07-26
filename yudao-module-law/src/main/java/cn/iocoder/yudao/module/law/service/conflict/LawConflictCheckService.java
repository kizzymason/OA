package cn.iocoder.yudao.module.law.service.conflict;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.LawConflictCheckAuditReqVO;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.LawConflictCheckPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.conflict.vo.LawConflictCheckSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckDO;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictCheckItemDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 利益冲突审查 Service 接口
 *
 * @author 芋道源码
 */
public interface LawConflictCheckService {

    /**
     * 创建利冲审查单，并立即执行全所检索
     */
    Long createConflictCheck(@Valid LawConflictCheckSaveReqVO createReqVO, Long userId);

    void updateConflictCheck(@Valid LawConflictCheckSaveReqVO updateReqVO);

    void deleteConflictCheck(Long id);

    /**
     * 重新执行利冲检索
     *
     * @param id 审查单编号
     * @return 最高风险等级
     */
    Integer recheckConflict(Long id);

    /**
     * 提交利冲审查审批
     */
    void submitConflictCheck(Long id, Long userId);

    /**
     * 录入审查结论（审批通过后由合规负责人填写）
     */
    void auditConflictCheck(@Valid LawConflictCheckAuditReqVO reqVO);

    /**
     * 审批回调：更新审查单状态
     */
    void updateConflictCheckStatus(Long id, Integer status, String reason);

    LawConflictCheckDO getConflictCheck(Long id);

    PageResult<LawConflictCheckDO> getConflictCheckPage(LawConflictCheckPageReqVO pageReqVO);

    List<LawCasePartyDO> getPartyListByCheckId(Long checkId);

    List<LawConflictCheckItemDO> getItemListByCheckId(Long checkId);

    /**
     * 人工复核某条命中明细
     *
     * @param itemId       明细编号
     * @param reviewResult 复核结果：1-确认冲突 2-排除 3-已豁免
     * @param remark       复核说明
     * @param userId       复核人
     */
    void reviewConflictItem(Long itemId, Integer reviewResult, String remark, Long userId);

}
