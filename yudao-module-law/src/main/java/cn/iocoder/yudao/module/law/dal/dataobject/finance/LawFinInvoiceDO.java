package cn.iocoder.yudao.module.law.dal.dataobject.finance;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 发票 DO
 *
 * @author 芋道源码
 */
@TableName("law_fin_invoice")
@KeySequence("law_fin_invoice_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFinInvoiceDO extends LawOfficeBaseDO {

    /**
     * 发票编号
     */
    @TableId
    private Long id;
    /**
     * 申请单号
     */
    private String applyNo;
    /**
     * 关联案件编号
     */
    private Long caseId;
    /**
     * 关联客户编号
     */
    private Long clientId;
    /**
     * 关联收款单编号
     */
    private Long receiptId;
    /**
     * 发票类型：1-增值税普通发票 2-增值税专用发票 3-电子普通发票
     */
    private Integer invoiceType;
    /**
     * 发票抬头
     */
    private String title;
    /**
     * 纳税人识别号
     */
    private String taxNo;
    /**
     * 开户行及账号
     */
    private String bankInfo;
    /**
     * 地址电话
     */
    private String addressPhone;
    /**
     * 开票项目/服务名称
     */
    private String itemName;
    /**
     * 价税合计金额
     */
    private BigDecimal amount;
    /**
     * 税率（%）
     */
    private BigDecimal taxRate;
    /**
     * 税额
     */
    private BigDecimal taxAmount;
    /**
     * 发票号码
     */
    private String invoiceNo;
    /**
     * 发票代码
     */
    private String invoiceCode;
    /**
     * 开票日期
     */
    private LocalDate invoiceDate;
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
     * 开票状态：0-待开票 1-已开票 2-已作废 3-已红冲
     */
    private Integer invoiceStatus;
    /**
     * 申请人用户编号
     */
    private Long applyUserId;
    /**
     * 发票文件 URL
     */
    private String fileUrl;
    /**
     * 备注
     */
    private String remark;

}
