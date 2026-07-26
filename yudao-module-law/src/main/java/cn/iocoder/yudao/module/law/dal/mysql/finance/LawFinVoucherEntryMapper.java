package cn.iocoder.yudao.module.law.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinVoucherEntryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 会计凭证分录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFinVoucherEntryMapper extends BaseMapperX<LawFinVoucherEntryDO> {

    default List<LawFinVoucherEntryDO> selectListByVoucherId(Long voucherId) {
        return selectList(new LambdaQueryWrapperX<LawFinVoucherEntryDO>()
                .eq(LawFinVoucherEntryDO::getVoucherId, voucherId)
                .orderByAsc(LawFinVoucherEntryDO::getLineNo));
    }

    default List<LawFinVoucherEntryDO> selectListByVoucherIds(Collection<Long> voucherIds) {
        return selectList(LawFinVoucherEntryDO::getVoucherId, voucherIds);
    }

    default List<LawFinVoucherEntryDO> selectListBySubjectId(Long subjectId) {
        return selectList(LawFinVoucherEntryDO::getSubjectId, subjectId);
    }

    default int deleteByVoucherId(Long voucherId) {
        return delete(new LambdaQueryWrapperX<LawFinVoucherEntryDO>()
                .eq(LawFinVoucherEntryDO::getVoucherId, voucherId));
    }

}
