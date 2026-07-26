package cn.iocoder.yudao.module.law.dal.mysql.seal;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealApplyFileDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用章申请附件 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawSealApplyFileMapper extends BaseMapperX<LawSealApplyFileDO> {

    default List<LawSealApplyFileDO> selectListByApplyId(Long applyId) {
        return selectList(LawSealApplyFileDO::getApplyId, applyId);
    }

    default int deleteByApplyId(Long applyId) {
        return delete(new LambdaQueryWrapperX<LawSealApplyFileDO>()
                .eq(LawSealApplyFileDO::getApplyId, applyId));
    }

}
