package cn.iocoder.yudao.module.law.controller.admin.cases;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCaseCloseReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCasePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCaseRespVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.cases.LawCaseSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.cases.vo.member.LawCaseMemberSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseDO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseMemberDO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.service.cases.LawCaseService;
import cn.iocoder.yudao.module.law.service.client.LawClientService;
import cn.iocoder.yudao.module.law.service.doc.LawDocService;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.*;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertList;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 案件管理")
@RestController
@RequestMapping("/law/case")
@Validated
public class LawCaseController {

    @Resource
    private LawCaseService caseService;
    @Resource
    private LawClientService clientService;
    @Resource
    private LawOfficeService officeService;
    @Resource
    private LawDocService docService;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "登记案件")
    @PreAuthorize("@ss.hasPermission('law:case:create')")
    public CommonResult<Long> createCase(@Valid @RequestBody LawCaseSaveReqVO createReqVO) {
        Long caseId = caseService.createCase(createReqVO, getLoginUserId());
        // 自动创建标准卷宗目录，避免各团队各建各的导致归档无法统一检索
        LawCaseDO caseDO = caseService.getCase(caseId);
        if (caseDO != null) {
            docService.initCaseFolders(caseId, caseDO.getCaseNo());
        }
        return success(caseId);
    }

    @PutMapping("/update")
    @Operation(summary = "更新案件")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> updateCase(@Valid @RequestBody LawCaseSaveReqVO updateReqVO) {
        caseService.validateCasePermission(updateReqVO.getId(), getLoginUserId(), true);
        caseService.updateCase(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除案件")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:case:delete')")
    public CommonResult<Boolean> deleteCase(@RequestParam("id") Long id) {
        caseService.deleteCase(id);
        return success(true);
    }

    @PutMapping("/submit")
    @Operation(summary = "提交立案审批")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> submitCase(@RequestParam("id") Long id) {
        caseService.submitCase(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/close")
    @Operation(summary = "案件结案")
    @PreAuthorize("@ss.hasPermission('law:case:close')")
    public CommonResult<Boolean> closeCase(@Valid @RequestBody LawCaseCloseReqVO reqVO) {
        caseService.validateCasePermission(reqVO.getId(), getLoginUserId(), true);
        caseService.closeCase(reqVO);
        return success(true);
    }

    @PutMapping("/archive")
    @Operation(summary = "案件归档")
    @PreAuthorize("@ss.hasPermission('law:case:archive')")
    public CommonResult<Boolean> archiveCase(@RequestParam("id") Long id,
                                             @RequestParam(value = "archiveNo", required = false) String archiveNo) {
        caseService.archiveCase(id, archiveNo);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新案件状态（中止/恢复/终止）")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> updateCaseStatus(@RequestParam("id") Long id,
                                                  @RequestParam("status") Integer status) {
        caseService.updateCaseStatus(id, status);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得案件详情（含当事人与办案团队）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:case:query')")
    public CommonResult<LawCaseRespVO> getCase(@RequestParam("id") Long id) {
        caseService.validateCasePermission(id, getLoginUserId(), false);
        LawCaseDO caseDO = caseService.getCase(id);
        LawCaseRespVO respVO = BeanUtils.toBean(caseDO, LawCaseRespVO.class);
        if (respVO == null) {
            return success(null);
        }
        respVO.setParties(caseService.getPartyListByCaseId(id));
        List<LawCaseMemberDO> members = caseService.getMemberListByCaseId(id);
        respVO.setMembers(members);
        Map<Long, AdminUserRespDTO> memberUserMap = adminUserApi.getUserMap(
                convertSet(members, LawCaseMemberDO::getUserId));
        respVO.setMemberNames(convertList(members, member -> {
            AdminUserRespDTO user = memberUserMap.get(member.getUserId());
            return user != null ? user.getNickname() : String.valueOf(member.getUserId());
        }));
        fillExtra(Collections.singletonList(respVO));
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得案件分页")
    @PreAuthorize("@ss.hasPermission('law:case:query')")
    public CommonResult<PageResult<LawCaseRespVO>> getCasePage(@Valid LawCasePageReqVO pageReqVO) {
        PageResult<LawCaseDO> pageResult = caseService.getCasePage(pageReqVO, getLoginUserId());
        return success(buildRespPage(pageResult));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出案件 Excel")
    @PreAuthorize("@ss.hasPermission('law:case:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportCaseExcel(@Valid LawCasePageReqVO pageReqVO, HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        PageResult<LawCaseDO> pageResult = caseService.getCasePage(pageReqVO, getLoginUserId());
        ExcelUtils.write(response, "案件列表.xls", "数据", LawCaseRespVO.class,
                buildRespPage(pageResult).getList());
    }

    // ========== 办案团队 ==========

    @PostMapping("/member/create")
    @Operation(summary = "新增办案团队成员")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Long> createCaseMember(@Valid @RequestBody LawCaseMemberSaveReqVO reqVO) {
        caseService.validateCasePermission(reqVO.getCaseId(), getLoginUserId(), true);
        return success(caseService.createCaseMember(reqVO));
    }

    @PutMapping("/member/update")
    @Operation(summary = "更新办案团队成员")
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> updateCaseMember(@Valid @RequestBody LawCaseMemberSaveReqVO reqVO) {
        caseService.updateCaseMember(reqVO);
        return success(true);
    }

    @DeleteMapping("/member/delete")
    @Operation(summary = "移出办案团队成员")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:case:update')")
    public CommonResult<Boolean> deleteCaseMember(@RequestParam("id") Long id) {
        caseService.deleteCaseMember(id);
        return success(true);
    }

    @GetMapping("/member/list")
    @Operation(summary = "获得办案团队成员列表")
    @Parameter(name = "caseId", description = "案件编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:case:query')")
    public CommonResult<List<LawCaseMemberDO>> getCaseMemberList(@RequestParam("caseId") Long caseId) {
        return success(caseService.getMemberListByCaseId(caseId));
    }

    // ========== 私有方法 ==========

    private PageResult<LawCaseRespVO> buildRespPage(PageResult<LawCaseDO> pageResult) {
        PageResult<LawCaseRespVO> result = BeanUtils.toBean(pageResult, LawCaseRespVO.class);
        fillExtra(result.getList());
        return result;
    }

    private void fillExtra(List<LawCaseRespVO> list) {
        if (list.isEmpty()) {
            return;
        }
        Set<Long> userIds = new HashSet<>();
        userIds.addAll(convertSet(list, LawCaseRespVO::getLeaderUserId, Objects::nonNull));
        userIds.addAll(convertSet(list, LawCaseRespVO::getSourceUserId, Objects::nonNull));
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        Map<Long, LawClientDO> clientMap = clientService.getClientMap(
                convertSet(list, LawCaseRespVO::getClientId, Objects::nonNull));
        Map<Long, LawOfficeDO> officeMap = officeService.getOfficeMap(
                convertSet(list, LawCaseRespVO::getOfficeId, Objects::nonNull));
        list.forEach(item -> {
            AdminUserRespDTO leader = userMap.get(item.getLeaderUserId());
            item.setLeaderUserName(leader != null ? leader.getNickname() : null);
            AdminUserRespDTO sourceUser = userMap.get(item.getSourceUserId());
            item.setSourceUserName(sourceUser != null ? sourceUser.getNickname() : null);
            LawClientDO client = clientMap.get(item.getClientId());
            item.setClientName(client != null ? client.getName() : null);
            LawOfficeDO office = officeMap.get(item.getOfficeId());
            item.setOfficeName(office != null ? office.getName() : null);
        });
    }

}
