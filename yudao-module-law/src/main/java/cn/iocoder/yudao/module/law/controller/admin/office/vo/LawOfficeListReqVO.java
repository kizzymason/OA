package cn.iocoder.yudao.module.law.controller.admin.office.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 分所列表 Request VO")
@Data
public class LawOfficeListReqVO {

    @Schema(description = "分所名称", example = "上海分所")
    private String name;

    @Schema(description = "状态", example = "0")
    private Integer status;

}
