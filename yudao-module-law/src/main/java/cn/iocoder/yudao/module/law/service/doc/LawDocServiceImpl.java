package cn.iocoder.yudao.module.law.service.doc;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.file.LawDocFilePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.file.LawDocFileSaveReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.folder.LawDocFolderSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.cases.LawCaseMemberDO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.*;
import cn.iocoder.yudao.module.law.dal.mysql.cases.LawCaseMemberMapper;
import cn.iocoder.yudao.module.law.dal.mysql.doc.*;
import cn.iocoder.yudao.module.law.enums.doc.LawDocOperateTypeEnum;
import cn.iocoder.yudao.module.law.enums.doc.LawDocPermissionEnum;
import cn.iocoder.yudao.module.law.enums.doc.LawDocSecretLevelEnum;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScope;
import cn.iocoder.yudao.module.law.framework.datapermission.core.LawDataScopeProvider;
import cn.iocoder.yudao.module.system.api.user.AdminUserApi;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.law.enums.ErrorCodeConstants.*;

/**
 * 卷宗文档 Service 实现类
 *
 * @author 芋道源码
 */
@Service
@Validated
@Slf4j
public class LawDocServiceImpl implements LawDocService {

    /**
     * 归属类型：案件卷宗
     */
    private static final Integer BIZ_TYPE_CASE = 1;
    /**
     * 授权对象类型：文档
     */
    private static final Integer TARGET_TYPE_FILE = 1;
    /**
     * 被授权主体类型：用户
     */
    private static final Integer PRINCIPAL_TYPE_USER = 1;

    /**
     * 案件标准卷宗目录，依照律师办案档案的常规分册方式
     */
    private static final List<String> CASE_STANDARD_FOLDERS = Arrays.asList(
            "01 委托材料", "02 当事人材料", "03 证据材料", "04 法律文书",
            "05 庭审记录", "06 裁判文书", "07 执行材料", "08 内部工作底稿");

    @Resource
    private LawDocFolderMapper docFolderMapper;
    @Resource
    private LawDocFileMapper docFileMapper;
    @Resource
    private LawDocVersionMapper docVersionMapper;
    @Resource
    private LawDocShareMapper docShareMapper;
    @Resource
    private LawDocLogMapper docLogMapper;
    @Resource
    private LawCaseMemberMapper caseMemberMapper;

    @Resource
    private LawDataScopeProvider dataScopeProvider;
    @Resource
    private AdminUserApi adminUserApi;

    // ========== 目录 ==========

    @Override
    public Long createFolder(LawDocFolderSaveReqVO createReqVO) {
        validateFolderNameUnique(null, createReqVO.getParentId(), createReqVO.getName());
        LawDocFolderDO folder = BeanUtils.toBean(createReqVO, LawDocFolderDO.class);
        folder.setPath(buildPath(createReqVO.getParentId(), createReqVO.getName()));
        folder.setSystemFlag(Boolean.FALSE);
        folder.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        docFolderMapper.insert(folder);
        return folder.getId();
    }

    @Override
    public void updateFolder(LawDocFolderSaveReqVO updateReqVO) {
        LawDocFolderDO folder = validateFolderExists(updateReqVO.getId());
        validateFolderNameUnique(updateReqVO.getId(), updateReqVO.getParentId(), updateReqVO.getName());
        // 不能移动到自己的子目录下，否则目录树会形成环
        if (!Objects.equals(folder.getParentId(), updateReqVO.getParentId())) {
            validateParentNotChild(updateReqVO.getId(), updateReqVO.getParentId());
        }
        LawDocFolderDO update = BeanUtils.toBean(updateReqVO, LawDocFolderDO.class);
        update.setPath(buildPath(updateReqVO.getParentId(), updateReqVO.getName()));
        docFolderMapper.updateById(update);
    }

    private void validateParentNotChild(Long id, Long parentId) {
        Long currentId = parentId;
        for (int i = 0; i < 16 && currentId != null && !LawDocFolderDO.PARENT_ID_ROOT.equals(currentId); i++) {
            if (Objects.equals(currentId, id)) {
                throw exception(DOC_FOLDER_PARENT_IS_CHILD);
            }
            LawDocFolderDO parent = docFolderMapper.selectById(currentId);
            if (parent == null) {
                return;
            }
            currentId = parent.getParentId();
        }
    }

    private String buildPath(Long parentId, String name) {
        if (parentId == null || LawDocFolderDO.PARENT_ID_ROOT.equals(parentId)) {
            return "/" + name;
        }
        LawDocFolderDO parent = docFolderMapper.selectById(parentId);
        return (parent == null ? "" : StrUtil.blankToDefault(parent.getPath(), "")) + "/" + name;
    }

    private void validateFolderNameUnique(Long id, Long parentId, String name) {
        LawDocFolderDO folder = docFolderMapper.selectByParentIdAndName(parentId, name);
        if (folder != null && !Objects.equals(folder.getId(), id)) {
            throw exception(DOC_FOLDER_NAME_DUPLICATE);
        }
    }

    @Override
    public void deleteFolder(Long id) {
        validateFolderExists(id);
        if (docFolderMapper.selectCountByParentId(id) > 0 || docFileMapper.selectCountByFolderId(id) > 0) {
            throw exception(DOC_FOLDER_EXITS_CHILDREN);
        }
        docFolderMapper.deleteById(id);
    }

    private LawDocFolderDO validateFolderExists(Long id) {
        LawDocFolderDO folder = docFolderMapper.selectById(id);
        if (folder == null) {
            throw exception(DOC_FOLDER_NOT_EXISTS);
        }
        return folder;
    }

    @Override
    public LawDocFolderDO getFolder(Long id) {
        return docFolderMapper.selectById(id);
    }

    @Override
    public List<LawDocFolderDO> getFolderListByBiz(Integer bizType, Long bizId) {
        return docFolderMapper.selectListByBiz(bizType, bizId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initCaseFolders(Long caseId, String caseNo) {
        // 已初始化过则跳过
        if (CollUtil.isNotEmpty(docFolderMapper.selectListByBiz(BIZ_TYPE_CASE, caseId))) {
            return;
        }
        Long officeId = dataScopeProvider.getLoginUserOfficeId();
        // 1. 案件根目录
        LawDocFolderDO root = new LawDocFolderDO()
                .setParentId(LawDocFolderDO.PARENT_ID_ROOT)
                .setName(caseNo)
                .setPath("/" + caseNo)
                .setBizType(BIZ_TYPE_CASE)
                .setBizId(caseId)
                .setSecretLevel(LawDocSecretLevelEnum.CONFIDENTIAL.getLevel())
                .setSystemFlag(Boolean.TRUE)
                .setSort(0);
        root.setOfficeId(officeId);
        docFolderMapper.insert(root);
        // 2. 标准分册
        List<LawDocFolderDO> children = new ArrayList<>();
        for (int i = 0; i < CASE_STANDARD_FOLDERS.size(); i++) {
            String name = CASE_STANDARD_FOLDERS.get(i);
            LawDocFolderDO child = new LawDocFolderDO()
                    .setParentId(root.getId())
                    .setName(name)
                    .setPath(root.getPath() + "/" + name)
                    .setBizType(BIZ_TYPE_CASE)
                    .setBizId(caseId)
                    .setSecretLevel(LawDocSecretLevelEnum.CONFIDENTIAL.getLevel())
                    .setSystemFlag(Boolean.TRUE)
                    .setSort(i + 1);
            child.setOfficeId(officeId);
            children.add(child);
        }
        docFolderMapper.insertBatch(children);
    }

    // ========== 文档 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFile(LawDocFileSaveReqVO createReqVO, Long userId) {
        validateFolderExists(createReqVO.getFolderId());
        LawDocFileDO file = BeanUtils.toBean(createReqVO, LawDocFileDO.class);
        file.setVersion(1);
        file.setOwnerUserId(userId);
        file.setDownloadCount(0);
        file.setViewCount(0);
        file.setArchived(Boolean.FALSE);
        file.setOfficeId(dataScopeProvider.getLoginUserOfficeId());
        docFileMapper.insert(file);
        // 生成首个版本
        saveVersion(file, userId, createReqVO.getChangeLog(), 1);
        recordOperate(file.getId(), LawDocOperateTypeEnum.UPLOAD.getType(), userId, null, null);
        return file.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFile(LawDocFileSaveReqVO updateReqVO, Long userId) {
        LawDocFileDO file = validateFileExists(updateReqVO.getId());
        // 被他人锁定时不允许更新，避免覆盖他人正在编辑的内容
        if (file.getLockUserId() != null && !ObjUtil.equal(file.getLockUserId(), userId)) {
            throw exception(DOC_FILE_LOCKED, getUserName(file.getLockUserId()));
        }
        validateFilePermission(updateReqVO.getId(), userId, LawDocPermissionEnum.WRITE.getLevel());

        LawDocFileDO update = BeanUtils.toBean(updateReqVO, LawDocFileDO.class);
        // 文件 URL 变化说明上传了新文件，版本号 +1 并留存历史版本
        boolean newVersion = StrUtil.isNotBlank(updateReqVO.getUrl())
                && !StrUtil.equals(updateReqVO.getUrl(), file.getUrl());
        int version = ObjUtil.defaultIfNull(file.getVersion(), 1);
        if (newVersion) {
            version = version + 1;
            update.setVersion(version);
        }
        docFileMapper.updateById(update);
        if (newVersion) {
            LawDocFileDO merged = docFileMapper.selectById(updateReqVO.getId());
            saveVersion(merged, userId, updateReqVO.getChangeLog(), version);
        }
        recordOperate(updateReqVO.getId(), LawDocOperateTypeEnum.UPDATE.getType(), userId, null, null);
    }

    private void saveVersion(LawDocFileDO file, Long userId, String changeLog, int version) {
        docVersionMapper.insert(new LawDocVersionDO()
                .setFileId(file.getId()).setVersion(version)
                .setName(file.getName()).setUrl(file.getUrl()).setSize(file.getSize())
                .setFileHash(file.getFileHash()).setUserId(userId)
                .setChangeLog(StrUtil.blankToDefault(changeLog, "版本 " + version)));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Long id, Long userId) {
        validateFileExists(id);
        validateFilePermission(id, userId, LawDocPermissionEnum.OWNER.getLevel());
        docFileMapper.deleteById(id);
        docVersionMapper.deleteByFileId(id);
        docShareMapper.deleteByTarget(TARGET_TYPE_FILE, id);
        recordOperate(id, LawDocOperateTypeEnum.DELETE.getType(), userId, null, null);
    }

    private LawDocFileDO validateFileExists(Long id) {
        LawDocFileDO file = docFileMapper.selectById(id);
        if (file == null) {
            throw exception(DOC_FILE_NOT_EXISTS);
        }
        return file;
    }

    @Override
    public LawDocFileDO getFile(Long id) {
        return docFileMapper.selectById(id);
    }

    @Override
    public PageResult<LawDocFileDO> getFilePage(LawDocFilePageReqVO pageReqVO) {
        return docFileMapper.selectPage(pageReqVO);
    }

    @Override
    public List<LawDocFileDO> getFileListByFolderId(Long folderId) {
        return docFileMapper.selectListByFolderId(folderId);
    }

    @Override
    public List<LawDocVersionDO> getVersionListByFileId(Long fileId) {
        return docVersionMapper.selectListByFileId(fileId);
    }

    @Override
    public void lockFile(Long id, Long userId) {
        LawDocFileDO file = validateFileExists(id);
        if (file.getLockUserId() != null && !ObjUtil.equal(file.getLockUserId(), userId)) {
            throw exception(DOC_FILE_LOCKED, getUserName(file.getLockUserId()));
        }
        docFileMapper.updateById(new LawDocFileDO().setId(id)
                .setLockUserId(userId).setLockTime(LocalDateTime.now()));
        recordOperate(id, LawDocOperateTypeEnum.LOCK.getType(), userId, null, null);
    }

    @Override
    public void unlockFile(Long id, Long userId) {
        LawDocFileDO file = validateFileExists(id);
        if (file.getLockUserId() != null && !ObjUtil.equal(file.getLockUserId(), userId)) {
            throw exception(DOC_FILE_NOT_LOCKED_BY_SELF);
        }
        // updateById 会忽略 null 字段，解锁需要显式置空，故走 Mapper 的自定义方法
        docFileMapper.clearLock(id);
        recordOperate(id, LawDocOperateTypeEnum.UNLOCK.getType(), userId, null, null);
    }

    @Override
    public void recordOperate(Long fileId, Integer operateType, Long userId, String userName, String userIp) {
        LawDocFileDO file = docFileMapper.selectById(fileId);
        docLogMapper.insert(new LawDocLogDO()
                .setFileId(fileId)
                .setFileName(file != null ? file.getName() : null)
                .setOperateType(operateType)
                .setUserId(userId)
                .setUserName(StrUtil.blankToDefault(userName, getUserName(userId)))
                .setUserIp(userIp));
        // 累计查看/下载次数
        if (file == null) {
            return;
        }
        if (ObjUtil.equal(operateType, LawDocOperateTypeEnum.VIEW.getType())) {
            docFileMapper.updateById(new LawDocFileDO().setId(fileId)
                    .setViewCount(ObjUtil.defaultIfNull(file.getViewCount(), 0) + 1));
        } else if (ObjUtil.equal(operateType, LawDocOperateTypeEnum.DOWNLOAD.getType())) {
            docFileMapper.updateById(new LawDocFileDO().setId(fileId)
                    .setDownloadCount(ObjUtil.defaultIfNull(file.getDownloadCount(), 0) + 1));
        }
    }

    @Override
    public PageResult<LawDocLogDO> getLogPage(PageParam pageParam, Long fileId, Long userId, Integer operateType) {
        return docLogMapper.selectPage(pageParam, fileId, userId, operateType);
    }

    // ========== 授权 ==========

    @Override
    public Long createShare(LawDocShareDO share, Long userId) {
        share.setId(null);
        share.setGrantUserId(userId);
        docShareMapper.insert(share);
        return share.getId();
    }

    @Override
    public void deleteShare(Long id) {
        docShareMapper.deleteById(id);
    }

    @Override
    public List<LawDocShareDO> getShareListByTarget(Integer targetType, Long targetId) {
        return docShareMapper.selectListByTarget(targetType, targetId);
    }

    @Override
    public void validateFilePermission(Long fileId, Long userId, Integer permission) {
        LawDocFileDO file = validateFileExists(fileId);
        // 1. 文档归属人拥有完全控制
        if (ObjUtil.equal(file.getOwnerUserId(), userId)) {
            return;
        }
        // 2. 公开文档，全所可读
        if (ObjUtil.equal(file.getSecretLevel(), LawDocSecretLevelEnum.PUBLIC.getLevel())
                && LawDocPermissionEnum.satisfy(LawDocPermissionEnum.DOWNLOAD.getLevel(), permission)) {
            return;
        }
        // 3. 案件卷宗：办案团队成员按其案件写权限判定
        if (ObjUtil.equal(file.getBizType(), BIZ_TYPE_CASE) && file.getBizId() != null) {
            LawCaseMemberDO member = caseMemberMapper.selectByCaseIdAndUserId(file.getBizId(), userId);
            if (member != null) {
                Integer owned = Boolean.TRUE.equals(member.getWritePermission())
                        ? LawDocPermissionEnum.WRITE.getLevel() : LawDocPermissionEnum.DOWNLOAD.getLevel();
                if (LawDocPermissionEnum.satisfy(owned, permission)) {
                    return;
                }
            }
        }
        // 4. 显式授权
        List<LawDocShareDO> shares = docShareMapper.selectListByPrincipal(
                TARGET_TYPE_FILE, fileId, java.util.Collections.singletonList(userId));
        for (LawDocShareDO share : shares) {
            if (!ObjUtil.equal(share.getPrincipalType(), PRINCIPAL_TYPE_USER)) {
                continue;
            }
            if (share.getExpireTime() != null && share.getExpireTime().isBefore(LocalDateTime.now())) {
                continue;
            }
            if (LawDocPermissionEnum.satisfy(share.getPermission(), permission)) {
                return;
            }
        }
        // 5. 拥有全所数据范围的管理者，可读非机密文档
        LawDataScope dataScope = dataScopeProvider.getDataScope(userId);
        if (dataScope != null && Boolean.TRUE.equals(dataScope.getAll())
                && !LawDocSecretLevelEnum.isTopSecret(file.getSecretLevel())
                && LawDocPermissionEnum.satisfy(LawDocPermissionEnum.READ.getLevel(), permission)) {
            return;
        }
        throw exception(DOC_FILE_NO_PERMISSION, LawDocPermissionEnum.getNameByLevel(permission));
    }

    private String getUserName(Long userId) {
        if (userId == null) {
            return null;
        }
        AdminUserRespDTO user = adminUserApi.getUser(userId);
        return user != null ? user.getNickname() : null;
    }

}
