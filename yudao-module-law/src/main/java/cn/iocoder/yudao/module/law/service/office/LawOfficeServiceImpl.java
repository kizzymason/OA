package cn.iocoder.yudao.module.law.service.office;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.iocoder.yudao.framework.common.enums.CommonStatusEnum;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.office.vo.LawOfficeListReqVO;
import cn.iocoder.yudao.module.law.controller.admin.office.vo.LawOfficeSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawStaffMapper;
import cn.iocoder.yudao.module.law.dal.mysql.office.LawOfficeMapper;
import cn.iocoder.yudao.module.law.enums.office.LawOfficeTypeEnum;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.*;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 律所分所 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LawOfficeServiceImpl implements LawOfficeService {

    /**
     * 分所树的最大层级，防御环形数据造成的死循环
     */
    private static final int MAX_DEPTH = 16;

    @Resource
    private LawOfficeMapper officeMapper;
    @Resource
    private LawStaffMapper staffMapper;

    @Override
    public Long createOffice(LawOfficeSaveReqVO createReqVO) {
        validateForCreateOrUpdate(null, createReqVO);
        LawOfficeDO office = BeanUtils.toBean(createReqVO, LawOfficeDO.class);
        officeMapper.insert(office);
        return office.getId();
    }

    @Override
    public void updateOffice(LawOfficeSaveReqVO updateReqVO) {
        validateForCreateOrUpdate(updateReqVO.getId(), updateReqVO);
        officeMapper.updateById(BeanUtils.toBean(updateReqVO, LawOfficeDO.class));
    }

    @Override
    public void deleteOffice(Long id) {
        LawOfficeDO office = validateOfficeExists(id);
        // 总所不允许删除
        if (LawOfficeTypeEnum.isHead(office.getType())) {
            throw exception(OFFICE_HEAD_CANNOT_DELETE);
        }
        // 存在下级分所，不允许删除
        if (officeMapper.selectCountByParentId(id) > 0) {
            throw exception(OFFICE_EXITS_CHILDREN);
        }
        // 分所下存在人员，不允许删除
        if (staffMapper.selectCountByOfficeId(id) > 0) {
            throw exception(OFFICE_HAS_STAFF);
        }
        officeMapper.deleteById(id);
    }

    private void validateForCreateOrUpdate(Long id, LawOfficeSaveReqVO reqVO) {
        // 校验自己存在
        if (id != null) {
            validateOfficeExists(id);
        }
        // 校验父分所的有效性
        validateParentOffice(id, reqVO.getParentId());
        // 校验分所名的唯一性
        validateNameUnique(id, reqVO.getParentId(), reqVO.getName());
        // 校验分所编码的唯一性
        validateCodeUnique(id, reqVO.getCode());
        // 校验总所唯一
        if (LawOfficeTypeEnum.isHead(reqVO.getType())) {
            LawOfficeDO head = officeMapper.selectHeadOffice();
            if (head != null && !ObjUtil.equal(head.getId(), id)) {
                throw exception(OFFICE_HEAD_ONLY_ONE);
            }
        }
    }

    private void validateParentOffice(Long id, Long parentId) {
        if (parentId == null || LawOfficeDO.PARENT_ID_ROOT.equals(parentId)) {
            return;
        }
        // 不能设置自己为上级
        if (Objects.equals(id, parentId)) {
            throw exception(OFFICE_PARENT_ERROR);
        }
        LawOfficeDO parent = officeMapper.selectById(parentId);
        if (parent == null) {
            throw exception(OFFICE_PARENT_NOT_EXITS);
        }
        if (id == null) {
            return;
        }
        // 递归校验上级，避免形成环
        for (int i = 0; i < MAX_DEPTH; i++) {
            if (parent == null || LawOfficeDO.PARENT_ID_ROOT.equals(parent.getParentId())) {
                break;
            }
            if (Objects.equals(id, parent.getParentId())) {
                throw exception(OFFICE_PARENT_IS_CHILD);
            }
            parent = officeMapper.selectById(parent.getParentId());
        }
    }

    private void validateNameUnique(Long id, Long parentId, String name) {
        LawOfficeDO office = officeMapper.selectByParentIdAndName(parentId, name);
        if (office == null) {
            return;
        }
        if (id == null || !Objects.equals(office.getId(), id)) {
            throw exception(OFFICE_NAME_DUPLICATE);
        }
    }

    private void validateCodeUnique(Long id, String code) {
        if (code == null) {
            return;
        }
        LawOfficeDO office = officeMapper.selectByCode(code);
        if (office == null) {
            return;
        }
        if (id == null || !Objects.equals(office.getId(), id)) {
            throw exception(OFFICE_CODE_DUPLICATE);
        }
    }

    private LawOfficeDO validateOfficeExists(Long id) {
        LawOfficeDO office = officeMapper.selectById(id);
        if (office == null) {
            throw exception(OFFICE_NOT_EXISTS);
        }
        return office;
    }

    @Override
    public LawOfficeDO getOffice(Long id) {
        return id == null ? null : officeMapper.selectById(id);
    }

    @Override
    public List<LawOfficeDO> getOfficeList(LawOfficeListReqVO reqVO) {
        return officeMapper.selectList(reqVO.getName(), reqVO.getStatus());
    }

    @Override
    public List<LawOfficeDO> getOfficeList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return officeMapper.selectByIds(ids);
    }

    @Override
    public Map<Long, LawOfficeDO> getOfficeMap(Collection<Long> ids) {
        return convertMap(getOfficeList(ids), LawOfficeDO::getId);
    }

    @Override
    public LawOfficeDO getHeadOffice() {
        return officeMapper.selectHeadOffice();
    }

    @Override
    public Set<Long> getChildOfficeIds(Long id) {
        Set<Long> result = new LinkedHashSet<>();
        if (id == null) {
            return result;
        }
        result.add(id);
        // 逐层向下查询子分所
        Set<Long> parentIds = new LinkedHashSet<>();
        parentIds.add(id);
        for (int i = 0; i < MAX_DEPTH && CollUtil.isNotEmpty(parentIds); i++) {
            List<LawOfficeDO> children = officeMapper.selectListByParentId(parentIds);
            parentIds = new LinkedHashSet<>();
            for (LawOfficeDO child : children) {
                if (result.add(child.getId())) {
                    parentIds.add(child.getId());
                }
            }
        }
        return result;
    }

    @Override
    public void validateOfficeList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return;
        }
        Map<Long, LawOfficeDO> officeMap = getOfficeMap(ids);
        ids.forEach(id -> {
            LawOfficeDO office = officeMap.get(id);
            if (office == null) {
                throw exception(OFFICE_NOT_EXISTS);
            }
            if (!CommonStatusEnum.ENABLE.getStatus().equals(office.getStatus())) {
                throw exception(OFFICE_NOT_ENABLE, office.getName());
            }
        });
    }

}
