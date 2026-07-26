package cn.iocoder.yudao.module.law.dal.dataobject.expense;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 费用报销单 DO
 *
 * 报销走"标准化可自定义"审批流程：按金额区间自动路由到不同审批层级。
 *
 * @author 芋道源码
 */
@TableName("law_expense")
@KeySequence("law_expense_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawExpenseDO extends LawOfficeBaseDO {

    /**
     * 报销单编号
     */
    @TableId
    private Long id;
    /**
     * 报销单号，例如 BX-2026-0001
     */
    private String expenseNo;
    /**
     * 报销事由
     */
    private String title;
    /**
     * 申请人用户编号
     */
    private Long applyUserId;
    /**
     * 申请人部门编号
     */
    private Long applyDeptId;
    /**
     * 申请日期
     */
    private LocalDate applyDate;
    /**
     * 关联案件编号，可为空
     *
     * 关联后该笔费用计入案件成本，参与案件利润核算
     */
    private Long caseId;
    /**
     * 关联客户编号，可为空（可向客户二次收取的代垫费用）
     */
    private Long clientId;
    /**
     * 是否可向客户转嫁（代垫费用）
     */
    private Boolean chargeToClient;
    /**
     * 报销总金额
     */
    private BigDecimal totalAmount;
    /**
     * 核定金额（审批过程中可调减）
     */
    private BigDecimal approvedAmount;
    /**
     * 收款账户名
     */
    private String payeeName;
    /**
     * 收款账号
     */
    private String payeeAccount;
    /**
     * 开户行
     */
    private String payeeBank;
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
     * 付款时间
     */
    private LocalDateTime payTime;
    /**
     * 付款单编号
     */
    private Long paymentId;
    /**
     * 会计凭证编号（入账后回写）
     */
    private Long voucherId;
    /**
     * 附件（票据扫描件）URL，多个以逗号分隔
     */
    private String attachments;
    /**
     * 备注
     */
    private String remark;

}
