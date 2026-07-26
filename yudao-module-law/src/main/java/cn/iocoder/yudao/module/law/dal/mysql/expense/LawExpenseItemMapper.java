package cn.iocoder.yudao.module.law.dal.mysql.expense;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 报销明细 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawExpenseItemMapper extends BaseMapperX<LawExpenseItemDO> {

    default List<LawExpenseItemDO> selectListByExpenseId(Long expenseId) {
        return selectList(LawExpenseItemDO::getExpenseId, expenseId);
    }

    default List<LawExpenseItemDO> selectListByExpenseIds(Collection<Long> expenseIds) {
        return selectList(LawExpenseItemDO::getExpenseId, expenseIds);
    }

    default int deleteByExpenseId(Long expenseId) {
        return delete(new LambdaQueryWrapperX<LawExpenseItemDO>()
                .eq(LawExpenseItemDO::getExpenseId, expenseId));
    }

}
