package cn.iocoder.yudao.module.law.dal.dataobject.notice;

import cn.iocoder.yudao.framework.mybatis.core.type.LongListTypeHandler;
import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.notice.LawNoticeScopeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 律所通知公告 DO
 *
 * 支持全所 / 分所 / 部门 / 指定人员多维度发布范围，因此不做分所数据权限隔离，
 * 可见性完全由 scope + 目标编号决定（总所发全所通知时，各分所均可见）。
 *
 * @author 芋道源码
 */
@TableName(value = "law_notice", autoResultMap = true)
@KeySequence("law_notice_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawNoticeDO extends TenantBaseDO {

    /**
     * 通知编号
     */
    @TableId
    private Long id;
    /**
     * 标题
     */
    private String title;
    /**
     * 通知类型，对应字典 law_notice_type：行政通知/业务通知/制度发布/会议通知/学习培训
     */
    private Integer noticeType;
    /**
     * 正文（HTML）
     */
    private String content;
    /**
     * 摘要
     */
    private String summary;
    /**
     * 发布范围
     *
     * 枚举 {@link LawNoticeScopeEnum}
     */
    private Integer scope;
    /**
     * 发布的分所编号数组，scope=OFFICE 时生效
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> officeIds;
    /**
     * 发布的部门编号数组，scope=DEPT 时生效
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> deptIds;
    /**
     * 发布的用户编号数组，scope=USER 时生效
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> userIds;
    /**
     * 发布的角色编号数组，scope=ROLE 时生效
     */
    @TableField(typeHandler = LongListTypeHandler.class)
    private List<Long> roleIds;
    /**
     * 发布分所编号（发布者所属分所）
     */
    private Long publishOfficeId;
    /**
     * 发布人用户编号
     */
    private Long publishUserId;
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    /**
     * 是否置顶
     */
    private Boolean topFlag;
    /**
     * 是否需要已读回执
     */
    private Boolean needReceipt;
    /**
     * 是否推送站内信
     */
    private Boolean pushMessage;
    /**
     * 应读人数
     */
    private Integer totalCount;
    /**
     * 已读人数
     */
    private Integer readCount;
    /**
     * 附件 URL（多个以逗号分隔）
     */
    private String attachments;
    /**
     * 生效开始时间
     */
    private LocalDateTime startTime;
    /**
     * 生效结束时间
     */
    private LocalDateTime endTime;
    /**
     * 状态：0-草稿 1-已发布 2-已撤回
     */
    private Integer status;

}
