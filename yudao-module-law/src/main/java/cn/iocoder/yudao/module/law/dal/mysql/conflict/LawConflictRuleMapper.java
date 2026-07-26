package cn.iocoder.yudao.module.law.dal.mysql.conflict;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.conflict.LawConflictRuleDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 利益冲突规则 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawConflictRuleMapper extends BaseMapperX<LawConflictRuleDO> {

    default LawConflictRuleDO selectByRuleType(Integer ruleType) {
        return selectOne(LawConflictRuleDO::getRuleType, ruleType);
    }

    default List<LawConflictRuleDO> selectListByStatus(Integer status) {
        return selectList(new LambdaQueryWrapperX<LawConflictRuleDO>()
                .eqIfPresent(LawConflictRuleDO::getStatus, status)
                .orderByAsc(LawConflictRuleDO::getSort));
    }

}
