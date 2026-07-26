package cn.iocoder.yudao.module.law.dal.dataobject.client;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 客户联系人 DO
 *
 * @author 芋道源码
 */
@TableName("law_client_contact")
@KeySequence("law_client_contact_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawClientContactDO extends TenantBaseDO {

    /**
     * 联系人编号
     */
    @TableId
    private Long id;
    /**
     * 客户编号
     */
    private Long clientId;
    /**
     * 姓名
     */
    private String name;
    /**
     * 职务
     */
    private String post;
    /**
     * 部门
     */
    private String dept;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 座机
     */
    private String telephone;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 微信
     */
    private String wechat;
    /**
     * 是否主要联系人
     */
    private Boolean primaryFlag;
    /**
     * 备注
     */
    private String remark;

}
