package cn.iocoder.yudao.module.law.controller.admin.notice.vo.meeting;

import cn.iocoder.yudao.module.law.dal.dataobject.notice.LawMeetingDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 会议新增/修改 Request VO")
@Data
public class LawMeetingSaveReqVO {

    @Schema(description = "会议信息", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "会议信息不能为空")
    @Valid
    private LawMeetingDO meeting;

    @Schema(description = "参会人用户编号数组；参会范围为全所/本分所时可不传，系统自动展开")
    private List<Long> attendeeUserIds;

}
