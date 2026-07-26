package cn.iocoder.yudao.module.law.service.staff;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.staff.vo.LawStaffPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.staff.vo.LawStaffSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawStaffDO;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawStaffMapper;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;
import static java.util.Collections.singletonList;

/**
 * 律所人事档案 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LawStaffServiceImpl implements LawStaffService {

    @Resource
    private LawStaffMapper staffMapper;
    @Resource
    private LawOfficeService officeService;
    @Resource
    private AdminUserApi adminUserApi;

    @Override
    public Long createStaff(LawStaffSaveReqVO createReqVO) {
        validateForCreateOrUpdate(null, createReqVO);
        LawStaffDO staff = BeanUtils.toBean(createReqVO, LawStaffDO.class);
        staffMapper.insert(staff);
        return staff.getId();
    }

    @Override
    public void updateStaff(LawStaffSaveReqVO updateReqVO) {
        validateForCreateOrUpdate(updateReqVO.getId(), updateReqVO);
        staffMapper.updateById(BeanUtils.toBean(updateReqVO, LawStaffDO.class));
    }

    private void validateForCreateOrUpdate(Long id, LawStaffSaveReqVO reqVO) {
        if (id != null) {
            validateStaffExists(id);
        }
        // 校验系统用户存在
        adminUserApi.validateUser(reqVO.getUserId());
        // 校验分所有效
        officeService.validateOfficeList(singletonList(reqVO.getOfficeId()));
        // 一个用户只能有一份人事档案，否则分所归属会产生歧义
        LawStaffDO staff = staffMapper.selectByUserId(reqVO.getUserId());
        if (staff != null && !Objects.equals(staff.getId(), id)) {
            throw exception(STAFF_USER_DUPLICATE);
        }
        // 执业证号唯一
        if (StrUtil.isNotBlank(reqVO.getLicenseNo())) {
            LawStaffDO licenseStaff = staffMapper.selectByLicenseNo(reqVO.getLicenseNo());
            if (licenseStaff != null && !Objects.equals(licenseStaff.getId(), id)) {
                throw exception(STAFF_LICENSE_NO_DUPLICATE);
            }
        }
    }

    @Override
    public void deleteStaff(Long id) {
        validateStaffExists(id);
        staffMapper.deleteById(id);
    }

    private LawStaffDO validateStaffExists(Long id) {
        LawStaffDO staff = staffMapper.selectById(id);
        if (staff == null) {
            throw exception(STAFF_NOT_EXISTS);
        }
        return staff;
    }

    @Override
    public LawStaffDO getStaff(Long id) {
        return staffMapper.selectById(id);
    }

    @Override
    public LawStaffDO getStaffByUserId(Long userId) {
        return userId == null ? null : staffMapper.selectByUserId(userId);
    }

    @Override
    public PageResult<LawStaffDO> getStaffPage(LawStaffPageReqVO pageReqVO) {
        return staffMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawStaffDO> getStaffListByOfficeId(Long officeId) {
        return staffMapper.selectListByOfficeId(officeId);
    }

    @Override
    public Map<Long, LawStaffDO> getStaffMapByUserIds(Collection<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        return convertMap(staffMapper.selectListByUserIds(userIds), LawStaffDO::getUserId);
    }

    @Override
    public Map<Long, Long> getStaffCountMapByOfficeIds(Collection<Long> officeIds) {
        Map<Long, Long> result = new HashMap<>();
        if (CollUtil.isEmpty(officeIds)) {
            return result;
        }
        officeIds.forEach(officeId -> result.put(officeId, staffMapper.selectCountByOfficeId(officeId)));
        return result;
    }

}
