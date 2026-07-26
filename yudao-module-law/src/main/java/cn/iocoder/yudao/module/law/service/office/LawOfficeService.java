package cn.iocoder.yudao.module.law.service.office;

import cn.iocoder.yudao.module.law.controller.admin.office.vo.LawOfficeListReqVO;
import cn.iocoder.yudao.module.law.controller.admin.office.vo.LawOfficeSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 律所分所 Service 接口
 *
 * @author 芋道源码
 */
public interface LawOfficeService {

    Long createOffice(@Valid LawOfficeSaveReqVO createReqVO);

    void updateOffice(@Valid LawOfficeSaveReqVO updateReqVO);

    void deleteOffice(Long id);

    LawOfficeDO getOffice(Long id);

    List<LawOfficeDO> getOfficeList(LawOfficeListReqVO reqVO);

    List<LawOfficeDO> getOfficeList(Collection<Long> ids);

    Map<Long, LawOfficeDO> getOfficeMap(Collection<Long> ids);

    /**
     * 获得总所
     */
    LawOfficeDO getHeadOffice();

    /**
     * 获得指定分所及其所有下级分所的编号集合
     *
     * 总分所数据权限的核心方法：总所调用时返回全部分所编号。
     *
     * @param id 分所编号
     * @return 分所编号集合（含自身）
     */
    Set<Long> getChildOfficeIds(Long id);

    /**
     * 校验分所是否有效（存在且开启）
     */
    void validateOfficeList(Collection<Long> ids);

}
