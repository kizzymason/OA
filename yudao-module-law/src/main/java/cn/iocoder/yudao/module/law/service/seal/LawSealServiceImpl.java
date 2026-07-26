package cn.iocoder.yudao.module.law.service.seal;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.seal.LawSealSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealDO;
import cn.iocoder.yudao.module.law.dal.mysql.seal.LawSealApplyMapper;
import cn.iocoder.yudao.module.law.dal.mysql.seal.LawSealMapper;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.SEAL_NAME_DUPLICATE;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.SEAL_NOT_EXISTS;

/**
 * 印章台账 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LawSealServiceImpl implements LawSealService {

    @Resource
    private LawSealMapper sealMapper;
    @Resource
    private LawSealApplyMapper sealApplyMapper;
    @Resource
    private LawDataScopeProvider dataScopeProvider;

    @Override
    public Long createSeal(LawSealSaveReqVO createReqVO) {
        validateNameUnique(null, createReqVO.getName());
        LawSealDO seal = BeanUtils.toBean(createReqVO, LawSealDO.class);
        seal.setUseCount(0);
        seal.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        sealMapper.insert(seal);
        return seal.getId();
    }

    @Override
    public void updateSeal(LawSealSaveReqVO updateReqVO) {
        validateSealExists(updateReqVO.getId());
        validateNameUnique(updateReqVO.getId(), updateReqVO.getName());
        sealMapper.updateById(BeanUtils.toBean(updateReqVO, LawSealDO.class));
    }

    private void validateNameUnique(Long id, String name) {
        LawSealDO seal = sealMapper.selectByName(name);
        if (seal != null && !Objects.equals(seal.getId(), id)) {
            throw exception(SEAL_NAME_DUPLICATE);
        }
    }

    @Override
    public void deleteSeal(Long id) {
        validateSealExists(id);
        // 已有用章申请的印章不允许删除，保证用印台账完整可追溯；停用请改状态
        if (sealApplyMapper.selectCountBySealId(id) > 0) {
            throw exception(SEAL_NOT_EXISTS);
        }
        sealMapper.deleteById(id);
    }

    private void validateSealExists(Long id) {
        if (sealMapper.selectById(id) == null) {
            throw exception(SEAL_NOT_EXISTS);
        }
    }

    @Override
    public LawSealDO getSeal(Long id) {
        return sealMapper.selectById(id);
    }

    @Override
    public PageResult<LawSealDO> getSealPage(PageParam pageParam, String name, Integer sealType,
                                             Integer status, Long officeId) {
        return sealMapper.selectPage(pageParam, name, sealType, status, officeId);
    }

    @Override
    public List<LawSealDO> getSealList() {
        return sealMapper.selectList();
    }

    @Override
    public Map<Long, LawSealDO> getSealMap(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyMap();
        }
        return convertMap(sealMapper.selectByIds(ids), LawSealDO::getId);
    }

}
