package cn.iocoder.yudao.module.law.dal.dataobject.admin;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 考勤签到 DO
 *
 * @author 芋道源码
 */
@TableName("law_attendance")
@KeySequence("law_attendance_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawAttendanceDO extends LawOfficeBaseDO {

    /**
     * 考勤编号
     */
    @TableId
    private Long id;
    /**
     * 用户编号
     */
    private Long userId;
    /**
     * 考勤日期
     */
    private LocalDate attendanceDate;
    /**
     * 上班签到时间
     */
    private LocalDateTime signInTime;
    /**
     * 下班签退时间
     */
    private LocalDateTime signOutTime;
    /**
     * 签到地点
     */
    private String signInLocation;
    /**
     * 签退地点
     */
    private String signOutLocation;
    /**
     * 签到经度
     */
    private String signInLongitude;
    /**
     * 签到纬度
     */
    private String signInLatitude;
    /**
     * 考勤状态：1-正常 2-迟到 3-早退 4-缺卡 5-旷工 6-请假 7-出差 8-外勤
     */
    private Integer attendanceStatus;
    /**
     * 迟到分钟数
     */
    private Integer lateMinutes;
    /**
     * 早退分钟数
     */
    private Integer earlyMinutes;
    /**
     * 工作时长（小时）
     */
    private java.math.BigDecimal workHours;
    /**
     * 备注/异常说明
     */
    private String remark;

}
