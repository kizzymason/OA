package cn.iocoder.yudao.module.law.dal.mysql.office;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.enums.office.LawOfficeTypeEnum;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 律所分所 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawOfficeMapper extends BaseMapperX<LawOfficeDO> {

    default LawOfficeDO selectByCode(String code) {
        return selectOne(LawOfficeDO::getCode, code);
    }

    default LawOfficeDO selectByParentIdAndName(Long parentId, String name) {
        return selectOne(LawOfficeDO::getParentId, parentId, LawOfficeDO::getName, name);
    }

    /**
     * 查询总所
     */
    default LawOfficeDO selectHeadOffice() {
        return selectOne(LawOfficeDO::getType, LawOfficeTypeEnum.HEAD.getType());
    }

    default List<LawOfficeDO> selectListByParentId(Long parentId) {
        return selectList(LawOfficeDO::getParentId, parentId);
    }

    default List<LawOfficeDO> selectListByParentId(Collection<Long> parentIds) {
        return selectList(LawOfficeDO::getParentId, parentIds);
    }

    default List<LawOfficeDO> selectList(String name, Integer status) {
        return selectList(new LambdaQueryWrapperX<LawOfficeDO>()
                .likeIfPresent(LawOfficeDO::getName, name)
                .eqIfPresent(LawOfficeDO::getStatus, status)
                .orderByAsc(LawOfficeDO::getSort));
    }

    default Long selectCountByParentId(Long parentId) {
        return selectCount(LawOfficeDO::getParentId, parentId);
    }

}
