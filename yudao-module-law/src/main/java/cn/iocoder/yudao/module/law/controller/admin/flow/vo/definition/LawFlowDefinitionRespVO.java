package cn.iocoder.yudao.module.law.controller.admin.flow.vo.definition;

import cn.iocoder.yudao.module.law.dal.dataobject.flow.LawFlowNodeDO;
import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - 审批流程定义 Response VO")
@Data
@ExcelIgnoreUnannotated
public class LawFlowDefinitionRespVO {

    @Schema(description = "流程编号", example = "1024")
    private Long id;

    @Schema(description = "流程标识", example = "expense_normal")
    private String code;

    @Schema(description = "流程名称", example = "费用报销审批流程（标准）")
    private String name;

    @Schema(description = "业务类型", example = "20")
    private Integer bizType;

    @Schema(description = "业务类型名称", example = "费用报销")
    private String bizTypeName;

    @Schema(description = "适用分所编号数组")
    private List<Long> officeIds;

    @Schema(description = "适用分所名称，为空表示全所通用")
    private List<String> officeNames;

    @Schema(description = "匹配优先级", example = "10")
    private Integer priority;

    @Schema(description = "流程说明")
    private String description;

    @Schema(description = "是否允许撤回")
    private Boolean allowWithdraw;

    @Schema(description = "是否允许加签")
    private Boolean allowAddSign;

    @Schema(description = "是否允许转办")
    private Boolean allowTransfer;

    @Schema(description = "驳回处理方式")
    private Integer rejectHandleType;

    @Schema(description = "状态", example = "0")
    private Integer status;

    @Schema(description = "版本号", example = "1")
    private Integer version;

    @Schema(description = "审批节点列表")
    private List<LawFlowNodeDO> nodes;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
