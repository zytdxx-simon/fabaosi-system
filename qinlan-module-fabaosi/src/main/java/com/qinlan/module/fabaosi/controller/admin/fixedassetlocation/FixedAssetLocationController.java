package com.qinlan.module.fabaosi.controller.admin.fixedassetlocation;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetlocation.FixedAssetLocationDO;
import com.qinlan.module.fabaosi.service.fixedassetlocation.FixedAssetLocationService;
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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Tag(name = "管理后台 - 固定资产地点")
@RestController
@RequestMapping("/fabaosi/fixed-asset-location")
@Validated
public class FixedAssetLocationController {

    @Resource
    private FixedAssetLocationService fixedAssetLocationService;

    @GetMapping("/tree")
    @Operation(summary = "获得地点树形列表")
    @Parameter(name = "deptId", description = "部门ID，不传则返回全部")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:query')")
    public CommonResult<List<LocationRespVO>> getLocationTree(@RequestParam(value = "deptId", required = false) Long deptId) {
        List<FixedAssetLocationDO> list = fixedAssetLocationService.getLocationTree(deptId);
        return success(buildTree(BeanUtils.toBean(list, LocationRespVO.class)));
    }

    @GetMapping("/list-by-parent")
    @Operation(summary = "获得指定地点的子地点列表")
    @Parameter(name = "parentId", description = "父地点ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:query')")
    public CommonResult<List<LocationRespVO>> getLocationListByParent(@RequestParam("parentId") Long parentId) {
        List<FixedAssetLocationDO> list = fixedAssetLocationService.getLocationListByParentId(parentId);
        return success(BeanUtils.toBean(list, LocationRespVO.class));
    }

    @PostMapping("/create")
    @Operation(summary = "新增地点")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:create')")
    public CommonResult<Long> createLocation(@Validated @RequestBody LocationSaveReqVO reqVO) {
        FixedAssetLocationDO location = BeanUtils.toBean(reqVO, FixedAssetLocationDO.class);
        return success(fixedAssetLocationService.createLocation(location));
    }

    @PutMapping("/update")
    @Operation(summary = "修改地点")
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:update')")
    public CommonResult<Boolean> updateLocation(@Validated @RequestBody LocationSaveReqVO reqVO) {
        FixedAssetLocationDO location = BeanUtils.toBean(reqVO, FixedAssetLocationDO.class);
        fixedAssetLocationService.updateLocation(location);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除地点")
    @Parameter(name = "id", description = "地点ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:fixed-asset:delete')")
    public CommonResult<Boolean> deleteLocation(@RequestParam("id") Long id) {
        fixedAssetLocationService.deleteLocation(id);
        return success(true);
    }

    // ========== 内部方法 ==========

    private List<LocationRespVO> buildTree(List<LocationRespVO> list) {
        Map<Long, List<LocationRespVO>> childrenMap = list.stream()
                .filter(v -> v.getParentId() != null && v.getParentId() != 0)
                .collect(Collectors.groupingBy(LocationRespVO::getParentId));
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
    public static class LocationRespVO {
        private Long id;
        private Long deptId;
        private Long parentId;
        private String name;
        private Integer sort;
        private List<LocationRespVO> children;
    }

    @Data
    public static class LocationSaveReqVO {
        private Long id;
        private Long deptId;
        @NotNull(message = "父地点ID不能为空")
        private Long parentId;
        @NotBlank(message = "地点名称不能为空")
        private String name;
        private Integer sort;
    }

}
