package cn.iocoder.yudao.module.law.dal.dataobject.finance;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.finance.LawFinBillTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 收款单 DO
 *
 * @author 芋道源码
 */
@TableName("law_fin_receipt")
@KeySequence("law_fin_receipt_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFinReceiptDO extends LawOfficeBaseDO {

    /**
     * 收款单编号
     */
    @TableId
    private Long id;
    /**
     * 单号
     */
    private String receiptNo;
    /**
     * 业务类型
     *
     * 枚举 {@link LawFinBillTypeEnum}
     */
    private Integer billType;
    /**
     * 关联案件编号
     */
    private Long caseId;
    /**
     * 关联客户编号
     */
    private Long clientId;
    /**
     * 付款方名称
     */
    private String payerName;
    /**
     * 收款账户编号
     */
    private Long accountId;
    /**
     * 收款金额
     */
    private BigDecimal amount;
    /**
     * 收款日期
     */
    private LocalDate receiptDate;
    /**
     * 收款方式：1-银行转账 2-现金 3-支票 4-支付宝 5-微信 6-POS
     */
    private Integer payMethod;
    /**
     * 银行流水号
     */
    private String tradeNo;
    /**
     * 是否已开票
     */
    private Boolean invoiced;
    /**
     * 发票编号
     */
    private Long invoiceId;
    /**
     * 经办人用户编号
     */
    private Long operatorUserId;
    /**
     * 凭证编号（入账后回写）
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
