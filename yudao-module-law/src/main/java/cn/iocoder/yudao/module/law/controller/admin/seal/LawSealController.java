package cn.iocoder.yudao.module.law.controller.admin.seal;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealApplyPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealApplySaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.apply.LawSealStampReqVO;
import cn.iocoder.yudao.module.law.controller.admin.seal.vo.seal.LawSealSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealApplyDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealApplyFileDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealDO;
import cn.iocoder.yudao.module.law.dal.dataobject.seal.LawSealUsageDO;
import cn.iocoder.yudao.module.law.service.seal.LawSealApplyService;
import cn.iocoder.yudao.module.law.service.seal.LawSealService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 在线用章盖章系统
 *
 * 印章台账 → 用章申请 → 多级审批 → 保管人执行用印（现场/在线电子盖章）
 * → 防伪码核验 → 外带归还登记，全链路留痕。
 */
@Tag(name = "管理后台 - 印章与用章")
@RestController
@RequestMapping("/law/seal")
@Validated
public class LawSealController {

    @Resource
    private LawSealService sealService;
    @Resource
    private LawSealApplyService sealApplyService;

    // ========== 印章台账 ==========

    @PostMapping("/create")
    @Operation(summary = "创建印章")
    @PreAuthorize("@ss.hasPermission('law:seal:create')")
    public CommonResult<Long> createSeal(@Valid @RequestBody LawSealSaveReqVO createReqVO) {
        return success(sealService.createSeal(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新印章")
    @PreAuthorize("@ss.hasPermission('law:seal:update')")
    public CommonResult<Boolean> updateSeal(@Valid @RequestBody LawSealSaveReqVO updateReqVO) {
        sealService.updateSeal(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除印章")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:seal:delete')")
    public CommonResult<Boolean> deleteSeal(@RequestParam("id") Long id) {
        sealService.deleteSeal(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得印章")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:seal:query')")
    public CommonResult<LawSealDO> getSeal(@RequestParam("id") Long id) {
        return success(sealService.getSeal(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得印章分页")
    @PreAuthorize("@ss.hasPermission('law:seal:query')")
    public CommonResult<PageResult<LawSealDO>> getSealPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "sealType", required = false) Integer sealType,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "officeId", required = false) Long officeId) {
        return success(sealService.getSealPage(pageParam, name, sealType, status, officeId));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得印章精简列表，用于申请时下拉选择")
    public CommonResult<List<LawSealDO>> getSealSimpleList() {
        return success(sealService.getSealList());
    }

    // ========== 用章申请 ==========

    @PostMapping("/apply/create")
    @Operation(summary = "创建用章申请")
    @PreAuthorize("@ss.hasPermission('law:seal-apply:create')")
    public CommonResult<Long> createSealApply(@Valid @RequestBody LawSealApplySaveReqVO createReqVO) {
        return success(sealApplyService.createSealApply(createReqVO, getLoginUserId()));
    }

    @PutMapping("/apply/update")
    @Operation(summary = "更新用章申请")
    @PreAuthorize("@ss.hasPermission('law:seal-apply:update')")
    public CommonResult<Boolean> updateSealApply(@Valid @RequestBody LawSealApplySaveReqVO updateReqVO) {
        sealApplyService.updateSealApply(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/apply/delete")
    @Operation(summary = "删除用章申请")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:seal-apply:delete')")
    public CommonResult<Boolean> deleteSealApply(@RequestParam("id") Long id) {
        sealApplyService.deleteSealApply(id);
        return success(true);
    }

    @PutMapping("/apply/submit")
    @Operation(summary = "提交用章审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:seal-apply:update')")
    public CommonResult<Boolean> submitSealApply(@RequestParam("id") Long id) {
        sealApplyService.submitSealApply(id, getLoginUserId());
        return success(true);
    }

    @GetMapping("/apply/get")
    @Operation(summary = "获得用章申请（含待盖章文件与用印记录）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:seal-apply:query')")
    public CommonResult<LawSealApplyDO> getSealApply(@RequestParam("id") Long id) {
        return success(sealApplyService.getSealApply(id));
    }

    @GetMapping("/apply/file-list")
    @Operation(summary = "获得用章申请的文件列表")
    @Parameter(name = "applyId", description = "申请编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:seal-apply:query')")
    public CommonResult<List<LawSealApplyFileDO>> getApplyFileList(@RequestParam("applyId") Long applyId) {
        return success(sealApplyService.getFileListByApplyId(applyId));
    }

    @GetMapping("/apply/page")
    @Operation(summary = "获得用章申请分页")
    @PreAuthorize("@ss.hasPermission('law:seal-apply:query')")
    public CommonResult<PageResult<LawSealApplyDO>> getSealApplyPage(@Valid LawSealApplyPageReqVO pageReqVO) {
        return success(sealApplyService.getSealApplyPage(pageReqVO));
    }

    // ========== 执行用印 ==========

    @PostMapping("/stamp")
    @Operation(summary = "执行盖章（现场用印 / 在线电子盖章）")
    @PreAuthorize("@ss.hasPermission('law:seal-apply:stamp')")
    public CommonResult<Long> stamp(@Valid @RequestBody LawSealStampReqVO reqVO) {
        return success(sealApplyService.stamp(reqVO, getLoginUserId()));
    }

    @PutMapping("/return")
    @Operation(summary = "外带印章归还确认")
    @Parameter(name = "usageId", description = "用印记录编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:seal-apply:stamp')")
    public CommonResult<Boolean> returnSeal(@RequestParam("usageId") Long usageId) {
        sealApplyService.returnSeal(usageId, getLoginUserId());
        return success(true);
    }

    @GetMapping("/usage/page")
    @Operation(summary = "获得用印记录分页（用印台账）")
    @PreAuthorize("@ss.hasPermission('law:seal-apply:query')")
    public CommonResult<PageResult<LawSealUsageDO>> getSealUsagePage(
            @Valid PageParam pageParam,
            @RequestParam(value = "sealId", required = false) Long sealId,
            @RequestParam(value = "applyUserId", required = false) Long applyUserId,
            @RequestParam(value = "useTime", required = false)
            @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND) LocalDateTime[] useTime,
            @RequestParam(value = "needReturn", required = false) Boolean needReturn) {
        return success(sealApplyService.getSealUsagePage(pageParam, sealId, applyUserId, useTime, needReturn));
    }

    @GetMapping("/usage/unreturned")
    @Operation(summary = "获得外带未归还的用印记录")
    @PreAuthorize("@ss.hasPermission('law:seal-apply:query')")
    public CommonResult<List<LawSealUsageDO>> getUnreturnedUsageList() {
        return success(sealApplyService.getUnreturnedUsageList());
    }

    @GetMapping("/verify")
    @Operation(summary = "凭防伪校验码核验用印真实性")
    @Parameter(name = "verifyCode", description = "防伪校验码", required = true)
    public CommonResult<LawSealUsageDO> verifyByCode(@RequestParam("verifyCode") String verifyCode) {
        return success(sealApplyService.verifyByCode(verifyCode));
    }

}
