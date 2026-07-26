package cn.iocoder.yudao.module.law.dal.dataobject.doc;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 文档版本 DO
 *
 * 每次更新文档都保留历史版本，支持版本对比与回滚，满足卷宗留痕要求。
 *
 * @author 芋道源码
 */
@TableName("law_doc_version")
@KeySequence("law_doc_version_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawDocVersionDO extends TenantBaseDO {

    /**
     * 版本编号
     */
    @TableId
    private Long id;
    /**
     * 文档编号
     */
    private Long fileId;
    /**
     * 版本号
     */
    private Integer version;
    /**
     * 文件名称
     */
    private String name;
    /**
     * 文件访问 URL
     */
    private String url;
    /**
     * 文件大小（字节）
     */
    private Long size;
    /**
     * 文件 MD5
     */
    private String fileHash;
    /**
     * 上传人用户编号
     */
    private Long userId;
    /**
     * 版本说明
     */
    private String changeLog;

}
