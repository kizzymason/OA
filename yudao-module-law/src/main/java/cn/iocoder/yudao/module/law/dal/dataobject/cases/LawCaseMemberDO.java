package cn.iocoder.yudao.module.law.dal.dataobject.cases;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.cases.LawCaseMemberRoleEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 案件团队成员 DO
 *
 * 案件级协作权限的载体：只有团队成员才能查看/编辑案件详情与卷宗，
 * 与分所数据权限共同构成"分所可见 + 案件授权"的双层控制。
 *
 * @author 芋道源码
 */
@TableName("law_case_member")
@KeySequence("law_case_member_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawCaseMemberDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 案件编号
     */
    private Long caseId;
    /**
     * 成员用户编号
     */
    private Long userId;
    /**
     * 办案角色
     *
     * 枚举 {@link LawCaseMemberRoleEnum}
     */
    private Integer memberRole;
    /**
     * 是否可编辑案件
     */
    private Boolean writePermission;
    /**
     * 创收分配比例（%），用于律师提成结算
     */
    private BigDecimal shareRatio;
    /**
     * 累计投入工时（小时），计时收费与绩效考核依据
     */
    private BigDecimal workHours;
    /**
     * 备注
     */
    private String remark;

}
