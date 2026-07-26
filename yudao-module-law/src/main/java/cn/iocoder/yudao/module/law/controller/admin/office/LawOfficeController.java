package cn.iocoder.yudao.module.law.controller.admin.office;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.office.vo.LawOfficeListReqVO;
import cn.iocoder.yudao.module.law.controller.admin.office.vo.LawOfficeRespVO;
import cn.iocoder.yudao.module.law.controller.admin.office.vo.LawOfficeSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.office.LawOfficeDO;
import cn.iocoder.yudao.module.law.service.office.LawOfficeService;
import cn.iocoder.yudao.module.law.service.staff.LawStaffService;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.collection.CollectionUtils.convertSet;

@Tag(name = "管理后台 - 律所分所")
@RestController
@RequestMapping("/law/office")
@Validated
public class LawOfficeController {

    @Resource
    private LawOfficeService officeService;
    @Resource
    private LawStaffService staffService;
    @Resource
    private AdminUserApi adminUserApi;

    @PostMapping("/create")
    @Operation(summary = "创建分所")
    @PreAuthorize("@ss.hasPermission('law:office:create')")
    public CommonResult<Long> createOffice(@Valid @RequestBody LawOfficeSaveReqVO createReqVO) {
        return success(officeService.createOffice(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新分所")
    @PreAuthorize("@ss.hasPermission('law:office:update')")
    public CommonResult<Boolean> updateOffice(@Valid @RequestBody LawOfficeSaveReqVO updateReqVO) {
        officeService.updateOffice(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除分所")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:office:delete')")
    public CommonResult<Boolean> deleteOffice(@RequestParam("id") Long id) {
        officeService.deleteOffice(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得分所")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:office:query')")
    public CommonResult<LawOfficeRespVO> getOffice(@RequestParam("id") Long id) {
        return success(buildRespVO(officeService.getOffice(id)));
    }

    @GetMapping("/list")
    @Operation(summary = "获得分所列表（组织树数据）")
    @PreAuthorize("@ss.hasPermission('law:office:query')")
    public CommonResult<List<LawOfficeRespVO>> getOfficeList(LawOfficeListReqVO reqVO) {
        List<LawOfficeDO> list = officeService.getOfficeList(reqVO);
        List<LawOfficeRespVO> respList = BeanUtils.toBean(list, LawOfficeRespVO.class);
        // 填充分所主任姓名与人员数量
        Set<Long> userIds = convertSet(list, LawOfficeDO::getLeaderUserId, java.util.Objects::nonNull);
        Map<Long, AdminUserRespDTO> userMap = adminUserApi.getUserMap(userIds);
        Map<Long, Long> staffCountMap = staffService.getStaffCountMapByOfficeIds(
                convertSet(list, LawOfficeDO::getId));
        respList.forEach(item -> {
            AdminUserRespDTO user = userMap.get(item.getLeaderUserId());
            item.setLeaderUserName(user != null ? user.getNickname() : null);
            item.setStaffCount(staffCountMap.get(item.getId()));
        });
        return success(respList);
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得分所精简列表，用于下拉选择")
    public CommonResult<List<LawOfficeRespVO>> getSimpleOfficeList() {
        List<LawOfficeDO> list = officeService.getOfficeList(new LawOfficeListReqVO());
        return success(BeanUtils.toBean(list, LawOfficeRespVO.class));
    }

    @GetMapping("/child-ids")
    @Operation(summary = "获得指定分所及其所有下级分所编号")
    @Parameter(name = "id", description = "分所编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('law:office:query')")
    public CommonResult<Set<Long>> getChildOfficeIds(@RequestParam("id") Long id) {
        return success(officeService.getChildOfficeIds(id));
    }

    private LawOfficeRespVO buildRespVO(LawOfficeDO office) {
        LawOfficeRespVO respVO = BeanUtils.toBean(office, LawOfficeRespVO.class);
        if (respVO != null && office != null && office.getLeaderUserId() != null) {
            AdminUserRespDTO user = adminUserApi.getUser(office.getLeaderUserId());
            respVO.setLeaderUserName(user != null ? user.getNickname() : null);
        }
        return respVO;
    }

}
