package cn.iocoder.yudao.module.law.dal.mysql.doc;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawDocLogDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文档操作日志 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawDocLogMapper extends BaseMapperX<LawDocLogDO> {

    default PageResult<LawDocLogDO> selectPage(PageParam pageParam, Long fileId, Long userId, Integer operateType) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawDocLogDO>()
                .eqIfPresent(LawDocLogDO::getFileId, fileId)
                .eqIfPresent(LawDocLogDO::getUserId, userId)
                .eqIfPresent(LawDocLogDO::getOperateType, operateType)
                .orderByDesc(LawDocLogDO::getId));
    }

}
