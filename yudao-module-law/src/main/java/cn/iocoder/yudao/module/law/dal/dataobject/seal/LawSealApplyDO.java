package cn.iocoder.yudao.module.law.dal.dataobject.seal;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.LawAuditStatusEnum;
import cn.iocoder.yudao.module.law.enums.seal.LawSealUseTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 用章申请 DO
 *
 * @author 芋道源码
 */
@TableName("law_seal_apply")
@KeySequence("law_seal_apply_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawSealApplyDO extends LawOfficeBaseDO {

    /**
     * 申请编号
     */
    @TableId
    private Long id;
    /**
     * 申请单号，例如 YZ-2026-0001
     */
    private String applyNo;
    /**
     * 印章编号
     */
    private Long sealId;
    /**
     * 印章名称（快照）
     */
    private String sealName;
    /**
     * 用章方式
     *
     * 枚举 {@link LawSealUseTypeEnum}
     */
    private Integer useType;
    /**
     * 申请人用户编号
     */
    private Long applyUserId;
    /**
     * 申请人部门编号
     */
    private Long applyDeptId;
    /**
     * 申请时间
     */
    private LocalDateTime applyTime;
    /**
     * 文件名称/用章事项
     */
    private String fileName;
    /**
     * 用章用途说明
     */
    private String purpose;
    /**
     * 关联案件编号
     */
    private Long caseId;
    /**
     * 关联客户编号
     */
    private Long clientId;
    /**
     * 文件份数
     */
    private Integer copies;
    /**
     * 用章次数上限
     */
    private Integer applyTimes;
    /**
     * 已用章次数
     */
    private Integer usedTimes;
    /**
     * 计划用章时间
     */
    private LocalDateTime planUseTime;
    /**
     * 外带归还时间（外带用章时必填）
     */
    private LocalDateTime planReturnTime;
    /**
     * 外带去向
     */
    private String takeOutPlace;
    /**
     * 是否紧急
     */
    private Boolean urgent;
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
     * 用印完成状态：0-未用印 1-部分用印 2-已完成 3-已作废
     */
    private Integer useStatus;
    /**
     * 备注
     */
    private String remark;

}
