package cn.iocoder.yudao.module.law.dal.dataobject.client;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 客户跟进记录 DO
 *
 * @author 芋道源码
 */
@TableName("law_client_follow")
@KeySequence("law_client_follow_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawClientFollowDO extends TenantBaseDO {

    /**
     * 跟进编号
     */
    @TableId
    private Long id;
    /**
     * 客户编号
     */
    private Long clientId;
    /**
     * 关联案件编号，可为空
     */
    private Long caseId;
    /**
     * 跟进方式：1-电话 2-微信 3-邮件 4-来访 5-拜访 6-会议
     */
    private Integer followType;
    /**
     * 跟进内容
     */
    private String content;
    /**
     * 跟进时间
     */
    private LocalDateTime followTime;
    /**
     * 跟进人用户编号
     */
    private Long userId;
    /**
     * 下次跟进时间
     */
    private LocalDateTime nextTime;
    /**
     * 附件 URL（多个以逗号分隔）
     */
    private String attachments;

}
