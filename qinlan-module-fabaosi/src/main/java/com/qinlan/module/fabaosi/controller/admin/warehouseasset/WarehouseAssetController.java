package com.qinlan.module.fabaosi.controller.admin.warehouseasset;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetImportVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetRespVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouseasset.WarehouseAssetChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouseasset.WarehouseAssetDO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouse.WarehouseDO;
import com.qinlan.module.fabaosi.dal.mysql.warehouse.WarehouseMapper;
import com.qinlan.module.fabaosi.service.warehouseasset.WarehouseAssetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean;

@Tag(name = "管理后台 - 库房资产")
@RestController
@RequestMapping("/fabaosi/warehouse-asset")
@Validated
public class WarehouseAssetController {

    @Resource
    private WarehouseAssetService warehouseAssetService;

    @Resource
    private WarehouseMapper warehouseMapper;

    @PostMapping("/create")
    @Operation(summary = "创建库房资产")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse-asset:create')")
    public CommonResult<Long> createWarehouseAsset(@Valid @RequestBody WarehouseAssetSaveReqVO createReqVO) {
        return success(warehouseAssetService.createWarehouseAsset(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新库房资产")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse-asset:update')")
    public CommonResult<Boolean> updateWarehouseAsset(@Valid @RequestBody WarehouseAssetSaveReqVO updateReqVO) {
        warehouseAssetService.updateWarehouseAsset(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除库房资产")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse-asset:delete')")
    public CommonResult<Boolean> deleteWarehouseAsset(@RequestParam("id") Long id) {
        warehouseAssetService.deleteWarehouseAsset(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得库房资产")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse-asset:query')")
    public CommonResult<WarehouseAssetRespVO> getWarehouseAsset(@RequestParam("id") Long id) {
        WarehouseAssetDO asset = warehouseAssetService.getWarehouseAsset(id);
        return success(toBean(asset, WarehouseAssetRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得库房资产分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse-asset:query')")
    public CommonResult<PageResult<WarehouseAssetRespVO>> getWarehouseAssetPage(@Valid WarehouseAssetPageReqVO pageReqVO) {
        PageResult<WarehouseAssetDO> pageResult = warehouseAssetService.getWarehouseAssetPage(pageReqVO);
        PageResult<WarehouseAssetRespVO> voPage = toBean(pageResult, WarehouseAssetRespVO.class);
        // 批量填充库房名称
        if (!voPage.getList().isEmpty()) {
            Set<Long> warehouseIds = voPage.getList().stream()
                    .map(WarehouseAssetRespVO::getWarehouseId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            if (!warehouseIds.isEmpty()) {
                List<WarehouseDO> warehouses = warehouseMapper.selectBatchIds(warehouseIds);
                Map<Long, String> nameMap = warehouses.stream()
                        .collect(Collectors.toMap(WarehouseDO::getId, WarehouseDO::getWarehouseName, (a, b) -> a));
                for (WarehouseAssetRespVO vo : voPage.getList()) {
                    if (vo.getWarehouseId() != null) {
                        vo.setWarehouseName(nameMap.getOrDefault(vo.getWarehouseId(), ""));
                    }
                }
            }
        }
        return success(voPage);
    }

    @PutMapping("/change")
    @Operation(summary = "变更库房资产")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse-asset:update')")
    public CommonResult<Boolean> changeWarehouseAsset(@Valid @RequestBody WarehouseAssetChangeReqVO changeReqVO) {
        warehouseAssetService.changeWarehouseAsset(changeReqVO);
        return success(true);
    }

    @GetMapping("/change-history")
    @Operation(summary = "查询资产变更记录")
    @Parameter(name = "id", description = "资产编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse-asset:query')")
    public CommonResult<List<WarehouseAssetChangeDO>> getChangeHistory(@RequestParam("id") Long id) {
        List<WarehouseAssetChangeDO> list = warehouseAssetService.getChangeHistory(id);
        return success(list);
    }

    @PostMapping("/import")
    @Operation(summary = "导入库房资产")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse-asset:import')")
    public CommonResult<Integer> importWarehouseAsset(
            @RequestParam("warehouseId") Long warehouseId,
            @RequestParam("file") MultipartFile file) throws Exception {
        List<WarehouseAssetImportVO> importList = ExcelUtils.read(file, WarehouseAssetImportVO.class);
        int count = warehouseAssetService.importWarehouseAsset(warehouseId, importList);
        return success(count);
    }

}
