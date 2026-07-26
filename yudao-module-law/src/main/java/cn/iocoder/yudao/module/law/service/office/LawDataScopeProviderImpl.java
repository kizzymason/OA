package cn.iocoder.yudao.module.law.service.office;

import cn.iocoder.yudao.framework.datapermission.core.util.DataPermissionUtils;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawStaffDO;
import cn.iocoder.yudao.module.law.dal.mysql.admin.LawStaffMapper;
import cn.iocoder.yudao.module.law.enums.office.LawDataScopeEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScope;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawOfficeContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.STAFF_OFFICE_NOT_BIND;

/**
 * 律所数据范围解析器实现类
 *
 * 依据用户人事档案上的【所属分所 + 数据范围】，计算其在总分所架构下可见的分所集合。
 *
 * <p><b>关键实现细节</b>：本类的查询必须包裹在 {@link DataPermissionUtils#executeIgnore} 与
 * {@link LawOfficeContextHolder#executeIgnore} 中。因为 law_staff、law_office 自身也是
 * 受分所数据权限管控的表，若不忽略，将形成
 * "数据权限规则 → 本解析器 → 查询 law_staff → 数据权限规则" 的无限递归。
 *
 * @author 芋道源码
 */
@Service
@Slf4j
public class LawDataScopeProviderImpl implements LawDataScopeProvider {

    @Resource
    private LawStaffMapper staffMapper;
    @Resource
    private LawOfficeService officeService;

    @Override
    public LawDataScope getDataScope(Long userId) {
        if (userId == null) {
            return null;
        }
        // 忽略数据权限，避免递归；租户隔离依旧生效
        LawStaffDO staff = queryStaffIgnorePermission(userId);
        if (staff == null) {
            return null;
        }
        LawDataScope dataScope = new LawDataScope()
                .setUserId(userId)
                .setOfficeId(staff.getOfficeId())
                .setSelf(Boolean.FALSE)
                .setAll(Boolean.FALSE);

        Integer scope = staff.getDataScope() == null
                ? LawDataScopeEnum.OFFICE.getScope() : staff.getDataScope();
        // 情况一：全所可见（总所主任、管委会、总所职能部门）
        if (LawDataScopeEnum.isAll(scope)) {
            return dataScope.setAll(Boolean.TRUE);
        }
        // 情况二：本所及下属分所
        if (LawDataScopeEnum.OFFICE_AND_CHILD.getScope().equals(scope)) {
            return dataScope.setOfficeIds(queryChildOfficeIdsIgnorePermission(staff.getOfficeId()));
        }
        // 情况三：仅本分所
        if (LawDataScopeEnum.OFFICE.getScope().equals(scope)) {
            return dataScope.setOfficeIds(singleton(staff.getOfficeId()));
        }
        // 情况四：仅本人负责的数据
        return dataScope.setOfficeIds(singleton(staff.getOfficeId())).setSelf(Boolean.TRUE);
    }

    @Override
    public Long getLoginUserOfficeId() {
        Long userId = getLoginUserId();
        Long officeId = getUserOfficeId(userId);
        if (officeId == null) {
            throw exception(STAFF_OFFICE_NOT_BIND);
        }
        return officeId;
    }

    @Override
    public Long getUserOfficeId(Long userId) {
        if (userId == null) {
            return null;
        }
        LawStaffDO staff = queryStaffIgnorePermission(userId);
        return staff == null ? null : staff.getOfficeId();
    }

    private LawStaffDO queryStaffIgnorePermission(Long userId) {
        return DataPermissionUtils.executeIgnore(
                () -> LawOfficeContextHolder.executeIgnore(() -> staffMapper.selectByUserId(userId)));
    }

    private Set<Long> queryChildOfficeIdsIgnorePermission(Long officeId) {
        if (officeId == null) {
            return Collections.emptySet();
        }
        return DataPermissionUtils.executeIgnore(
                () -> LawOfficeContextHolder.executeIgnore(() -> officeService.getChildOfficeIds(officeId)));
    }

    private static Set<Long> singleton(Long officeId) {
        return officeId == null ? Collections.emptySet() : Collections.singleton(officeId);
    }

}
