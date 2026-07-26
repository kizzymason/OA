package cn.iocoder.yudao.module.law.dal.dataobject.finance;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.finance.LawFinVoucherStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 会计凭证 DO
 *
 * @author 芋道源码
 */
@TableName("law_fin_voucher")
@KeySequence("law_fin_voucher_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFinVoucherDO extends LawOfficeBaseDO {

    /**
     * 凭证编号
     */
    @TableId
    private Long id;
    /**
     * 会计期间，格式 yyyy-MM
     */
    private String period;
    /**
     * 凭证字，例如 记、收、付、转
     */
    private String voucherWord;
    /**
     * 凭证号，同一期间内递增
     */
    private Integer voucherNo;
    /**
     * 记账日期
     */
    private LocalDate voucherDate;
    /**
     * 摘要
     */
    private String summary;
    /**
     * 借方合计
     */
    private BigDecimal debitTotal;
    /**
     * 贷方合计
     */
    private BigDecimal creditTotal;
    /**
     * 附单据数
     */
    private Integer attachmentCount;
    /**
     * 来源类型：1-手工录入 2-报销单 3-收款单 4-付款单 5-结算单
     */
    private Integer sourceType;
    /**
     * 来源单据编号
     */
    private Long sourceId;
    /**
     * 制单人用户编号
     */
    private Long makerUserId;
    /**
     * 审核人用户编号
     */
    private Long auditorUserId;
    /**
     * 审核时间
     */
    private LocalDateTime auditTime;
    /**
     * 记账人用户编号
     */
    private Long posterUserId;
    /**
     * 记账时间
     */
    private LocalDateTime postTime;
    /**
     * 状态
     *
     * 枚举 {@link LawFinVoucherStatusEnum}
     */
    private Integer status;
    /**
     * 红冲的原凭证编号
     */
    private Long reverseVoucherId;
    /**
     * 备注
     */
    private String remark;

}
