package cn.iocoder.yudao.module.law.dal.dataobject.seal;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 用章申请附件（待盖章文件） DO
 *
 * @author 芋道源码
 */
@TableName("law_seal_apply_file")
@KeySequence("law_seal_apply_file_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawSealApplyFileDO extends TenantBaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 用章申请编号
     */
    private Long applyId;
    /**
     * 文件名称
     */
    private String name;
    /**
     * 原始文件 URL
     */
    private String url;
    /**
     * 文件大小（字节）
     */
    private Long size;
    /**
     * 盖章后的文件 URL（在线盖章生成）
     */
    private String sealedUrl;
    /**
     * 盖章页码
     */
    private Integer sealPage;
    /**
     * 盖章位置 X 坐标（相对页面宽度的百分比 0-100）
     */
    private java.math.BigDecimal sealX;
    /**
     * 盖章位置 Y 坐标（相对页面高度的百分比 0-100）
     */
    private java.math.BigDecimal sealY;
    /**
     * 印章缩放比例（%）
     */
    private Integer sealScale;
    /**
     * 是否骑缝章
     */
    private Boolean acrossPage;
    /**
     * 是否已盖章
     */
    private Boolean sealed;

}
