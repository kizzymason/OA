package cn.iocoder.yudao.module.law.framework.datapermission.core;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Set;

/**
 * 律所数据范围（总分所可见范围的计算结果）
 *
 * 由 {@link LawDataScopeProvider} 依据当前登录用户的人事档案（所属分所 + 数据范围配置）解析得到，
 * 最终由 {@link LawOfficeDataPermissionRule} 翻译为 SQL 的 office_id 过滤条件。
 *
 * @author 芋道源码
 */
@Data
@Accessors(chain = true)
public class LawDataScope implements Serializable {

    /**
     * 是否可查看全所数据
     *
     * true 时不追加任何 office_id 条件，即总所视角，可查看所有分所数据
     */
    private Boolean all;

    /**
     * 可查看的分所编号集合
     *
     * 当 {@link #all} 为 false 时生效，最终生成 office_id IN (...) 条件
     */
    private Set<Long> officeIds;

    /**
     * 是否仅可查看本人负责的数据
     *
     * true 时，除 office_id 条件外，再追加业务表的负责人字段 = 当前用户编号
     */
    private Boolean self;

    /**
     * 当前用户编号
     */
    private Long userId;

    /**
     * 当前用户所属分所编号
     */
    private Long officeId;

}
