package cn.iocoder.yudao.module.law.dal.dataobject.cases;

import cn.iocoder.yudao.framework.tenant.core.db.TenantBaseDO;
import cn.iocoder.yudao.module.law.enums.conflict.LawPartyRoleEnum;
import cn.iocoder.yudao.module.law.enums.conflict.LawPartyTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 案件当事人 DO
 *
 * <b>利益冲突审查的数据基石</b>：所有历史案件的当事人构成利冲检索库。
 * 因此该表刻意不做分所隔离——利冲以"律师事务所"为单位判断，须跨分所全所检索。
 *
 * @author 芋道源码
 */
@TableName("law_case_party")
@KeySequence("law_case_party_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawCasePartyDO extends TenantBaseDO {

    /**
     * 当事人编号
     */
    @TableId
    private Long id;
    /**
     * 案件编号
     *
     * 关联 {@link LawCaseDO#getId()}。利冲审查阶段（案件尚未创建）时为空，由 conflict_check_id 关联。
     */
    private Long caseId;
    /**
     * 利冲审查单编号
     *
     * 关联 LawConflictCheckDO 的 id 字段
     */
    private Long conflictCheckId;
    /**
     * 分所编号（冗余记录来源分所，便于统计与展示，不参与数据权限过滤）
     */
    private Long officeId;
    /**
     * 当事人角色
     *
     * 枚举 {@link LawPartyRoleEnum}
     */
    private Integer partyRole;
    /**
     * 主体类型
     *
     * 枚举 {@link LawPartyTypeEnum}
     */
    private Integer partyType;
    /**
     * 当事人名称/姓名
     */
    private String name;
    /**
     * 归一化名称
     *
     * 去除空格、括号、"有限公司"等噪声并转小写后的名称，用于利冲的模糊匹配，
     * 解决"北京 XX 科技有限公司"与"北京XX科技（有限公司）"无法命中的问题。
     */
    private String nameNormalized;
    /**
     * 证件类型：身份证/护照/统一社会信用代码 等
     */
    private Integer idType;
    /**
     * 证件号码
     *
     * 利冲的<b>强匹配</b>依据：证件号一致即视为同一主体，优先级高于名称匹配。
     */
    private String idNumber;
    /**
     * 统一社会信用代码（企业主体）
     */
    private String creditCode;
    /**
     * 法定代表人
     */
    private String legalPerson;
    /**
     * 联系电话
     */
    private String phone;
    /**
     * 地址
     */
    private String address;
    /**
     * 诉讼地位：原告/被告/上诉人/被上诉人/申请人/被申请人 等
     */
    private String litigationStatus;
    /**
     * 关联主体的当事人编号
     *
     * 关联方指向其所属的主当事人，例如"某公司的控股股东"
     */
    private Long relatedPartyId;
    /**
     * 关联关系说明，例如"控股股东""法定代表人""近亲属"
     */
    private String relationship;
    /**
     * 备注
     */
    private String remark;

}
