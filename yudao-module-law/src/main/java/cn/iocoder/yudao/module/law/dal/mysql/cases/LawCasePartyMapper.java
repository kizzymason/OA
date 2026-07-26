package cn.iocoder.yudao.module.law.dal.mysql.cases;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCasePartyDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 案件当事人 Mapper
 *
 * 该表是利益冲突检索的数据源，检索方法均为全所范围（不做分所过滤）。
 *
 * @author 芋道源码
 */
@Mapper
public interface LawCasePartyMapper extends BaseMapperX<LawCasePartyDO> {

    default List<LawCasePartyDO> selectListByCaseId(Long caseId) {
        return selectList(LawCasePartyDO::getCaseId, caseId);
    }

    default List<LawCasePartyDO> selectListByCaseIds(Collection<Long> caseIds) {
        return selectList(LawCasePartyDO::getCaseId, caseIds);
    }

    default List<LawCasePartyDO> selectListByConflictCheckId(Long conflictCheckId) {
        return selectList(LawCasePartyDO::getConflictCheckId, conflictCheckId);
    }

    default int deleteByCaseId(Long caseId) {
        return delete(new LambdaQueryWrapperX<LawCasePartyDO>()
                .eq(LawCasePartyDO::getCaseId, caseId));
    }

    default int deleteByConflictCheckId(Long conflictCheckId) {
        return delete(new LambdaQueryWrapperX<LawCasePartyDO>()
                .eq(LawCasePartyDO::getConflictCheckId, conflictCheckId));
    }

    /**
     * 利冲检索：按证件号精确匹配已归属案件的当事人
     *
     * 证件号一致是同一主体的最强证据，优先级高于名称匹配。
     */
    default List<LawCasePartyDO> selectListByIdNumbers(Collection<String> idNumbers) {
        return selectList(new LambdaQueryWrapperX<LawCasePartyDO>()
                .isNotNull(LawCasePartyDO::getCaseId)
                .in(LawCasePartyDO::getIdNumber, idNumbers));
    }

    /**
     * 利冲检索：按统一社会信用代码精确匹配
     */
    default List<LawCasePartyDO> selectListByCreditCodes(Collection<String> creditCodes) {
        return selectList(new LambdaQueryWrapperX<LawCasePartyDO>()
                .isNotNull(LawCasePartyDO::getCaseId)
                .in(LawCasePartyDO::getCreditCode, creditCodes));
    }

    /**
     * 利冲检索：按归一化名称匹配
     */
    default List<LawCasePartyDO> selectListByNormalizedNames(Collection<String> names) {
        return selectList(new LambdaQueryWrapperX<LawCasePartyDO>()
                .isNotNull(LawCasePartyDO::getCaseId)
                .in(LawCasePartyDO::getNameNormalized, names));
    }

    /**
     * 利冲检索：按法院案号查找本所是否已代理该案其他当事人
     */
    default List<LawCasePartyDO> selectListByCaseIdsAndRole(Collection<Long> caseIds, Integer partyRole) {
        return selectList(new LambdaQueryWrapperX<LawCasePartyDO>()
                .in(LawCasePartyDO::getCaseId, caseIds)
                .eq(LawCasePartyDO::getPartyRole, partyRole));
    }

    /**
     * 统计全所已归档的当事人总数，用于审查报告体现检索覆盖面
     */
    default Long selectCountWithCase() {
        return selectCount(new LambdaQueryWrapperX<LawCasePartyDO>()
                .isNotNull(LawCasePartyDO::getCaseId));
    }

}
