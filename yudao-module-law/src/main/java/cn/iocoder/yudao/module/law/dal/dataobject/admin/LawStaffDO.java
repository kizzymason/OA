package cn.iocoder.yudao.module.law.dal.dataobject.admin;

import cn.iocoder.yudao.module.law.dal.dataobject.base.LawOfficeBaseDO;
import cn.iocoder.yudao.module.law.enums.admin.LawStaffStatusEnum;
import cn.iocoder.yudao.module.law.enums.admin.LawStaffTitleEnum;
import cn.iocoder.yudao.module.law.enums.office.LawDataScopeEnum;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 律所人事档案 DO
 *
 * <b>总分所架构的关键表</b>：用户与分所的归属关系、以及数据可见范围都在此定义，
 * 是 LawOfficeDataPermissionRule 解析数据权限的唯一依据。
 *
 * @author 芋道源码
 */
@TableName("law_staff")
@KeySequence("law_staff_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LawStaffDO extends LawOfficeBaseDO {

    /**
     * 档案编号
     */
    @TableId
    private Long id;
    /**
     * 系统用户编号，租户内唯一
     */
    private Long userId;
    /**
     * 工号
     */
    private String staffNo;
    /**
     * 姓名
     */
    private String name;
    /**
     * 性别：1-男 2-女
     */
    private Integer sex;
    /**
     * 出生日期
     */
    private LocalDate birthday;
    /**
     * 身份证号
     */
    private String idNumber;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 邮箱
     */
    private String email;
    /**
     * 职级
     *
     * 枚举 {@link LawStaffTitleEnum}
     */
    private Integer title;
    /**
     * 律师执业证号
     */
    private String licenseNo;
    /**
     * 执业证发证日期
     */
    private LocalDate licenseDate;
    /**
     * 执业年限
     */
    private Integer practiceYears;
    /**
     * 专业领域（多个以逗号分隔），例如 公司并购,劳动争议
     */
    private String practiceAreas;
    /**
     * 学历
     */
    private String education;
    /**
     * 毕业院校
     */
    private String school;
    /**
     * 入所日期
     */
    private LocalDate entryDate;
    /**
     * 转正日期
     */
    private LocalDate regularDate;
    /**
     * 离职日期
     */
    private LocalDate resignDate;
    /**
     * 在职状态
     *
     * 枚举 {@link LawStaffStatusEnum}
     */
    private Integer staffStatus;
    /**
     * 数据可见范围
     *
     * 枚举 {@link LawDataScopeEnum}，决定该用户在总分所架构下能看到哪些数据
     */
    private Integer dataScope;
    /**
     * 提成比例（%），用于律师创收结算
     */
    private BigDecimal commissionRatio;
    /**
     * 案源提成比例（%）
     */
    private BigDecimal sourceCommissionRatio;
    /**
     * 基本工资
     */
    private BigDecimal baseSalary;
    /**
     * 年度创收目标
     */
    private BigDecimal yearTarget;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 个人简介
     */
    private String introduction;
    /**
     * 紧急联系人
     */
    private String emergencyContact;
    /**
     * 紧急联系电话
     */
    private String emergencyPhone;
    /**
     * 备注
     */
    private String remark;

}
