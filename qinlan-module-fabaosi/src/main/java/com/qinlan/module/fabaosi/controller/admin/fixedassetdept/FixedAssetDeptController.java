package com.qinlan.module.fabaosi.controller.admin.fixedassetdept;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetdept.FixedAssetDeptDO;
import com.qinlan.module.fabaosi.service.fixedassetdept.FixedAssetDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "管理后台 - 固定资产部门")
@RestController
@RequestMapping("/fabaosi/fixed-asset-dept")
@Validated
public class FixedAssetDeptController {

    @Resource
    private FixedAssetDeptService fixedAssetDeptService;

    @GetMapping("/tree")
    @Operation(summary = "获得部门树形列表")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:query')")
    public CommonResult<List<DeptRespVO>> getDeptTree() {
        List<FixedAssetDeptDO> list = fixedAssetDeptService.getDeptTree();
        return success(buildTree(BeanUtils.toBean(list, DeptRespVO.class)));
    }

    @GetMapping("/list-by-parent")
    @Operation(summary = "获得指定父部门的子部门列表")
    @Parameter(name = "parentId", description = "父部门ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:query')")
    public CommonResult<List<DeptRespVO>> getDeptListByParent(@RequestParam("parentId") Long parentId) {
        List<FixedAssetDeptDO> list = fixedAssetDeptService.getDeptListByParentId(parentId);
        return success(BeanUtils.toBean(list, DeptRespVO.class));
    }

    @PostMapping("/create")
    @Operation(summary = "新增部门")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:create')")
    public CommonResult<Long> createDept(@Validated @RequestBody DeptSaveReqVO reqVO) {
        FixedAssetDeptDO dept = BeanUtils.toBean(reqVO, FixedAssetDeptDO.class);
        return success(fixedAssetDeptService.createDept(dept));
    }

    @PutMapping("/update")
    @Operation(summary = "修改部门")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:update')")
    public CommonResult<Boolean> updateDept(@Validated @RequestBody DeptSaveReqVO reqVO) {
        FixedAssetDeptDO dept = BeanUtils.toBean(reqVO, FixedAssetDeptDO.class);
        fixedAssetDeptService.updateDept(dept);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除部门")
    @Parameter(name = "id", description = "部门ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:delete')")
    public CommonResult<Boolean> deleteDept(@RequestParam("id") Long id) {
        fixedAssetDeptService.deleteDept(id);
        return success(true);
    }

    // ========== 内部方法 ==========

    private List<DeptRespVO> buildTree(List<DeptRespVO> list) {
        Map<Long, List<DeptRespVO>> childrenMap = list.stream()
                .filter(v -> v.getParentId() != null && v.getParentId() != 0)
                .collect(Collectors.groupingBy(DeptRespVO::getParentId));
        list.forEach(v -> v.setChildren(childrenMap.get(v.getId())));
        return list.stream()
                .filter(v -> v.getParentId() == null || v.getParentId() == 0)
                .collect(Collectors.toList());
    }

    private static <T> CommonResult<T> success(T data) {
        return CommonResult.success(data);
    }

    // ========== VO ==========

    @Data
    public static class DeptRespVO {
        private Long id;
        private Long parentId;
        private String name;
        private Integer sort;
        private List<DeptRespVO> children;
    }

    @Data
    public static class DeptSaveReqVO {
        private Long id;
        @NotNull(message = "父部门ID不能为空")
        private Long parentId;
        @NotBlank(message = "部门名称不能为空")
        private String name;
        private Integer sort;
    }

}
