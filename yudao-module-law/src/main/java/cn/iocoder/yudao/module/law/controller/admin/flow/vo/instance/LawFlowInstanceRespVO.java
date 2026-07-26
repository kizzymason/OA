package cn.iocoder.yudao.module.law.controller.admin.flow.vo.instance;

import cn.iocoder.yudao.module.law.controller.admin.flow.vo.task.LawFlowTaskRespVO;
import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowRecordDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 审批流程实例 Response VO")
@Data
public class LawFlowInstanceRespVO {

    @Schema(description = "实例编号", example = "1024")
    private Long id;

    @Schema(description = "流程定义编号", example = "1")
    private Long definitionId;

    @Schema(description = "流程定义名称", example = "费用报销审批流程（标准）")
    private String definitionName;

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

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "分所名称", example = "上海分所")
    private String officeName;

    @Schema(description = "当前节点编号", example = "3")
    private Long currentNodeId;

    @Schema(description = "当前节点名称", example = "分所主任审批")
    private String currentNodeName;

    @Schema(description = "当前审批人姓名列表")
    private List<String> currentAssigneeNames;

    @Schema(description = "审批状态", example = "1")
    private Integer status;

    @Schema(description = "结束原因")
    private String reason;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "审批任务列表（审批轨迹）")
    private List<LawFlowTaskRespVO> tasks;

    @Schema(description = "流转记录列表")
    private List<LawFlowRecordDO> records;

}
