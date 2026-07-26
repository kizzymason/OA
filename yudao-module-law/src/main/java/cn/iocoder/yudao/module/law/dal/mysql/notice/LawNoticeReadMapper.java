package cn.iocoder.yudao.module.law.dal.mysql.notice;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawNoticeReadDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 通知已读回执 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawNoticeReadMapper extends BaseMapperX<LawNoticeReadDO> {

    default LawNoticeReadDO selectByNoticeIdAndUserId(Long noticeId, Long userId) {
        return selectOne(LawNoticeReadDO::getNoticeId, noticeId, LawNoticeReadDO::getUserId, userId);
    }

    default List<LawNoticeReadDO> selectListByNoticeId(Long noticeId) {
        return selectList(LawNoticeReadDO::getNoticeId, noticeId);
    }

    default Long selectReadCountByNoticeId(Long noticeId) {
        return selectCount(new LambdaQueryWrapperX<LawNoticeReadDO>()
                .eq(LawNoticeReadDO::getNoticeId, noticeId)
                .eq(LawNoticeReadDO::getReadStatus, true));
    }

    default Long selectUnreadCountByUserId(Long userId) {
        return selectCount(new LambdaQueryWrapperX<LawNoticeReadDO>()
                .eq(LawNoticeReadDO::getUserId, userId)
                .eq(LawNoticeReadDO::getReadStatus, false));
    }

    default PageResult<LawNoticeReadDO> selectPageByUserId(PageParam pageParam, Long userId, Boolean readStatus) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawNoticeReadDO>()
                .eq(LawNoticeReadDO::getUserId, userId)
                .eqIfPresent(LawNoticeReadDO::getReadStatus, readStatus)
                .orderByDesc(LawNoticeReadDO::getId));
    }

    default int deleteByNoticeId(Long noticeId) {
        return delete(new LambdaQueryWrapperX<LawNoticeReadDO>()
                .eq(LawNoticeReadDO::getNoticeId, noticeId));
    }

}
