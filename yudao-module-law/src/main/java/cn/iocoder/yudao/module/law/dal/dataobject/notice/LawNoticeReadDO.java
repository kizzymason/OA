package cn.iocoder.yudao.module.law.dal.dataobject.notice;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 通知已读回执 DO
 *
 * @author 芋道源码
 */
@TableName("law_notice_read")
@KeySequence("law_notice_read_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawNoticeReadDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 通知编号
     */
    private Long noticeId;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 用户所属分所编号（用于按分所统计已读率）
     */
    private Long userOfficeId;
    /**
     * 是否已读
     */
    private Boolean readStatus;
    /**
     * 阅读时间
     */
    private LocalDateTime readTime;
    /**
     * 回执内容
     */
    private String receiptContent;

}
