package cn.iocoder.yudao.module.law.controller.admin.doc;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge.LawKnowledgeArticlePageReqVO;
import cn.iocoder.yudao.module.law.controller.admin.doc.vo.knowledge.LawKnowledgeArticleSaveReqVO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawKnowledgeArticleDO;
import cn.iocoder.yudao.module.law.dal.dataobject.doc.LawKnowledgeCategoryDO;
import cn.iocoder.yudao.module.law.service.doc.LawKnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserId;

@Tag(name = "管理后台 - 律所知识库")
@RestController
@RequestMapping("/law/knowledge")
@Validated
public class LawKnowledgeController {

    @Resource
    private LawKnowledgeService knowledgeService;

    @PostMapping("/category/create")
    @Operation(summary = "创建知识库分类")
    @PreAuthorize("@ss.hasPermission('law:knowledge:create')")
    public CommonResult<Long> createCategory(@Valid @RequestBody LawKnowledgeCategoryDO category) {
        return success(knowledgeService.createCategory(category));
    }

    @PutMapping("/category/update")
    @Operation(summary = "更新知识库分类")
    @PreAuthorize("@ss.hasPermission('law:knowledge:update')")
    public CommonResult<Boolean> updateCategory(@Valid @RequestBody LawKnowledgeCategoryDO category) {
        knowledgeService.updateCategory(category);
        return success(true);
    }

    @DeleteMapping("/category/delete")
    @Operation(summary = "删除知识库分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:knowledge:delete')")
    public CommonResult<Boolean> deleteCategory(@RequestParam("id") Long id) {
        knowledgeService.deleteCategory(id);
        return success(true);
    }

    @GetMapping("/category/list")
    @Operation(summary = "获得知识库分类列表")
    public CommonResult<List<LawKnowledgeCategoryDO>> getCategoryList(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "status", required = false) Integer status) {
        return success(knowledgeService.getCategoryList(name, status));
    }

    @PostMapping("/article/create")
    @Operation(summary = "创建知识库文章")
    @PreAuthorize("@ss.hasPermission('law:knowledge:create')")
    public CommonResult<Long> createArticle(@Valid @RequestBody LawKnowledgeArticleSaveReqVO reqVO) {
        return success(knowledgeService.createArticle(reqVO, getLoginUserId()));
    }

    @PutMapping("/article/update")
    @Operation(summary = "更新知识库文章")
    @PreAuthorize("@ss.hasPermission('law:knowledge:update')")
    public CommonResult<Boolean> updateArticle(@Valid @RequestBody LawKnowledgeArticleSaveReqVO reqVO) {
        knowledgeService.updateArticle(reqVO);
        return success(true);
    }

    @PutMapping("/article/update-status")
    @Operation(summary = "发布/下架知识库文章")
    @PreAuthorize("@ss.hasPermission('law:knowledge:update')")
    public CommonResult<Boolean> updateArticleStatus(@RequestParam("id") Long id,
                                                     @RequestParam("status") Integer status) {
        knowledgeService.updateArticleStatus(id, status);
        return success(true);
    }

    @DeleteMapping("/article/delete")
    @Operation(summary = "删除知识库文章")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('law:knowledge:delete')")
    public CommonResult<Boolean> deleteArticle(@RequestParam("id") Long id) {
        knowledgeService.deleteArticle(id);
        return success(true);
    }

    @GetMapping("/article/get")
    @Operation(summary = "获得知识库文章详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    public CommonResult<LawKnowledgeArticleDO> getArticle(@RequestParam("id") Long id) {
        return success(knowledgeService.getArticle(id, true));
    }

    @GetMapping("/article/page")
    @Operation(summary = "获得知识库文章分页")
    public CommonResult<PageResult<LawKnowledgeArticleDO>> getArticlePage(
            @Valid LawKnowledgeArticlePageReqVO pageReqVO) {
        return success(knowledgeService.getArticlePage(pageReqVO));
    }

}
