package com.qinlan.module.fabaosi.controller.admin.materialcategory;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.materialcategory.vo.MaterialCategoryPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialcategory.vo.MaterialCategoryRespVO;
import com.qinlan.module.fabaosi.controller.admin.materialcategory.vo.MaterialCategorySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialcategory.MaterialCategoryDO;
import com.qinlan.module.fabaosi.service.materialcategory.MaterialCategoryService;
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
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean;

@Tag(name = "管理后台 - 物资分类")
@RestController
@RequestMapping("/fabaosi/material-category")
@Validated
public class MaterialCategoryController {

    @Resource
    private MaterialCategoryService materialCategoryService;

    @PostMapping("/create")
    @Operation(summary = "创建物资分类")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:create')")
    public CommonResult<Long> createMaterialCategory(@Valid @RequestBody MaterialCategorySaveReqVO createReqVO) {
        return success(materialCategoryService.createMaterialCategory(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新物资分类")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:update')")
    public CommonResult<Boolean> updateMaterialCategory(@Valid @RequestBody MaterialCategorySaveReqVO updateReqVO) {
        materialCategoryService.updateMaterialCategory(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除物资分类")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:delete')")
    public CommonResult<Boolean> deleteMaterialCategory(@RequestParam("id") Long id) {
        materialCategoryService.deleteMaterialCategory(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得物资分类")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:query')")
    public CommonResult<MaterialCategoryRespVO> getMaterialCategory(@RequestParam("id") Long id) {
        MaterialCategoryDO category = materialCategoryService.getMaterialCategory(id);
        return success(toBean(category, MaterialCategoryRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得物资分类分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:query')")
    public CommonResult<PageResult<MaterialCategoryRespVO>> getMaterialCategoryPage(@Valid MaterialCategoryPageReqVO pageReqVO) {
        PageResult<MaterialCategoryDO> pageResult = materialCategoryService.getMaterialCategoryPage(pageReqVO);
        return success(toBean(pageResult, MaterialCategoryRespVO.class));
    }

    @GetMapping("/tree")
    @Operation(summary = "获得物资分类树形列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:query')")
    public CommonResult<List<MaterialCategoryRespVO>> getMaterialCategoryTree() {
        List<MaterialCategoryDO> list = materialCategoryService.getMaterialCategoryTree();
        return success(buildTree(BeanUtils.toBean(list, MaterialCategoryRespVO.class)));
    }

    @GetMapping("/list-by-parent")
    @Operation(summary = "获得指定父分类下的子分类列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:query')")
    public CommonResult<List<MaterialCategoryRespVO>> getMaterialCategoryListByParent(
            @Parameter(name = "parentId", description = "父分类编号（0或不传=根节点）") @RequestParam(required = false) Long parentId) {
        List<MaterialCategoryDO> list = materialCategoryService.getMaterialCategoryListByParentId(
                parentId == null || parentId == 0 ? null : parentId);
        return success(BeanUtils.toBean(list, MaterialCategoryRespVO.class));
    }

    @GetMapping("/warehouse-tree")
    @Operation(summary = "获得指定库房的分类树形列表")
    @Parameter(name = "warehouseId", description = "库房ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:query')")
    public CommonResult<List<MaterialCategoryRespVO>> getWarehouseCategoryTree(@RequestParam("warehouseId") Long warehouseId) {
        List<MaterialCategoryDO> list = materialCategoryService.getWarehouseCategoryTree(warehouseId);
        return success(buildTree(BeanUtils.toBean(list, MaterialCategoryRespVO.class)));
    }

    @GetMapping("/all-warehouse-tree")
    @Operation(summary = "获得所有库房的分类树形列表（跨库房合并）")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:query')")
    public CommonResult<List<MaterialCategoryRespVO>> getAllWarehouseCategoryTree() {
        List<MaterialCategoryDO> list = materialCategoryService.getAllWarehouseCategoryTree();
        return success(buildTree(BeanUtils.toBean(list, MaterialCategoryRespVO.class)));
    }

    @GetMapping("/warehouse-list-by-parent")
    @Operation(summary = "获得指定库房的子分类列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-category:query')")
    public CommonResult<List<MaterialCategoryRespVO>> getWarehouseCategoryListByParent(
            @RequestParam("warehouseId") Long warehouseId,
            @Parameter(name = "parentId", description = "父分类编号（0或不传=根节点）") @RequestParam(required = false) Long parentId) {
        List<MaterialCategoryDO> list = materialCategoryService.getWarehouseCategoryListByParentId(
                warehouseId, parentId == null || parentId == 0 ? null : parentId);
        return success(BeanUtils.toBean(list, MaterialCategoryRespVO.class));
    }

    /**
     * 构建树形结构
     */
    private List<MaterialCategoryRespVO> buildTree(List<MaterialCategoryRespVO> list) {
        Map<Long, List<MaterialCategoryRespVO>> childrenMap = list.stream()
                .filter(node -> node.getParentId() != null)
                .collect(Collectors.groupingBy(MaterialCategoryRespVO::getParentId));
        List<MaterialCategoryRespVO> roots = list.stream()
                .filter(node -> node.getParentId() == null)
                .collect(Collectors.toList());
        for (MaterialCategoryRespVO node : list) {
            node.setChildren(childrenMap.get(node.getId()));
        }
        return roots;
    }

}
