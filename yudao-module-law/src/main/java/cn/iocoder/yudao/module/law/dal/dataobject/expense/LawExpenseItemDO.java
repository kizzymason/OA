package cn.iocoder.yudao.module.law.dal.dataobject.expense;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.expense.LawExpenseTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 报销明细 DO
 *
 * @author 芋道源码
 */
@TableName("law_expense_item")
@KeySequence("law_expense_item_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawExpenseItemDO extends TenantBaseDO {

    /**
     * 明细编号
     */
    @TableId
    private Long id;
    /**
     * 报销单编号
     */
    private Long expenseId;
    /**
     * 费用类型
     *
     * 枚举 {@link LawExpenseTypeEnum}
     */
    private Integer expenseType;
    /**
     * 会计科目编号，用于自动生成记账凭证
     */
    private Long subjectId;
    /**
     * 费用发生日期
     */
    private LocalDate expenseDate;
    /**
     * 费用说明
     */
    private String description;
    /**
     * 金额
     */
    private BigDecimal amount;
    /**
     * 税额
     */
    private BigDecimal taxAmount;
    /**
     * 发票号码
     */
    private String invoiceNo;
    /**
     * 发票张数
     */
    private Integer invoiceCount;
    /**
     * 票据附件 URL
     */
    private String attachments;
    /**
     * 备注
     */
    private String remark;

}
