package cn.iocoder.yudao.module.law.controller.admin.doc;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.servlet.ServletUtils;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.file.LawDocFilePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.file.LawDocFileSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.folder.LawDocFolderSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.*;
import cn.iocoder.yudao.module.law.enums.doc.LawDocOperateTypeEnum;
import cn.iocoder.yudao.module.law.enums.doc.LawDocPermissionEnum;
import cn.iocoder.yudao.module.law.service.doc.LawDocService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

/**
 * 卷宗文档管理
 *
 * 案件卷宗按标准目录分册，文档支持版本管理、密级控制、按用户/角色/分所授权，
 * 并对查看、下载、打印等操作全程留痕，满足当事人隐私与执业保密要求。
 */
@Tag(name = "管理后台 - 卷宗文档")
@RestController
@RequestMapping("/law/doc")
@Validated
public class LawDocController {

    @Resource
    private LawDocService docService;

    // ========== 目录 ==========

    @PostMapping("/folder/create")
    @Operation(summary = "创建卷宗目录")
    @PreAuthorize("@ss.hasPermission('law:doc:create')")
    public CommonResult<Long> createFolder(@Valid @RequestBody LawDocFolderSaveReqVO reqVO) {
        return success(docService.createFolder(reqVO));
    }

    @PutMapping("/folder/update")
    @Operation(summary = "更新卷宗目录")
    @PreAuthorize("@ss.hasPermission('law:doc:update')")
    public CommonResult<Boolean> updateFolder(@Valid @RequestBody LawDocFolderSaveReqVO reqVO) {
        docService.updateFolder(reqVO);
        return success(true);
    }

    @DeleteMapping("/folder/delete")
    @Operation(summary = "删除卷宗目录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:doc:delete')")
    public CommonResult<Boolean> deleteFolder(@RequestParam("id") Long id) {
        docService.deleteFolder(id);
        return success(true);
    }

    @GetMapping("/folder/list")
    @Operation(summary = "获得卷宗目录树")
    @PreAuthorize("@ss.hasPermission('law:doc:query')")
    public CommonResult<List<LawDocFolderDO>> getFolderList(
            @RequestParam("bizType") Integer bizType,
            @RequestParam(value = "bizId", required = false) Long bizId) {
        return success(docService.getFolderListByBiz(bizType, bizId));
    }

    @PostMapping("/folder/init-case")
    @Operation(summary = "为案件初始化标准卷宗目录")
    @PreAuthorize("@ss.hasPermission('law:doc:create')")
    public CommonResult<Boolean> initCaseFolders(@RequestParam("caseId") Long caseId,
                                                 @RequestParam("caseNo") String caseNo) {
        docService.initCaseFolders(caseId, caseNo);
        return success(true);
    }

    // ========== 文档 ==========

    @PostMapping("/file/create")
    @Operation(summary = "上传卷宗文档")
    @PreAuthorize("@ss.hasPermission('law:doc:create')")
    public CommonResult<Long> createFile(@Valid @RequestBody LawDocFileSaveReqVO reqVO) {
        return success(docService.createFile(reqVO, getLoginUserId()));
    }

    @PutMapping("/file/update")
    @Operation(summary = "更新文档（文件变更时自动生成新版本）")
    @PreAuthorize("@ss.hasPermission('law:doc:update')")
    public CommonResult<Boolean> updateFile(@Valid @RequestBody LawDocFileSaveReqVO reqVO) {
        docService.updateFile(reqVO, getLoginUserId());
        return success(true);
    }

    @DeleteMapping("/file/delete")
    @Operation(summary = "删除文档")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:doc:delete')")
    public CommonResult<Boolean> deleteFile(@RequestParam("id") Long id) {
        docService.deleteFile(id, getLoginUserId());
        return success(true);
    }

    @GetMapping("/file/get")
    @Operation(summary = "获得文档详情（记录查看留痕）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:doc:query')")
    public CommonResult<LawDocFileDO> getFile(@RequestParam("id") Long id, HttpServletRequest request) {
        Long userId = getLoginUserId();
        docService.validateFilePermission(id, userId, LawDocPermissionEnum.READ.getLevel());
        docService.recordOperate(id, LawDocOperateTypeEnum.VIEW.getType(), userId, null,
                ServletUtils.getClientIP(request));
        return success(docService.getFile(id));
    }

    @GetMapping("/file/download-url")
    @Operation(summary = "获得文档下载地址（校验下载权限并留痕）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('law:doc:query')")
    public CommonResult<String> getDownloadUrl(@RequestParam("id") Long id, HttpServletRequest request) {
        Long userId = getLoginUserId();
        docService.validateFilePermission(id, userId, LawDocPermissionEnum.DOWNLOAD.getLevel());
        docService.recordOperate(id, LawDocOperateTypeEnum.DOWNLOAD.getType(), userId, null,
                ServletUtils.getClientIP(request));
        LawDocFileDO file = docService.getFile(id);
        return success(file != null ? file.getUrl() : null);
    }

    @GetMapping("/file/page")
    @Operation(summary = "获得文档分页")
    @PreAuthorize("@ss.hasPermission('law:doc:query')")
    public CommonResult<PageResult<LawDocFileDO>> getFilePage(@Valid LawDocFilePageReqVO pageReqVO) {
        return success(docService.getFilePage(pageReqVO));
    }

    @GetMapping("/file/list-by-folder")
    @Operation(summary = "获得目录下的文档列表")
    @Parameter(name = "folderId", description = "目录编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:doc:query')")
    public CommonResult<List<LawDocFileDO>> getFileListByFolder(@RequestParam("folderId") Long folderId) {
        return success(docService.getFileListByFolderId(folderId));
    }

    @GetMapping("/file/version-list")
    @Operation(summary = "获得文档的历史版本列表")
    @Parameter(name = "fileId", description = "文档编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:doc:query')")
    public CommonResult<List<LawDocVersionDO>> getVersionList(@RequestParam("fileId") Long fileId) {
        return success(docService.getVersionListByFileId(fileId));
    }

    @PutMapping("/file/lock")
    @Operation(summary = "锁定文档（防止并发编辑覆盖）")
    @PreAuthorize("@ss.hasPermission('law:doc:update')")
    public CommonResult<Boolean> lockFile(@RequestParam("id") Long id) {
        docService.lockFile(id, getLoginUserId());
        return success(true);
    }

    @PutMapping("/file/unlock")
    @Operation(summary = "解锁文档")
    @PreAuthorize("@ss.hasPermission('law:doc:update')")
    public CommonResult<Boolean> unlockFile(@RequestParam("id") Long id) {
        docService.unlockFile(id, getLoginUserId());
        return success(true);
    }

    // ========== 授权与留痕 ==========

    @PostMapping("/share/create")
    @Operation(summary = "授权共享文档")
    @PreAuthorize("@ss.hasPermission('law:doc:share')")
    public CommonResult<Long> createShare(@Valid @RequestBody LawDocShareDO share) {
        return success(docService.createShare(share, getLoginUserId()));
    }

    @DeleteMapping("/share/delete")
    @Operation(summary = "取消文档授权")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:doc:share')")
    public CommonResult<Boolean> deleteShare(@RequestParam("id") Long id) {
        docService.deleteShare(id);
        return success(true);
    }

    @GetMapping("/share/list")
    @Operation(summary = "获得文档授权列表")
    @PreAuthorize("@ss.hasPermission('law:doc:query')")
    public CommonResult<List<LawDocShareDO>> getShareList(@RequestParam("targetType") Integer targetType,
                                                          @RequestParam("targetId") Long targetId) {
        return success(docService.getShareListByTarget(targetType, targetId));
    }

    @GetMapping("/log/page")
    @Operation(summary = "获得文档操作日志分页（卷宗借阅留痕）")
    @PreAuthorize("@ss.hasPermission('law:doc:query')")
    public CommonResult<PageResult<LawDocLogDO>> getLogPage(
            @Valid PageParam pageParam,
            @RequestParam(value = "fileId", required = false) Long fileId,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "operateType", required = false) Integer operateType) {
        return success(docService.getLogPage(pageParam, fileId, userId, operateType));
    }

}
