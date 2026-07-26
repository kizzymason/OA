package cn.iocoder.yudao.module.law.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinPaymentDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 付款单 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFinPaymentMapper extends BaseMapperX<LawFinPaymentDO> {

    default PageResult<LawFinPaymentDO> selectPage(PageParam pageParam, String paymentNo, Integer billType,
                                                   Integer status, Boolean paid, LocalDate[] paymentDate,
                                                   Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawFinPaymentDO>()
                .likeIfPresent(LawFinPaymentDO::getPaymentNo, paymentNo)
                .eqIfPresent(LawFinPaymentDO::getBillType, billType)
                .eqIfPresent(LawFinPaymentDO::getStatus, status)
                .eqIfPresent(LawFinPaymentDO::getPaid, paid)
                .eqIfPresent(LawFinPaymentDO::getOfficeId, officeId)
                .betweenIfPresent(LawFinPaymentDO::getPaymentDate, paymentDate)
                .orderByDesc(LawFinPaymentDO::getId));
    }

    default List<LawFinPaymentDO> selectListByDateRange(LocalDate startDate, LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<LawFinPaymentDO>()
                .betweenIfPresent(LawFinPaymentDO::getPaymentDate, startDate, endDate));
    }

    default LawFinPaymentDO selectBySource(Integer sourceType, Long sourceId) {
        return selectOne(LawFinPaymentDO::getSourceType, sourceType, LawFinPaymentDO::getSourceId, sourceId);
    }

}
