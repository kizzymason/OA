package cn.iocoder.yudao.module.law.dal.mysql.notice;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawNoticeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 律所通知公告 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawNoticeMapper extends BaseMapperX<LawNoticeDO> {

    default PageResult<LawNoticeDO> selectPage(PageParam pageParam, String title, Integer noticeType,
                                               Integer status, Integer scope) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawNoticeDO>()
                .likeIfPresent(LawNoticeDO::getTitle, title)
                .eqIfPresent(LawNoticeDO::getNoticeType, noticeType)
                .eqIfPresent(LawNoticeDO::getStatus, status)
                .eqIfPresent(LawNoticeDO::getScope, scope)
                .orderByDesc(LawNoticeDO::getTopFlag)
                .orderByDesc(LawNoticeDO::getId));
    }

    default List<LawNoticeDO> selectListByStatus(Integer status) {
        return selectList(LawNoticeDO::getStatus, status);
    }

}
