package cn.iocoder.yudao.module.law.dal.mysql.finance;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinSubjectDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 会计科目 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawFinSubjectMapper extends BaseMapperX<LawFinSubjectDO> {

    default LawFinSubjectDO selectByCode(String code) {
        return selectOne(LawFinSubjectDO::getCode, code);
    }

    default List<LawFinSubjectDO> selectList(String name, String code, Integer subjectType, Integer status) {
        return selectList(new LambdaQueryWrapperX<LawFinSubjectDO>()
                .likeIfPresent(LawFinSubjectDO::getName, name)
                .likeIfPresent(LawFinSubjectDO::getCode, code)
                .eqIfPresent(LawFinSubjectDO::getSubjectType, subjectType)
                .eqIfPresent(LawFinSubjectDO::getStatus, status)
                .orderByAsc(LawFinSubjectDO::getCode));
    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(LawFinSubjectDO::getParentId, parentId);
    }

}
