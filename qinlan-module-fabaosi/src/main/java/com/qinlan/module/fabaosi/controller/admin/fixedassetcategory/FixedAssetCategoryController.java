package com.qinlan.module.fabaosi.controller.admin.fixedassetcategory;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.fixedassetcategory.vo.FixedAssetCategoryRespVO;
import com.qinlan.module.fabaosi.controller.admin.fixedassetcategory.vo.FixedAssetCategorySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetcategory.FixedAssetCategoryDO;
import com.qinlan.module.fabaosi.service.fixedassetcategory.FixedAssetCategoryService;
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
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 固定资产分类")
@RestController
@RequestMapping("/fabaosi/fixed-asset-category")
@Validated
public class FixedAssetCategoryController {

    @Resource
    private FixedAssetCategoryService fixedAssetCategoryService;

    @PostMapping("/create")
    @Operation(summary = "创建固定资产分类")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset-category:create')")
    public CommonResult<Long> createFixedAssetCategory(@Valid @RequestBody FixedAssetCategorySaveReqVO createReqVO) {
        return success(fixedAssetCategoryService.createFixedAssetCategory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新固定资产分类")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset-category:update')")
    public CommonResult<Boolean> updateFixedAssetCategory(@Valid @RequestBody FixedAssetCategorySaveReqVO updateReqVO) {
        fixedAssetCategoryService.updateFixedAssetCategory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除固定资产分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset-category:delete')")
    public CommonResult<Boolean> deleteFixedAssetCategory(@RequestParam("id") Long id) {
        fixedAssetCategoryService.deleteFixedAssetCategory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得固定资产分类")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset-category:query')")
    public CommonResult<FixedAssetCategoryRespVO> getFixedAssetCategory(@RequestParam("id") Long id) {
        FixedAssetCategoryDO category = fixedAssetCategoryService.getFixedAssetCategory(id);
        return success(BeanUtils.toBean(category, FixedAssetCategoryRespVO.class));
    }

    @GetMapping("/tree")
    @Operation(summary = "获得固定资产分类树形列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset-category:query')")
    public CommonResult<List<FixedAssetCategoryRespVO>> getFixedAssetCategoryTree() {
        List<FixedAssetCategoryDO> list = fixedAssetCategoryService.getFixedAssetCategoryTree();
        return success(buildTree(BeanUtils.toBean(list, FixedAssetCategoryRespVO.class)));
    }

    @GetMapping("/list-by-parent")
    @Operation(summary = "获得指定父分类下的子分类列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset-category:query')")
    public CommonResult<List<FixedAssetCategoryRespVO>> getFixedAssetCategoryListByParent(
            @Parameter(name = "parentId", description = "父分类编号（0或不传=根节点）") @RequestParam(required = false) Long parentId) {
        List<FixedAssetCategoryDO> list = fixedAssetCategoryService.getFixedAssetCategoryListByParentId(
                parentId == null || parentId == 0 ? null : parentId);
        return success(BeanUtils.toBean(list, FixedAssetCategoryRespVO.class));
    }

    /**
     * 构建树形结构
     */
    private List<FixedAssetCategoryRespVO> buildTree(List<FixedAssetCategoryRespVO> list) {
        Map<Long, List<FixedAssetCategoryRespVO>> childrenMap = list.stream()
                .filter(node -> node.getParentId() != null)
                .collect(Collectors.groupingBy(FixedAssetCategoryRespVO::getParentId));
        List<FixedAssetCategoryRespVO> roots = list.stream()
                .filter(node -> node.getParentId() == null)
                .collect(Collectors.toList());
        for (FixedAssetCategoryRespVO node : list) {
            node.setChildren(childrenMap.get(node.getId()));
        }
        return roots;
    }

}
