package com.qinlan.module.fabaosi.controller.admin.inventorycheck;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo.*;
import com.qinlan.module.fabaosi.dal.dataobject.inventorycheck.InventoryCheckDO;
import com.qinlan.module.fabaosi.dal.dataobject.inventorycheck.InventoryCheckItemDO;
import com.qinlan.module.fabaosi.service.inventorycheck.InventoryCheckService;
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
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 盘点 Controller
 *
 * @author 法宝寺
 */
@Tag(name = "管理后台 - 盘点管理")
@RestController
@RequestMapping("/fabaosi/inventory-check")
@Validated
public class InventoryCheckController {

    @Resource
    private InventoryCheckService inventoryCheckService;

    @PostMapping("/create")
    @Operation(summary = "创建盘点单")
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:create')")
    public CommonResult<Long> createInventoryCheck(@Valid @RequestBody InventoryCheckSaveReqVO createReqVO) {
        return success(inventoryCheckService.createInventoryCheck(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新盘点单")
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:update')")
    public CommonResult<Boolean> updateInventoryCheck(@Valid @RequestBody InventoryCheckSaveReqVO updateReqVO) {
        inventoryCheckService.updateInventoryCheck(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除盘点单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:delete')")
    public CommonResult<Boolean> deleteInventoryCheck(@RequestParam("id") Long id) {
        inventoryCheckService.deleteInventoryCheck(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得盘点单详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:query')")
    public CommonResult<InventoryCheckRespVO> getInventoryCheck(@RequestParam("id") Long id) {
        InventoryCheckDO checkDO = inventoryCheckService.getInventoryCheck(id);
        InventoryCheckRespVO respVO = BeanUtils.toBean(checkDO, InventoryCheckRespVO.class);
        if (checkDO != null) {
            List<InventoryCheckItemDO> items = inventoryCheckService.getCheckItemList(id);
            respVO.setItems(BeanUtils.toBean(items, InventoryCheckItemVO.class));
        }
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得盘点单分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:query')")
    public CommonResult<PageResult<InventoryCheckRespVO>> getInventoryCheckPage(@Valid InventoryCheckPageReqVO pageReqVO) {
        PageResult<InventoryCheckDO> pageResult = inventoryCheckService.getInventoryCheckPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, InventoryCheckRespVO.class));
    }

    @PutMapping("/submit")
    @Operation(summary = "提交盘点（录入实盘数量）")
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:submit')")
    public CommonResult<Boolean> submitInventoryCheck(@RequestBody InventoryCheckSaveReqVO reqVO) {
        inventoryCheckService.submitInventoryCheck(reqVO.getId(), reqVO.getItems());
        return success(true);
    }

    @PutMapping("/audit")
    @Operation(summary = "审核盘点单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:audit')")
    public CommonResult<Boolean> auditInventoryCheck(@RequestParam("id") Long id) {
        inventoryCheckService.auditInventoryCheck(id);
        return success(true);
    }

    @PutMapping("/cancel")
    @Operation(summary = "作废盘点单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:update')")
    public CommonResult<Boolean> cancelInventoryCheck(@RequestParam("id") Long id) {
        inventoryCheckService.cancelInventoryCheck(id);
        return success(true);
    }

    @GetMapping("/item-list")
    @Operation(summary = "获得盘点单明细列表")
    @Parameter(name = "checkId", description = "盘点单ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:query')")
    public CommonResult<List<InventoryCheckItemVO>> getCheckItemList(@RequestParam("checkId") Long checkId) {
        List<InventoryCheckItemDO> list = inventoryCheckService.getCheckItemList(checkId);
        return success(BeanUtils.toBean(list, InventoryCheckItemVO.class));
    }

    @GetMapping("/materials-by-warehouse")
    @Operation(summary = "按库房获取物资列表（全盘拉取库存快照）")
    @Parameter(name = "warehouseName", description = "库房名称", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:create')")
    public CommonResult<List<InventoryCheckItemVO>> getMaterialsByWarehouse(@RequestParam("warehouseName") String warehouseName) {
        List<InventoryCheckItemVO> list = inventoryCheckService.getMaterialsByWarehouse(warehouseName);
        return success(list);
    }

    @GetMapping("/export-detail")
    @Operation(summary = "导出盘点明细")
    @Parameter(name = "id", description = "盘点单ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:export')")
    public void exportCheckDetail(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        List<InventoryCheckItemDO> items = inventoryCheckService.getCheckItemList(id);
        InventoryCheckDO checkDO = inventoryCheckService.getInventoryCheck(id);
        String filename = (checkDO != null ? checkDO.getCheckNo() : "盘点") + "_明细.xls";
        ExcelUtils.write(response, filename, "盘点明细", InventoryCheckItemVO.class,
                BeanUtils.toBean(items, InventoryCheckItemVO.class));
    }

    @GetMapping("/export-diff")
    @Operation(summary = "导出差异清单")
    @Parameter(name = "id", description = "盘点单ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:inventory-check:export')")
    public void exportCheckDiff(@RequestParam("id") Long id, HttpServletResponse response) throws IOException {
        List<InventoryCheckItemDO> items = inventoryCheckService.getCheckItemList(id);
        // 只导出有差异的项
        List<InventoryCheckItemDO> diffItems = items.stream()
                .filter(item -> item.getDiffQty() != null && item.getDiffQty() != 0)
                .collect(Collectors.toList());
        InventoryCheckDO checkDO = inventoryCheckService.getInventoryCheck(id);
        String filename = (checkDO != null ? checkDO.getCheckNo() : "盘点") + "_差异清单.xls";
        ExcelUtils.write(response, filename, "差异清单", InventoryCheckItemVO.class,
                BeanUtils.toBean(diffItems, InventoryCheckItemVO.class));
    }

}
