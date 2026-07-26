package cn.iocoder.yudao.module.law.service.cases;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCaseCloseReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCasePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCaseSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.member.LawCaseMemberSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseMemberDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 案件 Service 接口
 *
 * @author 芋道源码
 */
public interface LawCaseService {

    /**
     * 创建案件（登记）
     *
     * 若关联了利冲审查单，则要求该审查单已通过，否则不允许立案。
     */
    Long createCase(@Valid LawCaseSaveReqVO createReqVO, Long userId);

    void updateCase(@Valid LawCaseSaveReqVO updateReqVO);

    void deleteCase(Long id);

    /**
     * 提交立案审批
     */
    void submitCase(Long id, Long userId);

    /**
     * 审批回调：更新案件状态
     */
    void updateCaseStatusByFlow(Long id, Integer auditStatus, String reason);

    /**
     * 结案
     */
    void closeCase(@Valid LawCaseCloseReqVO reqVO);

    /**
     * 归档
     */
    void archiveCase(Long id, String archiveNo);

    /**
     * 中止 / 恢复案件
     */
    void updateCaseStatus(Long id, Integer status);

    LawCaseDO getCase(Long id);

    PageResult<LawCaseDO> getCasePage(LawCasePageReqVO pageReqVO, Long userId);

    List<LawCaseDO> getCaseList(Collection<Long> ids);

    Map<Long, LawCaseDO> getCaseMap(Collection<Long> ids);

    List<LawCasePartyDO> getPartyListByCaseId(Long caseId);

    // ==================== 办案团队 ====================

    List<LawCaseMemberDO> getMemberListByCaseId(Long caseId);

    Long createCaseMember(@Valid LawCaseMemberSaveReqVO reqVO);

    void updateCaseMember(@Valid LawCaseMemberSaveReqVO reqVO);

    void deleteCaseMember(Long id);

    /**
     * 校验当前用户是否有该案件的访问权限
     *
     * 双层控制：分所数据权限已保证只能看到本所案件，此处再校验案件级授权。
     * 主办律师、团队成员、拥有全所数据范围的管理者可访问。
     *
     * @param caseId 案件编号
     * @param userId 用户编号
     * @param write  是否要求写权限
     */
    void validateCasePermission(Long caseId, Long userId, boolean write);

    /**
     * 累加案件已收金额
     */
    void addReceivedAmount(Long caseId, java.math.BigDecimal amount);

}
