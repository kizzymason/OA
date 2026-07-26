package cn.iocoder.yudao.module.law.dal.mysql.cases;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseMemberDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 案件团队成员 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawCaseMemberMapper extends BaseMapperX<LawCaseMemberDO> {

    default List<LawCaseMemberDO> selectListByCaseId(Long caseId) {
        return selectList(LawCaseMemberDO::getCaseId, caseId);
    }

    default List<LawCaseMemberDO> selectListByCaseIds(Collection<Long> caseIds) {
        return selectList(LawCaseMemberDO::getCaseId, caseIds);
    }

    default List<LawCaseMemberDO> selectListByUserId(Long userId) {
        return selectList(LawCaseMemberDO::getUserId, userId);
    }

    default LawCaseMemberDO selectByCaseIdAndUserId(Long caseId, Long userId) {
        return selectOne(LawCaseMemberDO::getCaseId, caseId, LawCaseMemberDO::getUserId, userId);
    }

    default int deleteByCaseId(Long caseId) {
        return delete(new LambdaQueryWrapperX<LawCaseMemberDO>()
                .eq(LawCaseMemberDO::getCaseId, caseId));
    }

}
