package cn.iocoder.yudao.module.law.dal.dataobject.seal;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.seal.LawSealUseTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 用印记录 DO
 *
 * 每一次实际用印都留痕，含防伪校验码，可通过校验码在线核验该份文件用印的真实性。
 *
 * @author 芋道源码
 */
@TableName("law_seal_usage")
@KeySequence("law_seal_usage_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawSealUsageDO extends LawOfficeBaseDO {

    /**
     * 用印记录编号
     */
    @TableId
    private Long id;
    /**
     * 用章申请编号
     */
    private Long applyId;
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
     * 用章文件名称
     */
    private String fileName;
    /**
     * 盖章后文件 URL
     */
    private String sealedFileUrl;
    /**
     * 用章份数
     */
    private Integer copies;
    /**
     * 用印时间
     */
    private LocalDateTime useTime;
    /**
     * 用印执行人（印章保管人）用户编号
     */
    private Long operatorUserId;
    /**
     * 用章人（申请人）用户编号
     */
    private Long applyUserId;
    /**
     * 监督人用户编号
     */
    private Long supervisorUserId;
    /**
     * 防伪校验码，全局唯一
     */
    private String verifyCode;
    /**
     * 用印现场照片 URL（多个以逗号分隔）
     */
    private String photos;
    /**
     * 是否需归还（外带用章）
     */
    private Boolean needReturn;
    /**
     * 归还时间
     */
    private LocalDateTime returnTime;
    /**
     * 归还确认人用户编号
     */
    private Long returnConfirmUserId;
    /**
     * 备注
     */
    private String remark;

}
