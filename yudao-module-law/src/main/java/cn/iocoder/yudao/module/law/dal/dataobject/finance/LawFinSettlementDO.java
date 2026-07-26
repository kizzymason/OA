package cn.iocoder.yudao.module.law.dal.dataobject.finance;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 律师提成结算单 DO
 *
 * 律所最核心的分配机制：案件收入按【案源提成 + 办案提成 + 律所留存 + 分所留成】拆分。
 *
 * @author 芋道源码
 */
@TableName("law_fin_settlement")
@KeySequence("law_fin_settlement_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFinSettlementDO extends LawOfficeBaseDO {

    /**
     * 结算单编号
     */
    @TableId
    private Long id;
    /**
     * 单号
     */
    private String settlementNo;
    /**
     * 结算期间，格式 yyyy-MM
     */
    private String period;
    /**
     * 关联案件编号
     */
    private Long caseId;
    /**
     * 结算律师用户编号
     */
    private Long lawyerUserId;
    /**
     * 案件已收总金额（结算基数）
     */
    private BigDecimal receivedAmount;
    /**
     * 案件成本（已报销的代垫与办案费用）
     */
    private BigDecimal costAmount;
    /**
     * 税费
     */
    private BigDecimal taxAmount;
    /**
     * 可分配金额 = 已收 - 成本 - 税费
     */
    private BigDecimal distributableAmount;
    /**
     * 律所留存比例（%）
     */
    private BigDecimal firmRatio;
    /**
     * 律所留存金额
     */
    private BigDecimal firmAmount;
    /**
     * 分所留成比例（%）
     */
    private BigDecimal officeRatio;
    /**
     * 分所留成金额
     */
    private BigDecimal officeAmount;
    /**
     * 案源提成比例（%）
     */
    private BigDecimal sourceRatio;
    /**
     * 案源提成金额
     */
    private BigDecimal sourceAmount;
    /**
     * 案源律师用户编号
     */
    private Long sourceUserId;
    /**
     * 办案提成比例（%）
     */
    private BigDecimal lawyerRatio;
    /**
     * 办案提成金额（本次结算给该律师的金额）
     */
    private BigDecimal lawyerAmount;
    /**
     * 团队分配明细（JSON），记录各协办律师的分配比例与金额
     */
    private String teamDetail;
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
     * 是否已发放
     */
    private Boolean paid;
    /**
     * 付款单编号
     */
    private Long paymentId;
    /**
     * 备注
     */
    private String remark;

}
