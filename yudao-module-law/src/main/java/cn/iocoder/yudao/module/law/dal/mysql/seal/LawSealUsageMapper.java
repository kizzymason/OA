package cn.iocoder.yudao.module.law.dal.mysql.seal;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealUsageDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用印记录 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawSealUsageMapper extends BaseMapperX<LawSealUsageDO> {

    default LawSealUsageDO selectByVerifyCode(String verifyCode) {
        return selectOne(LawSealUsageDO::getVerifyCode, verifyCode);
    }

    default List<LawSealUsageDO> selectListByApplyId(Long applyId) {
        return selectList(LawSealUsageDO::getApplyId, applyId);
    }

    default PageResult<LawSealUsageDO> selectPage(PageParam pageParam, Long sealId, Long applyUserId,
                                                  LocalDateTime[] useTime, Boolean needReturn) {
        return selectPage(pageParam, new LambdaQueryWrapperX<LawSealUsageDO>()
                .eqIfPresent(LawSealUsageDO::getSealId, sealId)
                .eqIfPresent(LawSealUsageDO::getApplyUserId, applyUserId)
                .eqIfPresent(LawSealUsageDO::getNeedReturn, needReturn)
                .betweenIfPresent(LawSealUsageDO::getUseTime, useTime)
                .orderByDesc(LawSealUsageDO::getId));
    }

    default Long selectCountBySealId(Long sealId) {
        return selectCount(LawSealUsageDO::getSealId, sealId);
    }

    /**
     * 查询外带未归还的用印记录，用于超期预警
     */
    default List<LawSealUsageDO> selectUnreturnedList() {
        return selectList(new LambdaQueryWrapperX<LawSealUsageDO>()
                .eq(LawSealUsageDO::getNeedReturn, true)
                .isNull(LawSealUsageDO::getReturnTime));
    }

}
