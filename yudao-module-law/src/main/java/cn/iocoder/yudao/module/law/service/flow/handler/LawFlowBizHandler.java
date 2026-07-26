package cn.iocoder.yudao.module.law.service.flow.handler;

/**
 * 审批业务回调处理器
 *
 * 流程引擎与业务解耦的关键：各业务 Service 实现该接口并声明自己处理的业务类型，
 * 审批结束时由引擎回调，业务侧只需关心"审批通过/驳回后该做什么"。
 *
 * @author 芋道源码
 */
public interface LawFlowBizHandler {

    /**
     * @return 该处理器负责的业务类型，见 LawFlowBizTypeEnum
     */
    Integer getBizType();

    /**
     * 审批状态变更时回调
     *
     * @param bizId  业务单据编号
     * @param status 审批状态，见 LawAuditStatusEnum
     * @param reason 结束原因（驳回意见/撤销原因）
     */
    void onFlowFinish(Long bizId, Integer status, String reason);

    /**
     * 审批发起成功后回调，用于业务侧回写流程实例编号与状态
     *
     * @param bizId      业务单据编号
     * @param instanceId 流程实例编号
     */
    default void onFlowStart(Long bizId, Long instanceId) {
    }

}
