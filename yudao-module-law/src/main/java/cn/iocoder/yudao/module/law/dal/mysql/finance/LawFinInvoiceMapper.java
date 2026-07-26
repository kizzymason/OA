package cn.iocoder.yudao.module.law.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinInvoiceDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;

/**
 * 发票 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFinInvoiceMapper extends BaseMapperX<LawFinInvoiceDO> {

    default PageResult<LawFinInvoiceDO> selectPage(PageParam pageParam, String title, Integer status,
                                                   Integer invoiceStatus, Long caseId, Long clientId,
                                                   LocalDate[] invoiceDate, Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawFinInvoiceDO>()
                .likeIfPresent(LawFinInvoiceDO::getTitle, title)
                .eqIfPresent(LawFinInvoiceDO::getStatus, status)
                .eqIfPresent(LawFinInvoiceDO::getInvoiceStatus, invoiceStatus)
                .eqIfPresent(LawFinInvoiceDO::getCaseId, caseId)
                .eqIfPresent(LawFinInvoiceDO::getClientId, clientId)
                .eqIfPresent(LawFinInvoiceDO::getOfficeId, officeId)
                .betweenIfPresent(LawFinInvoiceDO::getInvoiceDate, invoiceDate)
                .orderByDesc(LawFinInvoiceDO::getId));
    }

}
