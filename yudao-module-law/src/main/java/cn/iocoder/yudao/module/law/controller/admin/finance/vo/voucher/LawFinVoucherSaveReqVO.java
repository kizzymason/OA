package cn.iocoder.yudao.module.law.controller.admin.finance.vo.voucher;

import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinVoucherDO;
import cn.iocoder.yudao.module.law.dal.dataobject.finance.LawFinVoucherEntryDO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "管理后台 - 会计凭证新增/修改 Request VO")
@Data
public class LawFinVoucherSaveReqVO {

    @Schema(description = "凭证主体", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "凭证信息不能为空")
    @Valid
    private LawFinVoucherDO voucher;

    @Schema(description = "凭证分录列表（借贷必须平衡）", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "凭证分录不能为空")
    @Valid
    private List<LawFinVoucherEntryDO> entries;

}
