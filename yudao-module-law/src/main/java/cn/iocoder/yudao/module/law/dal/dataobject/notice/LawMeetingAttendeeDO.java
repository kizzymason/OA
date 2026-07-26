package cn.iocoder.yudao.module.law.dal.dataobject.notice;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 会议参会人与签到 DO
 *
 * @author 芋道源码
 */
@TableName("law_meeting_attendee")
@KeySequence("law_meeting_attendee_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawMeetingAttendeeDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 会议编号
     */
    private Long meetingId;
    /**
     * 参会人用户编号
     */
    private Long userId;
    /**
     * 参会人所属分所编号
     */
    private Long userOfficeId;
    /**
     * 参会角色：1-普通参会 2-主持人 3-记录人 4-列席
     */
    private Integer attendeeRole;
    /**
     * 是否必须参加
     */
    private Boolean required;
    /**
     * 出席状态：0-未响应 1-已确认 2-已请假 3-已签到 4-缺席
     */
    private Integer attendStatus;
    /**
     * 签到时间
     */
    private LocalDateTime signTime;
    /**
     * 签到方式：1-手动 2-二维码 3-定位
     */
    private Integer signType;
    /**
     * 签到地点
     */
    private String signLocation;
    /**
     * 签到 IP
     */
    private String signIp;
    /**
     * 请假原因
     */
    private String leaveReason;
    /**
     * 备注
     */
    private String remark;

}
