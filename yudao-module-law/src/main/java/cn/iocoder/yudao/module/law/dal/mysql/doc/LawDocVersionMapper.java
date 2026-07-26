package cn.iocoder.yudao.module.law.dal.mysql.doc;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawDocVersionDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 文档版本 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawDocVersionMapper extends BaseMapperX<LawDocVersionDO> {

    default List<LawDocVersionDO> selectListByFileId(Long fileId) {
        return selectList(new LambdaQueryWrapperX<LawDocVersionDO>()
                .eq(LawDocVersionDO::getFileId, fileId)
                .orderByDesc(LawDocVersionDO::getVersion));
    }

    default int deleteByFileId(Long fileId) {
        return delete(new LambdaQueryWrapperX<LawDocVersionDO>()
                .eq(LawDocVersionDO::getFileId, fileId));
    }

}
