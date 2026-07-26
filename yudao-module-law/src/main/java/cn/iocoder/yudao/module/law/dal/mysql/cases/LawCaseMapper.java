package cn.iocoder.yudao.module.law.dal.mysql.cases;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCasePageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 案件 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawCaseMapper extends BaseMapperX<LawCaseDO> {

    default LawCaseDO selectByCaseNo(String caseNo) {
        return selectOne(LawCaseDO::getCaseNo, caseNo);
    }

    default PageResult<LawCaseDO> selectPage(LawCasePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawCaseDO>()
                .likeIfPresent(LawCaseDO::getName, reqVO.getName())
                .likeIfPresent(LawCaseDO::getCaseNo, reqVO.getCaseNo())
                .likeIfPresent(LawCaseDO::getCourtCaseNo, reqVO.getCourtCaseNo())
                .likeIfPresent(LawCaseDO::getCause, reqVO.getCause())
                .eqIfPresent(LawCaseDO::getCaseType, reqVO.getCaseType())
                .eqIfPresent(LawCaseDO::getStatus, reqVO.getStatus())
                .eqIfPresent(LawCaseDO::getClientId, reqVO.getClientId())
                .eqIfPresent(LawCaseDO::getLeaderUserId, reqVO.getLeaderUserId())
                .eqIfPresent(LawCaseDO::getSourceUserId, reqVO.getSourceUserId())
                .eqIfPresent(LawCaseDO::getOfficeId, reqVO.getOfficeId())
                .eqIfPresent(LawCaseDO::getChargeType, reqVO.getChargeType())
                .eqIfPresent(LawCaseDO::getImportant, reqVO.getImportant())
                .inIfPresent(LawCaseDO::getId, reqVO.getCaseIds())
                .betweenIfPresent(LawCaseDO::getEntrustDate, reqVO.getEntrustDate())
                .betweenIfPresent(LawCaseDO::getFilingDate, reqVO.getFilingDate())
                .betweenIfPresent(LawCaseDO::getCloseDate, reqVO.getCloseDate())
                .orderByDesc(LawCaseDO::getId));
    }

    default List<LawCaseDO> selectListByIds(Collection<Long> ids) {
        return selectList(LawCaseDO::getId, ids);
    }

    default List<LawCaseDO> selectListByClientId(Long clientId) {
        return selectList(LawCaseDO::getClientId, clientId);
    }

    default Long selectCountByStatus(Integer status) {
        return selectCount(LawCaseDO::getStatus, status);
    }

    default Long selectCountByClientId(Long clientId) {
        return selectCount(LawCaseDO::getClientId, clientId);
    }

}
