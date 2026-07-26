package cn.iocoder.yudao.module.law.framework.datapermission.core;

/**
 * 律所数据范围的解析器
 *
 * 之所以抽象为接口，是为了让 {@link LawOfficeDataPermissionRule} 不直接依赖 Service 层，
 * 避免"数据权限规则 → Service → Mapper → 数据权限规则"的循环依赖。
 *
 * @author 芋道源码
 */
public interface LawDataScopeProvider {

    /**
     * 获得指定用户的律所数据范围
     *
     * @param userId 用户编号
     * @return 数据范围。若用户未绑定人事档案，返回 null
     */
    LawDataScope getDataScope(Long userId);

    /**
     * 获得当前登录用户所属的分所编号
     *
     * 业务表新增时用于填充 office_id，是总分所数据归属的唯一入口。
     *
     * @return 分所编号
     * @throws cn.iocoder.yudao.framework.common.exception.ServiceException 当前用户未绑定人事档案时抛出
     */
    Long getLoginUserOfficeId();

    /**
     * 获得指定用户所属的分所编号
     *
     * @param userId 用户编号
     * @return 分所编号，未绑定人事档案时返回 null
     */
    Long getUserOfficeId(Long userId);

}
