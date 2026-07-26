package cn.iocoder.yudao.module.law.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinSettlementDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 律师提成结算单 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFinSettlementMapper extends BaseMapperX<LawFinSettlementDO> {

    default LawFinSettlementDO selectByCaseIdAndPeriod(Long caseId, String period) {
        return selectOne(LawFinSettlementDO::getCaseId, caseId, LawFinSettlementDO::getPeriod, period);
    }

    default PageResult<LawFinSettlementDO> selectPage(PageParam pageParam, String period, Long lawyerUserId,
                                                      Long caseId, Integer status, Boolean paid, Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawFinSettlementDO>()
                .eqIfPresent(LawFinSettlementDO::getPeriod, period)
                .eqIfPresent(LawFinSettlementDO::getLawyerUserId, lawyerUserId)
                .eqIfPresent(LawFinSettlementDO::getCaseId, caseId)
                .eqIfPresent(LawFinSettlementDO::getStatus, status)
                .eqIfPresent(LawFinSettlementDO::getPaid, paid)
                .eqIfPresent(LawFinSettlementDO::getOfficeId, officeId)
                .orderByDesc(LawFinSettlementDO::getId));
    }

    default List<LawFinSettlementDO> selectListByPeriod(String period) {
        return selectList(LawFinSettlementDO::getPeriod, period);
    }

}
