package cn.iocoder.yudao.module.law.service.flow;

/**
 * 审批流转记录的动作常量
 *
 * @author 芋道源码
 */
public interface LawFlowRecordOperateType {

    Integer START = 1;
    Integer APPROVE = 2;
    Integer REJECT = 3;
    Integer WITHDRAW = 4;
    Integer TRANSFER = 5;
    Integer ADD_SIGN = 6;
    Integer CC = 7;
    Integer AUTO_APPROVE = 8;
    Integer TIMEOUT = 9;

}
