package cn.iocoder.yudao.module.law.dal.mysql.doc;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.file.LawDocFilePageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawDocFileDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 卷宗文档 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawDocFileMapper extends BaseMapperX<LawDocFileDO> {

    default PageResult<LawDocFileDO> selectPage(LawDocFilePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawDocFileDO>()
                .likeIfPresent(LawDocFileDO::getName, reqVO.getName())
                .likeIfPresent(LawDocFileDO::getTags, reqVO.getTags())
                .eqIfPresent(LawDocFileDO::getFolderId, reqVO.getFolderId())
                .eqIfPresent(LawDocFileDO::getBizType, reqVO.getBizType())
                .eqIfPresent(LawDocFileDO::getBizId, reqVO.getBizId())
                .eqIfPresent(LawDocFileDO::getDocType, reqVO.getDocType())
                .eqIfPresent(LawDocFileDO::getSecretLevel, reqVO.getSecretLevel())
                .eqIfPresent(LawDocFileDO::getOwnerUserId, reqVO.getOwnerUserId())
                .eqIfPresent(LawDocFileDO::getOfficeId, reqVO.getOfficeId())
                .betweenIfPresent(LawDocFileDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(LawDocFileDO::getId));
    }

    default List<LawDocFileDO> selectListByFolderId(Long folderId) {
        return selectList(LawDocFileDO::getFolderId, folderId);
    }

    default Long selectCountByFolderId(Long folderId) {
        return selectCount(LawDocFileDO::getFolderId, folderId);
    }

    /**
     * 清空文档的锁定信息
     *
     * updateById 会忽略 null 字段，故用 UpdateWrapper 显式 set null 完成解锁。
     */
    default int clearLock(Long id) {
        return update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<LawDocFileDO>()
                .set(LawDocFileDO::getLockUserId, null)
                .set(LawDocFileDO::getLockTime, null)
                .eq(LawDocFileDO::getId, id));
    }

    default List<LawDocFileDO> selectListByBiz(Integer bizType, Long bizId) {
        return selectList(new LambdaQueryWrapperX<LawDocFileDO>()
                .eq(LawDocFileDO::getBizType, bizType)
                .eq(LawDocFileDO::getBizId, bizId));
    }

}
