package cn.iocoder.yudao.module.law.dal.dataobject.finance;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.finance.LawFinSubjectTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 会计科目 DO
 *
 * 全所统一科目表，不做分所隔离，保证各分所账务口径一致、可合并报表。
 *
 * @author 芋道源码
 */
@TableName("law_fin_subject")
@KeySequence("law_fin_subject_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawFinSubjectDO extends TenantBaseDO {

    public static final Long PARENT_ID_ROOT = 0L;

    /**
     * 科目编号
     */
    @TableId
    private Long id;
    /**
     * 上级科目编号
     */
    private Long parentId;
    /**
     * 科目编码，例如 1001、6602
     */
    private String code;
    /**
     * 科目名称，例如 库存现金、管理费用
     */
    private String name;
    /**
     * 科目类别
     *
     * 枚举 {@link LawFinSubjectTypeEnum}
     */
    private Integer subjectType;
    /**
     * 余额方向：true-借方 false-贷方
     */
    private Boolean debitDirection;
    /**
     * 科目级次
     */
    private Integer level;
    /**
     * 是否末级科目（只有末级科目可用于记账）
     */
    private Boolean leafFlag;
    /**
     * 助记码
     */
    private String mnemonicCode;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 状态
     */
    private Integer status;

}
