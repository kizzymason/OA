package cn.iocoder.yudao.module.law.service.doc;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.file.LawDocFilePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.file.LawDocFileSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.folder.LawDocFolderSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 卷宗文档 Service 接口
 *
 * @author 芋道源码
 */
public interface LawDocService {

    // ========== 目录 ==========

    Long createFolder(@Valid LawDocFolderSaveReqVO createReqVO);

    void updateFolder(@Valid LawDocFolderSaveReqVO updateReqVO);

    void deleteFolder(Long id);

    List<LawDocFolderDO> getFolderListByBiz(Integer bizType, Long bizId);

    LawDocFolderDO getFolder(Long id);

    /**
     * 为案件初始化标准卷宗目录结构
     *
     * 律师行业的卷宗有相对固定的分册规范，新案件立案后自动建好目录，
     * 避免各团队各建各的，导致归档时无法统一检索。
     *
     * @param caseId 案件编号
     * @param caseNo 案件流水号
     */
    void initCaseFolders(Long caseId, String caseNo);

    // ========== 文档 ==========

    Long createFile(@Valid LawDocFileSaveReqVO createReqVO, Long userId);

    /**
     * 更新文档并生成新版本
     */
    void updateFile(@Valid LawDocFileSaveReqVO updateReqVO, Long userId);

    void deleteFile(Long id, Long userId);

    LawDocFileDO getFile(Long id);

    PageResult<LawDocFileDO> getFilePage(LawDocFilePageReqVO pageReqVO);

    List<LawDocFileDO> getFileListByFolderId(Long folderId);

    List<LawDocVersionDO> getVersionListByFileId(Long fileId);

    /**
     * 锁定文档，防止多人同时编辑造成覆盖
     */
    void lockFile(Long id, Long userId);

    void unlockFile(Long id, Long userId);

    /**
     * 记录一次文档操作（查看/下载/打印），用于卷宗借阅留痕
     */
    void recordOperate(Long fileId, Integer operateType, Long userId, String userName, String userIp);

    PageResult<LawDocLogDO> getLogPage(PageParam pageParam, Long fileId, Long userId, Integer operateType);

    // ========== 授权 ==========

    Long createShare(@Valid LawDocShareDO share, Long userId);

    void deleteShare(Long id);

    List<LawDocShareDO> getShareListByTarget(Integer targetType, Long targetId);

    /**
     * 校验用户对文档的权限
     *
     * @param fileId     文档编号
     * @param userId     用户编号
     * @param permission 所需权限，见 LawDocPermissionEnum
     */
    void validateFilePermission(Long fileId, Long userId, Integer permission);

}
