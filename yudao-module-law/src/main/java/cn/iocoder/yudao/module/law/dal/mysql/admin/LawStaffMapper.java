package cn.iocoder.yudao.module.law.dal.mysql.admin;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.law.controller.admin.staff.vo.LawStaffPageReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawStaffDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 律所人事档案 Mapper
 *
 * @author 芋道源码
 */
@Mapper
public interface LawStaffMapper extends BaseMapperX<LawStaffDO> {

    default LawStaffDO selectByUserId(Long userId) {
        return selectOne(LawStaffDO::getUserId, userId);
    }

    default LawStaffDO selectByLicenseNo(String licenseNo) {
        return selectOne(LawStaffDO::getLicenseNo, licenseNo);
    }

    default List<LawStaffDO> selectListByUserIds(Collection<Long> userIds) {
        return selectList(LawStaffDO::getUserId, userIds);
    }

    default List<LawStaffDO> selectListByOfficeId(Long officeId) {
        return selectList(LawStaffDO::getOfficeId, officeId);
    }

    default Long selectCountByOfficeId(Long officeId) {
        return selectCount(LawStaffDO::getOfficeId, officeId);
    }

    default PageResult<LawStaffDO> selectPage(LawStaffPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<LawStaffDO>()
                .likeIfPresent(LawStaffDO::getName, reqVO.getName())
                .likeIfPresent(LawStaffDO::getStaffNo, reqVO.getStaffNo())
                .likeIfPresent(LawStaffDO::getLicenseNo, reqVO.getLicenseNo())
                .likeIfPresent(LawStaffDO::getMobile, reqVO.getMobile())
                .eqIfPresent(LawStaffDO::getOfficeId, reqVO.getOfficeId())
                .eqIfPresent(LawStaffDO::getTitle, reqVO.getTitle())
                .eqIfPresent(LawStaffDO::getStaffStatus, reqVO.getStaffStatus())
                .likeIfPresent(LawStaffDO::getPracticeAreas, reqVO.getPracticeArea())
                .betweenIfPresent(LawStaffDO::getEntryDate, reqVO.getEntryDate())
                .orderByDesc(LawStaffDO::getId));
    }

}
