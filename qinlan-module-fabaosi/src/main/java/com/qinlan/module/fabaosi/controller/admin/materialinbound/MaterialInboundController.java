package com.qinlan.module.fabaosi.controller.admin.materialinbound;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundRespVO;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundDO;
import com.qinlan.module.fabaosi.service.materialinbound.MaterialInboundService;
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

@Tag(name = "管理后台 - 物资入库")
@RestController
@RequestMapping("/fabaosi/material-inbound")
@Validated
public class MaterialInboundController {

    @Resource
    private MaterialInboundService materialInboundService;

    @PostMapping("/create")
    @Operation(summary = "创建物资入库")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:create')")
    public CommonResult<Long> createMaterialInbound(@Valid @RequestBody MaterialInboundSaveReqVO createReqVO) {
        return success(materialInboundService.createMaterialInbound(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新物资入库")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:update')")
    public CommonResult<Boolean> updateMaterialInbound(@Valid @RequestBody MaterialInboundSaveReqVO updateReqVO) {
        materialInboundService.updateMaterialInbound(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除物资入库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:delete')")
    public CommonResult<Boolean> deleteMaterialInbound(@RequestParam("id") Long id) {
        materialInboundService.deleteMaterialInbound(id);
        return success(true);
    }

    @PutMapping("/reverse")
    @Operation(summary = "红冲物资入库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:update')")
    public CommonResult<Boolean> reverseMaterialInbound(@RequestParam("id") Long id) {
        materialInboundService.reverseMaterialInbound(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得物资入库")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:query')")
    public CommonResult<MaterialInboundRespVO> getMaterialInbound(@RequestParam("id") Long id) {
        MaterialInboundDO materialInbound = materialInboundService.getMaterialInbound(id);
        return success(toBean(materialInbound, MaterialInboundRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得物资入库分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:query')")
    public CommonResult<PageResult<MaterialInboundRespVO>> getMaterialInboundPage(@Valid MaterialInboundPageReqVO pageReqVO) {
        PageResult<MaterialInboundDO> pageResult = materialInboundService.getMaterialInboundPage(pageReqVO);
        return success(toBean(pageResult, MaterialInboundRespVO.class));
    }

    @GetMapping("/stock-list")
    @Operation(summary = "按物资名称查询有库存的库房列表")
    @Parameter(name = "materialName", description = "物资名称", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:query')")
    public CommonResult<List<MaterialInboundRespVO>> getStockListByMaterialName(@RequestParam("materialName") String materialName) {
        List<MaterialInboundDO> list = materialInboundService.getStockListByMaterialName(materialName);
        return success(toBean(list, MaterialInboundRespVO.class));
    }

    @PutMapping("/change")
    @Operation(summary = "变更物资库存")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:update')")
    public CommonResult<Boolean> changeMaterialInbound(@Valid @RequestBody MaterialInboundChangeReqVO changeReqVO) {
        materialInboundService.changeMaterialInbound(changeReqVO);
        return success(true);
    }

    @GetMapping("/change-history")
    @Operation(summary = "查询物资变更记录")
    @Parameter(name = "id", description = "入库编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:query')")
    public CommonResult<List<MaterialInboundChangeDO>> getChangeHistory(@RequestParam("id") Long id) {
        List<MaterialInboundChangeDO> list = materialInboundService.getChangeHistory(id);
        return success(list);
    }

    @GetMapping("/warehouse-list")
    @Operation(summary = "按库房名称查询物资清单")
    @Parameter(name = "warehouseName", description = "库房名称", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-inbound:query')")
    public CommonResult<List<MaterialInboundRespVO>> getMaterialListByWarehouse(@RequestParam("warehouseName") String warehouseName) {
        List<MaterialInboundDO> list = materialInboundService.getMaterialListByWarehouse(warehouseName);
        return success(toBean(list, MaterialInboundRespVO.class));
    }

}
