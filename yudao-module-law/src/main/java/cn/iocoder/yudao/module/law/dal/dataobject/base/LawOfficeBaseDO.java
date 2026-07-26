package cn.iocoder.yudao.module.law.dal.dataobject.base;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 律所业务表的基类
 *
 * 在框架多租户 {@link TenantBaseDO#getTenantId()} 之上，扩展【分所编号】维度，
 * 构成"租户（律所） → 分所"的两级数据模型，支撑总分所架构：
 * <ul>
 *     <li>tenant_id：不同律所之间硬隔离</li>
 *     <li>office_id：同一律所内，总所可见全部分所，分所仅可见本所</li>
 * </ul>
 *
 * office_id 由 Service 层在新增时通过 LawDataScopeProvider#getLoginUserOfficeId() 显式赋值，
 * 不使用 MyBatis Plus 自动填充，避免与框架已注册的 DefaultDBFieldHandler 冲突。
 *
 * @author 芋道源码
 */
@Data
@EqualsAndHashCode(callSuper = true)
public abstract class LawOfficeBaseDO extends TenantBaseDO {

    /**
     * 分所编号
     *
     * 关联 LawOfficeDO 的 id 字段
     */
    private Long officeId;

}
