package com.qinlan.module.fabaosi.controller.admin.warehouse;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.warehouse.vo.WarehousePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouse.vo.WarehouseRespVO;
import com.qinlan.module.fabaosi.controller.admin.warehouse.vo.WarehouseSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouse.WarehouseDO;
import com.qinlan.module.fabaosi.dal.mysql.warehouse.WarehouseMapper;
import com.qinlan.module.fabaosi.service.warehouse.WarehouseService;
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
import static cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean;

@Tag(name = "管理后台 - 库房管理")
@RestController
@RequestMapping("/fabaosi/warehouse")
@Validated
public class WarehouseController {

    @Resource
    private WarehouseService warehouseService;

    @Resource
    private WarehouseMapper warehouseMapper;

    @PostMapping("/create")
    @Operation(summary = "创建库房")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse:create')")
    public CommonResult<Long> createWarehouse(@Valid @RequestBody WarehouseSaveReqVO createReqVO) {
        return success(warehouseService.createWarehouse(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新库房")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse:update')")
    public CommonResult<Boolean> updateWarehouse(@Valid @RequestBody WarehouseSaveReqVO updateReqVO) {
        warehouseService.updateWarehouse(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除库房")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse:delete')")
    public CommonResult<Boolean> deleteWarehouse(@RequestParam("id") Long id) {
        warehouseService.deleteWarehouse(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得库房")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse:query')")
    public CommonResult<WarehouseRespVO> getWarehouse(@RequestParam("id") Long id) {
        WarehouseDO warehouse = warehouseService.getWarehouse(id);
        return success(toBean(warehouse, WarehouseRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得库房分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse:query')")
    public CommonResult<PageResult<WarehouseRespVO>> getWarehousePage(@Valid WarehousePageReqVO pageReqVO) {
        PageResult<WarehouseDO> pageResult = warehouseService.getWarehousePage(pageReqVO);
        return success(toBean(pageResult, WarehouseRespVO.class));
    }

    @GetMapping("/simple-list")
    @Operation(summary = "获得库房简单列表（用于标签页筛选）")
    @PreAuthorize("@ss.hasPermission('fabaosi:warehouse:query')")
    public CommonResult<List<WarehouseRespVO>> getWarehouseSimpleList() {
        List<WarehouseDO> list = warehouseMapper.selectList();
        return success(toBean(list, WarehouseRespVO.class));
    }

}
