package cn.iocoder.yudao.module.law.dal.dataobject.seal;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.seal.LawSealTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDate;

/**
 * 印章台账 DO
 *
 * @author 芋道源码
 */
@TableName("law_seal")
@KeySequence("law_seal_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawSealDO extends LawOfficeBaseDO {

    /**
     * 印章编号
     */
    @TableId
    private Long id;
    /**
     * 印章名称
     */
    private String name;
    /**
     * 印章编码
     */
    private String code;
    /**
     * 印章类型
     *
     * 枚举 {@link LawSealTypeEnum}
     */
    private Integer sealType;
    /**
     * 电子印章图片 URL，用于在线盖章合成
     */
    private String imageUrl;
    /**
     * 保管人用户编号
     *
     * 审批流程中"印章保管人"节点的解析依据，也是现场用印的执行人
     */
    private Long keeperUserId;
    /**
     * 备用保管人用户编号
     */
    private Long backupKeeperUserId;
    /**
     * 存放位置
     */
    private String storageLocation;
    /**
     * 启用日期
     */
    private LocalDate enableDate;
    /**
     * 刻制备案号
     */
    private String recordNo;
    /**
     * 是否允许在线电子盖章
     */
    private Boolean allowOnline;
    /**
     * 是否允许外带
     */
    private Boolean allowTakeOut;
    /**
     * 累计用印次数
     */
    private Integer useCount;
    /**
     * 状态
     *
     * 枚举 {@link cn.iocoder.yudao.framework.common.enums.CommonStatusEnum}
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
