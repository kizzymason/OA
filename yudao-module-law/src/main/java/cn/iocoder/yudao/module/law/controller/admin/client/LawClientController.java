package cn.iocoder.yudao.module.law.controller.admin.client;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.law.controller.admin.client.vo.LawClientPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.client.vo.LawClientRespVO;
import cn.iocoder.yudao.module.law.controller.admin.client.vo.LawClientSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientContactDO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientDO;
import cn.iocoder.yudao.module.law.dal.dataobject.client.LawClientFollowDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.service.client.LawClientService;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 客户管理")
@RestController
@RequestMapping("/law/client")
@Validated
public class LawClientController {

    @Resource
    private LawClientService clientService;
    @Resource
    private LawOfficeService officeService;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建客户")
    @PreAuthorize("@ss.hasPermission('law:client:create')")
    public CommonResult<Long> createClient(@Valid @RequestBody LawClientSaveReqVO createReqVO) {
        return success(clientService.createClient(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新客户")
    @PreAuthorize("@ss.hasPermission('law:client:update')")
    public CommonResult<Boolean> updateClient(@Valid @RequestBody LawClientSaveReqVO updateReqVO) {
        clientService.updateClient(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除客户")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:client:delete')")
    public CommonResult<Boolean> deleteClient(@RequestParam("id") Long id) {
        clientService.deleteClient(id);
        return success(true);
    }

    @PutMapping("/blacklist")
    @Operation(summary = "加入/移出黑名单")
    @PreAuthorize("@ss.hasPermission('law:client:update')")
    public CommonResult<Boolean> updateBlacklist(@RequestParam("id") Long id,
                                                 @RequestParam("blacklist") Boolean blacklist,
                                                 @RequestParam(value = "reason", required = false) String reason) {
        clientService.updateBlacklist(id, blacklist, reason);
        return success(true);
    }

    @PutMapping("/transfer")
    @Operation(summary = "转移客户负责人")
    @PreAuthorize("@ss.hasPermission('law:client:update')")
    public CommonResult<Boolean> transferClient(@RequestParam("id") Long id,
                                                @RequestParam("ownerUserId") Long ownerUserId) {
        clientService.transferClient(id, ownerUserId);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得客户")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:client:query')")
    public CommonResult<LawClientRespVO> getClient(@RequestParam("id") Long id) {
        LawClientRespVO respVO = BeanUtils.toBean(clientService.getClient(id), LawClientRespVO.class);
        if (respVO != null) {
            fillExtra(java.util.Collections.singletonList(respVO));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得客户分页")
    @PreAuthorize("@ss.hasPermission('law:client:query')")
    public CommonResult<PageResult<LawClientRespVO>> getClientPage(@Valid LawClientPageReqVO pageReqVO) {
        return success(buildRespPage(clientService.getClientPage(pageReqVO)));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出客户 Excel")
    @PreAuthorize("@ss.hasPermission('law:client:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportClientExcel(@Valid LawClientPageReqVO pageReqVO,
                                  HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        ExcelUtils.write(response, "客户列表.xls", "数据", LawClientRespVO.class,
                buildRespPage(clientService.getClientPage(pageReqVO)).getList());
    }

    // ========== 联系人 ==========

    @PostMapping("/contact/create")
    @Operation(summary = "创建客户联系人")
    @PreAuthorize("@ss.hasPermission('law:client:update')")
    public CommonResult<Long> createContact(@Valid @RequestBody LawClientContactDO contact) {
        return success(clientService.createContact(contact));
    }

    @PutMapping("/contact/update")
    @Operation(summary = "更新客户联系人")
    @PreAuthorize("@ss.hasPermission('law:client:update')")
    public CommonResult<Boolean> updateContact(@Valid @RequestBody LawClientContactDO contact) {
        clientService.updateContact(contact);
        return success(true);
    }

    @DeleteMapping("/contact/delete")
    @Operation(summary = "删除客户联系人")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:client:update')")
    public CommonResult<Boolean> deleteContact(@RequestParam("id") Long id) {
        clientService.deleteContact(id);
        return success(true);
    }

    @GetMapping("/contact/list")
    @Operation(summary = "获得客户联系人列表")
    @Parameter(name = "clientId", description = "客户编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:client:query')")
    public CommonResult<List<LawClientContactDO>> getContactList(@RequestParam("clientId") Long clientId) {
        return success(clientService.getContactListByClientId(clientId));
    }

    // ========== 跟进记录 ==========

    @PostMapping("/follow/create")
    @Operation(summary = "创建客户跟进记录")
    @PreAuthorize("@ss.hasPermission('law:client:update')")
    public CommonResult<Long> createFollow(@Valid @RequestBody LawClientFollowDO follow) {
        return success(clientService.createFollow(follow, getLoginUserId()));
    }

    @DeleteMapping("/follow/delete")
    @Operation(summary = "删除客户跟进记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:client:update')")
    public CommonResult<Boolean> deleteFollow(@RequestParam("id") Long id) {
        clientService.deleteFollow(id);
        return success(true);
    }

    @GetMapping("/follow/page")
    @Operation(summary = "获得客户跟进记录分页")
    @PreAuthorize("@ss.hasPermission('law:client:query')")
    public CommonResult<PageResult<LawClientFollowDO>> getFollowPage(@Valid PageParam pageParam,
                                                                     @RequestParam("clientId") Long clientId) {
        return success(clientService.getFollowPage(pageParam, clientId));
    }

    private PageResult<LawClientRespVO> buildRespPage(PageResult<LawClientDO> pageResult) {
        PageResult<LawClientRespVO> result = BeanUtils.toBean(pageResult, LawClientRespVO.class);
        fillExtra(result.getList());
        return result;
    }

    private void fillExtra(List<LawClientRespVO> list) {
        if (list.isEmpty()) {
            return;
        }
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(
                convertSet(list, LawClientRespVO::getOwnerUserId, Objects::nonNull));
        Map<Long, LawOfficeDO> officeMap = officeService.getOfficeMap(
                convertSet(list, LawClientRespVO::getOfficeId, Objects::nonNull));
        list.forEach(item -> {
            AdminUserRespDTO user = userMap.get(item.getOwnerUserId());
            item.setOwnerUserName(user != null ? user.getNickname() : null);
            LawOfficeDO office = officeMap.get(item.getOfficeId());
            item.setOfficeName(office != null ? office.getName() : null);
        });
    }

}
