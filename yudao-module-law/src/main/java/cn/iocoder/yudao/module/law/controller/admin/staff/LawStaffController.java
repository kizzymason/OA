package cn.iocoder.yudao.module.law.controller.admin.staff;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.law.controller.admin.staff.vo.LawStaffPageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.staff.vo.LawStaffRespVO;
import cn.iocoder.yudao.module.law.controller.admin.staff.vo.LawStaffSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.admin.LawStaffDO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import cn.iocoder.yudao.module.law.service.staff.LawStaffService;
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

@Tag(name = "管理后台 - 律所人事档案")
@RestController
@RequestMapping("/law/staff")
@Validated
public class LawStaffController {

    @Resource
    private LawStaffService staffService;
    @Resource
    private LawOfficeService officeService;

    @PostMapping("/create")
    @Operation(summary = "创建人事档案")
    @PreAuthorize("@ss.hasPermission('law:staff:create')")
    public CommonResult<Long> createStaff(@Valid @RequestBody LawStaffSaveReqVO createReqVO) {
        return success(staffService.createStaff(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新人事档案")
    @PreAuthorize("@ss.hasPermission('law:staff:update')")
    public CommonResult<Boolean> updateStaff(@Valid @RequestBody LawStaffSaveReqVO updateReqVO) {
        staffService.updateStaff(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除人事档案")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:staff:delete')")
    public CommonResult<Boolean> deleteStaff(@RequestParam("id") Long id) {
        staffService.deleteStaff(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得人事档案")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:staff:query')")
    public CommonResult<LawStaffRespVO> getStaff(@RequestParam("id") Long id) {
        return success(buildRespVO(staffService.getStaff(id)));
    }

    @GetMapping("/get-me")
    @Operation(summary = "获得我的人事档案")
    public CommonResult<LawStaffRespVO> getMyStaff() {
        return success(buildRespVO(staffService.getStaffByUserId(getLoginUserId())));
    }

    @GetMapping("/page")
    @Operation(summary = "获得人事档案分页")
    @PreAuthorize("@ss.hasPermission('law:staff:query')")
    public CommonResult<PageResult<LawStaffRespVO>> getStaffPage(@Valid LawStaffPageReqVO pageReqVO) {
        PageResult<LawStaffDO> pageResult = staffService.getStaffPage(pageReqVO);
        return success(buildRespPage(pageResult));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出人事档案 Excel")
    @PreAuthorize("@ss.hasPermission('law:staff:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportStaffExcel(@Valid LawStaffPageReqVO pageReqVO, HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        PageResult<LawStaffDO> pageResult = staffService.getStaffPage(pageReqVO);
        ExcelUtils.write(response, "律所人员档案.xls", "数据", LawStaffRespVO.class,
                buildRespPage(pageResult).getList());
    }

    private PageResult<LawStaffRespVO> buildRespPage(PageResult<LawStaffDO> pageResult) {
        PageResult<LawStaffRespVO> result = BeanUtils.toBean(pageResult, LawStaffRespVO.class);
        Map<Long, LawOfficeDO> officeMap = officeService.getOfficeMap(
                convertSet(pageResult.getList(), LawStaffDO::getOfficeId, Objects::nonNull));
        result.getList().forEach(item -> {
            LawOfficeDO office = officeMap.get(item.getOfficeId());
            item.setOfficeName(office != null ? office.getName() : null);
        });
        return result;
    }

    private LawStaffRespVO buildRespVO(LawStaffDO staff) {
        LawStaffRespVO respVO = BeanUtils.toBean(staff, LawStaffRespVO.class);
        if (respVO != null && staff != null && staff.getOfficeId() != null) {
            LawOfficeDO office = officeService.getOffice(staff.getOfficeId());
            respVO.setOfficeName(office != null ? office.getName() : null);
        }
        return respVO;
    }

    @GetMapping("/list-by-office")
    @Operation(summary = "获得指定分所的人员列表")
    @Parameter(name = "officeId", description = "分所编号", required = true, example = "2")
    @PreAuthorize("@ss.hasPermission('law:staff:query')")
    public CommonResult<List<LawStaffRespVO>> getStaffListByOffice(@RequestParam("officeId") Long officeId) {
        return success(BeanUtils.toBean(staffService.getStaffListByOfficeId(officeId), LawStaffRespVO.class));
    }

}
