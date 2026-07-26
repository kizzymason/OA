package cn.iocoder.yudao.module.law.dal.dataobject.doc;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.doc.LawDocOperateTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 文档操作日志（卷宗借阅留痕） DO
 *
 * 律师业务档案涉及当事人隐私，谁在何时查看/下载了哪份卷宗必须可追溯。
 *
 * @author 芋道源码
 */
@TableName("law_doc_log")
@KeySequence("law_doc_log_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawDocLogDO extends TenantBaseDO {

    /**
     * 日志编号
     */
    @TableId
    private Long id;
    /**
     * 文档编号
     */
    private Long fileId;
    /**
     * 文档名称（快照）
     */
    private String fileName;
    /**
     * 操作类型
     *
     * 枚举 {@link LawDocOperateTypeEnum}
     */
    private Integer operateType;
    /**
     * 操作人用户编号
     */
    private Long userId;
    /**
     * 操作人姓名（快照）
     */
    private String userName;
    /**
     * 操作 IP
     */
    private String userIp;
    /**
     * 操作说明
     */
    private String remark;

}
