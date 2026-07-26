package cn.iocoder.yudao.module.law.dal.dataobject.finance;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.finance.LawFinBillTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 付款单 DO
 *
 * @author 芋道源码
 */
@TableName("law_fin_payment")
@KeySequence("law_fin_payment_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFinPaymentDO extends LawOfficeBaseDO {

    /**
     * 付款单编号
     */
    @TableId
    private Long id;
    /**
     * 单号
     */
    private String paymentNo;
    /**
     * 业务类型
     *
     * 枚举 {@link LawFinBillTypeEnum}
     */
    private Integer billType;
    /**
     * 来源单据类型：1-手工 2-报销单 3-结算单
     */
    private Integer sourceType;
    /**
     * 来源单据编号
     */
    private Long sourceId;
    /**
     * 关联案件编号
     */
    private Long caseId;
    /**
     * 收款方名称
     */
    private String payeeName;
    /**
     * 收款方账号
     */
    private String payeeAccount;
    /**
     * 收款方开户行
     */
    private String payeeBank;
    /**
     * 付款账户编号
     */
    private Long accountId;
    /**
     * 付款金额
     */
    private BigDecimal amount;
    /**
     * 付款日期
     */
    private LocalDate paymentDate;
    /**
     * 付款方式：1-银行转账 2-现金 3-支票 4-支付宝 5-微信
     */
    private Integer payMethod;
    /**
     * 银行流水号
     */
    private String tradeNo;
    /**
     * 审批状态
     *
     * 枚举 {@link LawAuditStatusEnum}
     */
    private Integer status;
    /**
     * 流程实例编号
     */
    private Long flowInstanceId;
    /**
     * 是否已付款
     */
    private Boolean paid;
    /**
     * 出纳（付款执行人）用户编号
     */
    private Long cashierUserId;
    /**
     * 凭证编号
     */
    private Long voucherId;
    /**
     * 附件 URL
     */
    private String attachments;
    /**
     * 摘要
     */
    private String summary;
    /**
     * 备注
     */
    private String remark;

}
