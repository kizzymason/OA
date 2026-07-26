package cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.Collection;

@Schema(description = "管理后台 - 案件分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class LawCasePageReqVO extends PageParam {

    /**
     * 查询场景：我主办的案件
     */
    public static final Integer SCENE_MINE = 1;
    /**
     * 查询场景：我参与的案件（团队成员）
     */
    public static final Integer SCENE_JOIN = 2;

    @Schema(description = "案件名称", example = "民间借贷")
    private String name;

    @Schema(description = "案件流水号", example = "SH-2026-0001")
    private String caseNo;

    @Schema(description = "法院案号")
    private String courtCaseNo;

    @Schema(description = "案由", example = "民间借贷纠纷")
    private String cause;

    @Schema(description = "案件类型", example = "1")
    private Integer caseType;

    @Schema(description = "案件状态", example = "4")
    private Integer status;

    @Schema(description = "客户编号", example = "512")
    private Long clientId;

    @Schema(description = "主办律师用户编号", example = "1024")
    private Long leaderUserId;

    @Schema(description = "案源律师用户编号", example = "1024")
    private Long sourceUserId;

    @Schema(description = "分所编号", example = "2")
    private Long officeId;

    @Schema(description = "收费方式", example = "1")
    private Integer chargeType;

    @Schema(description = "是否重大疑难", example = "true")
    private Boolean important;

    @Schema(description = "查询场景：1-我主办的 2-我参与的", example = "1")
    private Integer scene;

    /**
     * 由 Service 依据场景解析出的案件编号集合
     */
    @Schema(description = "案件编号集合（内部使用）", hidden = true)
    private Collection<Long> caseIds;

    @Schema(description = "委托日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate[] entrustDate;

    @Schema(description = "立案日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate[] filingDate;

    @Schema(description = "结案日期")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate[] closeDate;

}
