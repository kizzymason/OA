package cn.iocoder.yudao.module.law.service.staff;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.staff.vo.LawStaffPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.staff.vo.LawStaffSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawStaffDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 律所人事档案 Service 接口
 *
 * @author 芋道源码
 */
public interface LawStaffService {

    Long createStaff(@Valid LawStaffSaveReqVO createReqVO);

    void updateStaff(@Valid LawStaffSaveReqVO updateReqVO);

    void deleteStaff(Long id);

    LawStaffDO getStaff(Long id);

    LawStaffDO getStaffByUserId(Long userId);

    PageResult<LawStaffDO> getStaffPage(LawStaffPageReqVO pageReqVO);

    List<LawStaffDO> getStaffListByOfficeId(Long officeId);

    Map<Long, LawStaffDO> getStaffMapByUserIds(Collection<Long> userIds);

    /**
     * 统计各分所的人员数量
     *
     * @param officeIds 分所编号集合
     * @return key：分所编号，value：人员数量
     */
    Map<Long, Long> getStaffCountMapByOfficeIds(Collection<Long> officeIds);

}
