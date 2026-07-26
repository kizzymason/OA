package cn.iocoder.yudao.module.law.dal.dataobject.client;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.client.LawClientLevelEnum;
import cn.iocoder.yudao.module.law.enums.client.LawClientTypeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 客户 DO
 *
 * @author 芋道源码
 */
@TableName("law_client")
@KeySequence("law_client_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawClientDO extends LawOfficeBaseDO {

    /**
     * 客户编号
     */
    @TableId
    private Long id;
    /**
     * 客户编码
     */
    private String clientNo;
    /**
     * 客户名称
     */
    private String name;
    /**
     * 归一化名称，用于利冲与查重
     */
    private String nameNormalized;
    /**
     * 客户类型
     *
     * 枚举 {@link LawClientTypeEnum}
     */
    private Integer clientType;
    /**
     * 客户等级
     *
     * 枚举 {@link LawClientLevelEnum}
     */
    private Integer level;
    /**
     * 客户来源，对应字典 law_client_source
     */
    private Integer source;
    /**
     * 介绍人/转介绍来源说明
     */
    private String referrer;
    /**
     * 所属行业
     */
    private String industry;
    /**
     * 证件类型
     */
    private Integer idType;
    /**
     * 证件号码
     */
    private String idNumber;
    /**
     * 统一社会信用代码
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
     * 电子邮箱
     */
    private String email;
    /**
     * 地址
     */
    private String address;
    /**
     * 负责人（客户经理）用户编号
     */
    private Long ownerUserId;
    /**
     * 累计案件数（统计回写）
     */
    private Integer caseCount;
    /**
     * 累计合同金额
     */
    private BigDecimal totalContractAmount;
    /**
     * 累计已收金额
     */
    private BigDecimal totalReceivedAmount;
    /**
     * 最后跟进时间
     */
    private LocalDateTime lastFollowTime;
    /**
     * 是否黑名单
     *
     * 黑名单客户在利冲审查中命中 CLIENT_BLACKLIST 规则，禁止新建案件
     */
    private Boolean blacklist;
    /**
     * 黑名单原因
     */
    private String blacklistReason;
    /**
     * 信用评级：1-优 2-良 3-中 4-差
     */
    private Integer creditLevel;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 备注
     */
    private String remark;

}
