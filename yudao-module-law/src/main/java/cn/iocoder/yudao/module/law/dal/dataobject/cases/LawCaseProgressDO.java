package cn.iocoder.yudao.module.law.dal.dataobject.cases;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 办案进展 DO
 *
 * 案件时间轴与在线协作的核心载体，支持进展记录、团队讨论与 @ 提醒。
 *
 * @author 芋道源码
 */
@TableName("law_case_progress")
@KeySequence("law_case_progress_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawCaseProgressDO extends TenantBaseDO {

    /**
     * 进展编号
     */
    @TableId
    private Long id;
    /**
     * 案件编号
     */
    private Long caseId;
    /**
     * 进展类型：1-办案进展 2-团队讨论 3-系统事件（状态变更、成员变动等）
     */
    private Integer progressType;
    /**
     * 进展节点，例如"已立案""已开庭""已收到判决书"
     */
    private String node;
    /**
     * 进展内容
     */
    private String content;
    /**
     * 发生时间
     */
    private LocalDateTime happenTime;
    /**
     * 记录人用户编号
     */
    private Long userId;
    /**
     * 附件 URL（多个以逗号分隔）
     */
    private String attachments;
    /**
     * 被 @ 提醒的用户编号（多个以逗号分隔）
     */
    private String mentionUserIds;
    /**
     * 父级进展编号，用于讨论盖楼回复
     */
    private Long parentId;
    /**
     * 是否对客户可见（客户端案件进度查询时使用）
     */
    private Boolean clientVisible;

}
