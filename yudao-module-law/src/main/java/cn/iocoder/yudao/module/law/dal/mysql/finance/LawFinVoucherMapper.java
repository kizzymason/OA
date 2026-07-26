package cn.iocoder.yudao.module.law.dal.mysql.finance;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinVoucherDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 会计凭证 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFinVoucherMapper extends BaseMapperX<LawFinVoucherDO> {

    default PageResult<LawFinVoucherDO> selectPage(PageParam pageParam, String period, String voucherWord,
                                                   Integer status, LocalDate[] voucherDate, Long officeId) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawFinVoucherDO>()
                .eqIfPresent(LawFinVoucherDO::getPeriod, period)
                .eqIfPresent(LawFinVoucherDO::getVoucherWord, voucherWord)
                .eqIfPresent(LawFinVoucherDO::getStatus, status)
                .eqIfPresent(LawFinVoucherDO::getOfficeId, officeId)
                .betweenIfPresent(LawFinVoucherDO::getVoucherDate, voucherDate)
                .orderByDesc(LawFinVoucherDO::getId));
    }

    default List<LawFinVoucherDO> selectListByPeriod(String period) {
        return selectList(LawFinVoucherDO::getPeriod, period);
    }

    /**
     * 查询某期间最大的凭证号，用于生成下一个凭证号
     */
    default LawFinVoucherDO selectMaxNoByPeriod(String period, String voucherWord) {
        return selectOne(new LambdaQueryWrapperX<LawFinVoucherDO>()
                .eq(LawFinVoucherDO::getPeriod, period)
                .eq(LawFinVoucherDO::getVoucherWord, voucherWord)
                .orderByDesc(LawFinVoucherDO::getVoucherNo)
                .last("LIMIT 1"));
    }

}
