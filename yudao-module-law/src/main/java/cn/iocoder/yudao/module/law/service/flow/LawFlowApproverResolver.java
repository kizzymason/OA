package cn.iocoder.yudao.module.law.service.flow;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowInstanceDO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowNodeDO;

import java.util.List;

/**
 * 审批人解析器
 *
 * 把节点上配置的"审批人类型 + 审批人编号"翻译为运行时的真实审批人用户编号列表。
 *
 * @author 芋道源码
 */
public interface LawFlowApproverResolver {

    /**
     * 解析节点的审批人
     *
     * @param node      节点配置
     * @param instance  流程实例
     * @param selected  发起人自选的审批人（审批人类型为"发起人自选"时使用）
     * @return 审批人用户编号列表，已去重
     */
    List<Long> resolve(LawFlowNodeDO node, LawFlowInstanceDO instance, List<Long> selected);

    /**
     * 判断解析结果是否为空
     */
    static boolean isEmpty(List<Long> userIds) {
        return CollUtil.isEmpty(userIds);
    }

}
