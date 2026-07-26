package cn.iocoder.yudao.module.law.dal.mysql.expense;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.expense.vo.LawExpensePageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.expense.LawExpenseDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 费用报销单 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawExpenseMapper extends BaseMapperX<LawExpenseDO> {

    default PageResult<LawExpenseDO> selectPage(LawExpensePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawExpenseDO>()
                .likeIfPresent(LawExpenseDO::getExpenseNo, reqVO.getExpenseNo())
                .likeIfPresent(LawExpenseDO::getTitle, reqVO.getTitle())
                .eqIfPresent(LawExpenseDO::getApplyUserId, reqVO.getApplyUserId())
                .eqIfPresent(LawExpenseDO::getStatus, reqVO.getStatus())
                .eqIfPresent(LawExpenseDO::getPaid, reqVO.getPaid())
                .eqIfPresent(LawExpenseDO::getCaseId, reqVO.getCaseId())
                .eqIfPresent(LawExpenseDO::getOfficeId, reqVO.getOfficeId())
                .betweenIfPresent(LawExpenseDO::getApplyDate, reqVO.getApplyDate())
                .orderByDesc(LawExpenseDO::getId));
    }

    default List<LawExpenseDO> selectListByCaseId(Long caseId) {
        return selectList(LawExpenseDO::getCaseId, caseId);
    }

}
