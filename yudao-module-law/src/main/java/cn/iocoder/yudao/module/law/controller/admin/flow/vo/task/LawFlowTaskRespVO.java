package cn.iocoder.yudao.module.law.controller.admin.flow.vo.task;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 审批任务 Response VO")
@Data
public class LawFlowTaskRespVO {

    @Schema(description = "任务编号", example = "1024")
    private Long id;

    @Schema(description = "流程实例编号", example = "100")
    private Long instanceId;

    @Schema(description = "节点编号", example = "3")
    private Long nodeId;

    @Schema(description = "节点名称", example = "分所主任审批")
    private String nodeName;

    @Schema(description = "节点顺序", example = "2")
    private Integer nodeSort;

    @Schema(description = "审批人用户编号", example = "1024")
    private Long assigneeUserId;

    @Schema(description = "审批人姓名", example = "李四")
    private String assigneeUserName;

    @Schema(description = "审批结果", example = "2")
    private Integer result;

    @Schema(description = "审批意见", example = "同意")
    private String opinion;

    @Schema(description = "附件 URL")
    private String attachments;

    @Schema(description = "电子签名图片 URL")
    private String signatureUrl;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "完成时间")
    private LocalDateTime endTime;

    @Schema(description = "超时时间")
    private LocalDateTime timeoutTime;

    // ========== 关联的流程实例信息，用于待办列表展示 ==========

    @Schema(description = "业务类型", example = "20")
    private Integer bizType;

    @Schema(description = "业务类型名称", example = "费用报销")
    private String bizTypeName;

    @Schema(description = "业务单据编号", example = "888")
    private Long bizId;

    @Schema(description = "业务单据标题", example = "张三的差旅费报销")
    private String bizTitle;

    @Schema(description = "业务金额", example = "3200.00")
    private BigDecimal amount;

    @Schema(description = "发起人用户编号", example = "1024")
    private Long startUserId;

    @Schema(description = "发起人姓名", example = "张三")
    private String startUserName;

    @Schema(description = "发起时间")
    private LocalDateTime startTime;

    @Schema(description = "分所名称", example = "上海分所")
    private String officeName;

}
