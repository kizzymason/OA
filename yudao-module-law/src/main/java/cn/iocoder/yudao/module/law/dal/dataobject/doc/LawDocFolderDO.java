package cn.iocoder.yudao.module.law.dal.dataobject.doc;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.doc.LawDocSecretLevelEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 卷宗目录 DO
 *
 * 支持两类目录树：
 * 1. 案件卷宗：每个案件自动生成标准卷宗结构（委托材料/证据材料/法律文书/庭审记录 等）
 * 2. 公共文档：分所共享的行政、模板类目录
 *
 * @author 芋道源码
 */
@TableName("law_doc_folder")
@KeySequence("law_doc_folder_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawDocFolderDO extends LawOfficeBaseDO {

    /**
     * 根目录的父级编号
     */
    public static final Long PARENT_ID_ROOT = 0L;

    /**
     * 目录编号
     */
    @TableId
    private Long id;
    /**
     * 上级目录编号
     */
    private Long parentId;
    /**
     * 目录名称
     */
    private String name;
    /**
     * 目录全路径，例如 /2026民初1234/证据材料
     *
     * 冗余存储，便于面包屑展示与子树批量查询
     */
    private String path;
    /**
     * 归属类型：1-案件卷宗 2-客户档案 3-公共文档 4-个人文档
     */
    private Integer bizType;
    /**
     * 归属业务编号（案件编号 / 客户编号）
     */
    private Long bizId;
    /**
     * 密级
     *
     * 枚举 {@link LawDocSecretLevelEnum}
     */
    private Integer secretLevel;
    /**
     * 是否系统内置目录（标准卷宗结构，不允许删除）
     */
    private Boolean systemFlag;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 备注
     */
    private String remark;

}
