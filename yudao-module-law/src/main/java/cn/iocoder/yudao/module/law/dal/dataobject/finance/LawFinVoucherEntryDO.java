package cn.iocoder.yudao.module.law.dal.dataobject.finance;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 会计凭证分录 DO
 *
 * @author 芋道源码
 */
@TableName("law_fin_voucher_entry")
@KeySequence("law_fin_voucher_entry_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFinVoucherEntryDO extends TenantBaseDO {

    /**
     * 分录编号
     */
    @TableId
    private Long id;
    /**
     * 凭证编号
     */
    private Long voucherId;
    /**
     * 行号
     */
    private Integer lineNo;
    /**
     * 摘要
     */
    private String summary;
    /**
     * 会计科目编号
     */
    private Long subjectId;
    /**
     * 科目编码（快照）
     */
    private String subjectCode;
    /**
     * 科目名称（快照）
     */
    private String subjectName;
    /**
     * 借方金额
     */
    private BigDecimal debitAmount;
    /**
     * 贷方金额
     */
    private BigDecimal creditAmount;
    /**
     * 辅助核算：案件编号
     */
    private Long caseId;
    /**
     * 辅助核算：客户编号
     */
    private Long clientId;
    /**
     * 辅助核算：人员编号
     */
    private Long userId;
    /**
     * 辅助核算：分所编号（用于分所损益核算）
     */
    private Long entryOfficeId;

}
