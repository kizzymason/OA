package cn.iocoder.yudao.module.law.dal.mysql.seal;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealApplyPageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealApplyDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用章申请 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawSealApplyMapper extends BaseMapperX<LawSealApplyDO> {

    default PageResult<LawSealApplyDO> selectPage(LawSealApplyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawSealApplyDO>()
                .likeIfPresent(LawSealApplyDO::getApplyNo, reqVO.getApplyNo())
                .likeIfPresent(LawSealApplyDO::getFileName, reqVO.getFileName())
                .eqIfPresent(LawSealApplyDO::getSealId, reqVO.getSealId())
                .eqIfPresent(LawSealApplyDO::getUseType, reqVO.getUseType())
                .eqIfPresent(LawSealApplyDO::getStatus, reqVO.getStatus())
                .eqIfPresent(LawSealApplyDO::getUseStatus, reqVO.getUseStatus())
                .eqIfPresent(LawSealApplyDO::getApplyUserId, reqVO.getApplyUserId())
                .eqIfPresent(LawSealApplyDO::getCaseId, reqVO.getCaseId())
                .eqIfPresent(LawSealApplyDO::getOfficeId, reqVO.getOfficeId())
                .betweenIfPresent(LawSealApplyDO::getApplyTime, reqVO.getApplyTime())
                .orderByDesc(LawSealApplyDO::getId));
    }

    default Long selectCountBySealId(Long sealId) {
        return selectCount(LawSealApplyDO::getSealId, sealId);
    }

}
