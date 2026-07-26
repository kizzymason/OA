package cn.iocoder.yudao.module.law.dal.mysql.cases;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseProgressDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 办案进展 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawCaseProgressMapper extends BaseMapperX<LawCaseProgressDO> {

    default PageResult<LawCaseProgressDO> selectPageByCaseId(PageParam pageParam, Long caseId, Integer progressType) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawCaseProgressDO>()
                .eq(LawCaseProgressDO::getCaseId, caseId)
                .eqIfPresent(LawCaseProgressDO::getProgressType, progressType)
                .orderByDesc(LawCaseProgressDO::getId));
    }

    default List<LawCaseProgressDO> selectListByCaseId(Long caseId) {
        return selectList(new LambdaQueryWrapperX<LawCaseProgressDO>()
                .eq(LawCaseProgressDO::getCaseId, caseId)
                .orderByDesc(LawCaseProgressDO::getHappenTime));
    }

    default int deleteByCaseId(Long caseId) {
        return delete(new LambdaQueryWrapperX<LawCaseProgressDO>()
                .eq(LawCaseProgressDO::getCaseId, caseId));
    }

}
