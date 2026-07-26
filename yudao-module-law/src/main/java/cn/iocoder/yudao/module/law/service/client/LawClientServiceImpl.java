package cn.iocoder.yudao.module.law.service.client;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.client.vo.LawClientPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.client.vo.LawClientSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientContactDO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientDO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientFollowDO;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseMapper;
import cn.iocoder.yudao.module.law.dal.mysql.client.LawClientContactMapper;
import cn.iocoder.yudao.module.law.dal.mysql.client.LawClientFollowMapper;
import cn.iocoder.yudao.module.law.dal.mysql.client.LawClientMapper;
import cn.iocoder.yudao.module.law.dal.redis.no.LawNoRedisDAO;
import cn.iocoder.yudao.module.law.enums.client.LawClientTypeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.service.conflict.LawNameNormalizer;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertMap;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 客户 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
public class LawClientServiceImpl implements LawClientService {

    @Resource
    private LawClientMapper clientMapper;
    @Resource
    private LawClientContactMapper clientContactMapper;
    @Resource
    private LawClientFollowMapper clientFollowMapper;
    @Resource
    private LawCaseMapper caseMapper;

    @Resource
    private LawNoRedisDAO noRedisDAO;
    @Resource
    private LawDataScopeProvider dataScopeProvider;

    @Override
    public Long createClient(LawClientSaveReqVO createReqVO) {
        validateNameUnique(null, createReqVO.getName());
        LawClientDO client = BeanUtils.toBean(createReqVO, LawClientDO.class);
        client.setClientNo(noRedisDAO.generate(LawNoRedisDAO.CLIENT_NO_PREFIX));
        // 归一化名称，供利益冲突检索与查重使用
        client.setNameNormalized(normalizeName(createReqVO.getName(), createReqVO.getClientType()));
        client.setCaseCount(0);
        client.setTotalContractAmount(BigDecimal.ZERO);
        client.setTotalReceivedAmount(BigDecimal.ZERO);
        client.setBlacklist(Boolean.FALSE);
        client.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        clientMapper.insert(client);
        return client.getId();
    }

    @Override
    public void updateClient(LawClientSaveReqVO updateReqVO) {
        validateClientExists(updateReqVO.getId());
        validateNameUnique(updateReqVO.getId(), updateReqVO.getName());
        LawClientDO client = BeanUtils.toBean(updateReqVO, LawClientDO.class);
        client.setNameNormalized(normalizeName(updateReqVO.getName(), updateReqVO.getClientType()));
        clientMapper.updateById(client);
    }

    private String normalizeName(String name, Integer clientType) {
        return LawClientTypeEnum.isPerson(clientType)
                ? LawNameNormalizer.normalize(name) : LawNameNormalizer.normalizeCompany(name);
    }

    private void validateNameUnique(Long id, String name) {
        LawClientDO client = clientMapper.selectByName(name);
        if (client != null && !Objects.equals(client.getId(), id)) {
            throw exception(CLIENT_NAME_DUPLICATE);
        }
    }

    @Override
    public void deleteClient(Long id) {
        validateClientExists(id);
        // 已关联案件的客户不允许删除，保证案件档案完整
        if (caseMapper.selectCountByClientId(id) > 0) {
            throw exception(CLIENT_DELETE_FAIL_CASE_EXISTS);
        }
        clientMapper.deleteById(id);
        clientContactMapper.deleteByClientId(id);
        clientFollowMapper.deleteByClientId(id);
    }

    @Override
    public void updateBlacklist(Long id, Boolean blacklist, String reason) {
        validateClientExists(id);
        clientMapper.updateById(new LawClientDO().setId(id)
                .setBlacklist(blacklist).setBlacklistReason(reason));
    }

    @Override
    public void transferClient(Long id, Long ownerUserId) {
        validateClientExists(id);
        clientMapper.updateById(new LawClientDO().setId(id).setOwnerUserId(ownerUserId));
    }

    private LawClientDO validateClientExists(Long id) {
        LawClientDO client = clientMapper.selectById(id);
        if (client == null) {
            throw exception(CLIENT_NOT_EXISTS);
        }
        return client;
    }

    @Override
    public LawClientDO getClient(Long id) {
        return clientMapper.selectById(id);
    }

    @Override
    public PageResult<LawClientDO> getClientPage(LawClientPageReqVO pageReqVO) {
        return clientMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawClientDO> getClientList(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return Collections.emptyList();
        }
        return clientMapper.selectListByIds(ids);
    }

    @Override
    public Map<Long, LawClientDO> getClientMap(Collection<Long> ids) {
        return convertMap(getClientList(ids), LawClientDO::getId);
    }

    // ========== 联系人 ==========

    @Override
    public Long createContact(LawClientContactDO contact) {
        validateClientExists(contact.getClientId());
        contact.setId(null);
        clientContactMapper.insert(contact);
        return contact.getId();
    }

    @Override
    public void updateContact(LawClientContactDO contact) {
        if (clientContactMapper.selectById(contact.getId()) == null) {
            throw exception(CLIENT_CONTACT_NOT_EXISTS);
        }
        clientContactMapper.updateById(contact);
    }

    @Override
    public void deleteContact(Long id) {
        if (clientContactMapper.selectById(id) == null) {
            throw exception(CLIENT_CONTACT_NOT_EXISTS);
        }
        clientContactMapper.deleteById(id);
    }

    @Override
    public List<LawClientContactDO> getContactListByClientId(Long clientId) {
        return clientContactMapper.selectListByClientId(clientId);
    }

    // ========== 跟进记录 ==========

    @Override
    public Long createFollow(LawClientFollowDO follow, Long userId) {
        validateClientExists(follow.getClientId());
        follow.setId(null);
        follow.setUserId(userId);
        if (follow.getFollowTime() == null) {
            follow.setFollowTime(LocalDateTime.now());
        }
        clientFollowMapper.insert(follow);
        // 回写客户的最后跟进时间
        clientMapper.updateById(new LawClientDO().setId(follow.getClientId())
                .setLastFollowTime(follow.getFollowTime()));
        return follow.getId();
    }

    @Override
    public void deleteFollow(Long id) {
        if (clientFollowMapper.selectById(id) == null) {
            throw exception(CLIENT_FOLLOW_NOT_EXISTS);
        }
        clientFollowMapper.deleteById(id);
    }

    @Override
    public PageResult<LawClientFollowDO> getFollowPage(PageParam pageParam, Long clientId) {
        return clientFollowMapper.selectPageByClientId(pageParam, clientId);
    }

}
