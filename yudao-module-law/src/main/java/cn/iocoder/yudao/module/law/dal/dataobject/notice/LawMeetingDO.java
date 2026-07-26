package cn.iocoder.yudao.module.law.dal.dataobject.notice;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.notice.LawMeetingStatusEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 律所会议 DO
 *
 * @author 芋道源码
 */
@TableName("law_meeting")
@KeySequence("law_meeting_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawMeetingDO extends LawOfficeBaseDO {

    /**
     * 会议编号
     */
    @TableId
    private Long id;
    /**
     * 会议主题
     */
    private String title;
    /**
     * 会议类型，对应字典 law_meeting_type：全所大会/合伙人会议/业务研讨/案件讨论/培训
     */
    private Integer meetingType;
    /**
     * 会议议题/议程
     */
    private String agenda;
    /**
     * 会议地点
     */
    private String location;
    /**
     * 是否线上会议
     */
    private Boolean online;
    /**
     * 线上会议链接
     */
    private String onlineUrl;
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
    /**
     * 主持人用户编号
     */
    private Long hostUserId;
    /**
     * 记录人用户编号
     */
    private Long recorderUserId;
    /**
     * 组织者用户编号
     */
    private Long organizerUserId;
    /**
     * 参会范围：1-全所 2-本分所 3-指定人员
     */
    private Integer attendeeScope;
    /**
     * 应到人数
     */
    private Integer totalCount;
    /**
     * 实到人数（签到统计）
     */
    private Integer signCount;
    /**
     * 请假人数
     */
    private Integer leaveCount;
    /**
     * 是否需要签到
     */
    private Boolean needSign;
    /**
     * 签到方式：1-手动签到 2-二维码签到 3-定位签到
     */
    private Integer signType;
    /**
     * 签到二维码内容/口令
     */
    private String signCode;
    /**
     * 签到开始时间
     */
    private LocalDateTime signStartTime;
    /**
     * 签到结束时间
     */
    private LocalDateTime signEndTime;
    /**
     * 会议纪要（HTML）
     */
    private String minutes;
    /**
     * 纪要发布时间
     */
    private LocalDateTime minutesTime;
    /**
     * 附件 URL（多个以逗号分隔）
     */
    private String attachments;
    /**
     * 会议状态
     *
     * 枚举 {@link LawMeetingStatusEnum}
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
