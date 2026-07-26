package cn.iocoder.yudao.module.law.service.client;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.client.vo.LawClientPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.client.vo.LawClientSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientContactDO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientDO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientFollowDO;

import javax.validation.Valid;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 客户 Service 接口
 *
 * @author 芋道源码
 */
public interface LawClientService {

    Long createClient(@Valid LawClientSaveReqVO createReqVO);

    void updateClient(@Valid LawClientSaveReqVO updateReqVO);

    void deleteClient(Long id);

    /**
     * 加入/移出黑名单
     *
     * 黑名单客户会在利益冲突审查中被命中并提示风险
     */
    void updateBlacklist(Long id, Boolean blacklist, String reason);

    /**
     * 转移客户负责人
     */
    void transferClient(Long id, Long ownerUserId);

    LawClientDO getClient(Long id);

    PageResult<LawClientDO> getClientPage(LawClientPageReqVO pageReqVO);

    List<LawClientDO> getClientList(Collection<Long> ids);

    Map<Long, LawClientDO> getClientMap(Collection<Long> ids);

    // ========== 联系人 ==========

    Long createContact(@Valid LawClientContactDO contact);

    void updateContact(@Valid LawClientContactDO contact);

    void deleteContact(Long id);

    List<LawClientContactDO> getContactListByClientId(Long clientId);

    // ========== 跟进记录 ==========

    Long createFollow(@Valid LawClientFollowDO follow, Long userId);

    void deleteFollow(Long id);

    PageResult<LawClientFollowDO> getFollowPage(PageParam pageParam, Long clientId);

}
