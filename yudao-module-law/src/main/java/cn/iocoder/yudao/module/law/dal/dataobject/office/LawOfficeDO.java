package cn.iocoder.yudao.module.law.dal.dataobject.office;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.office.LawOfficeTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 律所分所（总分所组织架构） DO
 *
 * 一个租户 = 一家律师事务所，其下有且仅有一个 {@link LawOfficeTypeEnum#HEAD 总所}，
 * 总所之下可挂载多个分所，分所之下还可再设办公室 / 团队，形成组织树。
 *
 * @author 芋道源码
 */
@TableName("law_office")
@KeySequence("law_office_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawOfficeDO extends TenantBaseDO {

    /**
     * 总所的父级编号
     */
    public static final Long PARENT_ID_ROOT = 0L;

    /**
     * 分所编号
     */
    @TableId
    private Long id;
    /**
     * 上级分所编号
     *
     * 总所固定为 {@link #PARENT_ID_ROOT}
     */
    private Long parentId;
    /**
     * 分所名称，例如"北京总所""上海分所"
     */
    private String name;
    /**
     * 分所编码，用于案件编号、单据编号的前缀，例如 BJ、SH
     */
    private String code;
    /**
     * 分所类型
     *
     * 枚举 {@link LawOfficeTypeEnum}
     */
    private Integer type;
    /**
     * 分所主任的用户编号
     *
     * 用于审批流程中"分所主任"审批人的动态解析
     */
    private Long leaderUserId;
    /**
     * 执业许可证号
     */
    private String licenseNo;
    /**
     * 统一社会信用代码
     */
    private String creditCode;
    /**
     * 联系电话
     */
    private String phone;
    /**
     * 通讯地址
     */
    private String address;
    /**
     * 所在城市
     */
    private String city;
    /**
     * 成立日期
     */
    private java.time.LocalDate establishDate;
    /**
     * 显示顺序
     */
    private Integer sort;
    /**
     * 状态
     *
     * 枚举 {@link cn.iocoder.yudao.framework.common.enums.CommonStatusEnum}
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
