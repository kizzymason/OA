package cn.iocoder.yudao.module.law.dal.dataobject.finance;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.finance.LawFinAccountTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 财务账户（出纳） DO
 *
 * @author 芋道源码
 */
@TableName("law_fin_account")
@KeySequence("law_fin_account_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFinAccountDO extends LawOfficeBaseDO {

    /**
     * 账户编号
     */
    @TableId
    private Long id;
    /**
     * 账户编码
     */
    private String accountNo;
    /**
     * 账户名称
     */
    private String name;
    /**
     * 账户类型
     *
     * 枚举 {@link LawFinAccountTypeEnum}
     */
    private Integer accountType;
    /**
     * 开户行
     */
    private String bankName;
    /**
     * 银行账号
     */
    private String bankAccount;
    /**
     * 户名
     */
    private String accountHolder;
    /**
     * 期初余额
     */
    private BigDecimal initialBalance;
    /**
     * 当前余额
     */
    private BigDecimal balance;
    /**
     * 出纳（账户管理人）用户编号
     */
    private Long cashierUserId;
    /**
     * 是否默认账户
     */
    private Boolean defaultFlag;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
