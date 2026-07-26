package cn.iocoder.yudao.module.law.dal.dataobject.doc;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.doc.LawDocPermissionEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 文档授权共享 DO
 *
 * 支持按用户 / 角色 / 分所维度授权，实现跨团队、跨分所的受控协作。
 *
 * @author 芋道源码
 */
@TableName("law_doc_share")
@KeySequence("law_doc_share_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawDocShareDO extends TenantBaseDO {

    /**
     * 授权编号
     */
    @TableId
    private Long id;
    /**
     * 授权对象类型：1-文档 2-目录
     */
    private Integer targetType;
    /**
     * 授权对象编号
     */
    private Long targetId;
    /**
     * 被授权主体类型：1-用户 2-角色 3-分所 4-部门
     */
    private Integer principalType;
    /**
     * 被授权主体编号
     */
    private Long principalId;
    /**
     * 权限级别
     *
     * 枚举 {@link LawDocPermissionEnum}
     */
    private Integer permission;
    /**
     * 授权到期时间，为空表示长期有效
     */
    private LocalDateTime expireTime;
    /**
     * 授权人用户编号
     */
    private Long grantUserId;
    /**
     * 授权说明
     */
    private String remark;

}
