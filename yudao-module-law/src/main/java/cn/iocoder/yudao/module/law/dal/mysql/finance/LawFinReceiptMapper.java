package cn.iocoder.yudao.module.law.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinReceiptDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 收款单 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFinReceiptMapper extends BaseMapperX<LawFinReceiptDO> {

    default PageResult<LawFinReceiptDO> selectPage(PageParam pageParam, String receiptNo, Integer billType,
                                                   Long caseId, Long clientId, LocalDate[] receiptDate,
                                                   Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawFinReceiptDO>()
                .likeIfPresent(LawFinReceiptDO::getReceiptNo, receiptNo)
                .eqIfPresent(LawFinReceiptDO::getBillType, billType)
                .eqIfPresent(LawFinReceiptDO::getCaseId, caseId)
                .eqIfPresent(LawFinReceiptDO::getClientId, clientId)
                .eqIfPresent(LawFinReceiptDO::getOfficeId, officeId)
                .betweenIfPresent(LawFinReceiptDO::getReceiptDate, receiptDate)
                .orderByDesc(LawFinReceiptDO::getId));
    }

    default List<LawFinReceiptDO> selectListByCaseId(Long caseId) {
        return selectList(LawFinReceiptDO::getCaseId, caseId);
    }

    default List<LawFinReceiptDO> selectListByDateRange(LocalDate startDate, LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<LawFinReceiptDO>()
                .betweenIfPresent(LawFinReceiptDO::getReceiptDate, startDate, endDate));
    }

}
