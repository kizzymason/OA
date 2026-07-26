package cn.iocoder.yudao.module.law.dal.dataobject.doc;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.doc.LawDocSecretLevelEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 卷宗文档 DO
 *
 * @author 芋道源码
 */
@TableName("law_doc_file")
@KeySequence("law_doc_file_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawDocFileDO extends LawOfficeBaseDO {

    /**
     * 文档编号
     */
    @TableId
    private Long id;
    /**
     * 所属目录编号
     */
    private Long folderId;
    /**
     * 归属类型：1-案件卷宗 2-客户档案 3-公共文档 4-个人文档
     */
    private Integer bizType;
    /**
     * 归属业务编号
     */
    private Long bizId;
    /**
     * 文档名称
     */
    private String name;
    /**
     * 文档类型，对应字典 law_doc_type，例如 起诉状/证据/判决书/委托合同
     */
    private Integer docType;
    /**
     * 文件后缀
     */
    private String suffix;
    /**
     * 文件大小（字节）
     */
    private Long size;
    /**
     * 文件访问 URL
     */
    private String url;
    /**
     * 文件内容 MD5，用于秒传与重复文件识别
     */
    private String fileHash;
    /**
     * 当前版本号
     */
    private Integer version;
    /**
     * 密级
     *
     * 枚举 {@link LawDocSecretLevelEnum}
     */
    private Integer secretLevel;
    /**
     * 归属人（上传人/负责人）用户编号
     */
    private Long ownerUserId;
    /**
     * 锁定人用户编号，非空表示正被编辑
     */
    private Long lockUserId;
    /**
     * 锁定时间
     */
    private LocalDateTime lockTime;
    /**
     * 下载次数
     */
    private Integer downloadCount;
    /**
     * 查看次数
     */
    private Integer viewCount;
    /**
     * 是否已归档（归档后只读）
     */
    private Boolean archived;
    /**
     * 标签（多个以逗号分隔），便于检索
     */
    private String tags;
    /**
     * 备注/摘要
     */
    private String remark;

}
