package cn.iocoder.yudao.module.law.service.seal;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.seal.LawSealSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 印章台账 Service 接口
 *
 * @author 芋道源码
 */
public interface LawSealService {

    Long createSeal(@Valid LawSealSaveReqVO createReqVO);

    void updateSeal(@Valid LawSealSaveReqVO updateReqVO);

    void deleteSeal(Long id);

    LawSealDO getSeal(Long id);

    PageResult<LawSealDO> getSealPage(PageParam pageParam, String name, Integer sealType,
                                      Integer status, Long officeId);

    List<LawSealDO> getSealList();

    Map<Long, LawSealDO> getSealMap(Collection<Long> ids);

}
