package cn.iocoder.yudao.module.law.service.flow.bo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 发起审批流程的请求 BO
 *
 * @author 芋道源码
 */
@Data
@Accessors(chain = true)
public class LawFlowStartReqBO {

    /**
     * 业务类型
     *
     * 枚举 {@link cn.iocoder.yudao.module.law.enums.flow.LawFlowBizTypeEnum}
     */
    private Integer bizType;

    /**
     * 业务单据编号
     */
    private Long bizId;

    /**
     * 业务单据标题，展示在待办列表
     */
    private String bizTitle;

    /**
     * 业务金额，参与金额区间条件路由
     */
    private BigDecimal amount;

    /**
     * 发起人用户编号
     */
    private Long startUserId;

    /**
     * 流程变量，供条件表达式求值
     */
    private Map<String, Object> variables;

    /**
     * 发起人自选审批人
     *
     * key：节点编号，value：审批人用户编号数组
     */
    private Map<Long, List<Long>> nodeAssignees;

    /**
     * 抄送人用户编号数组
     */
    private List<Long> ccUserIds;

}
