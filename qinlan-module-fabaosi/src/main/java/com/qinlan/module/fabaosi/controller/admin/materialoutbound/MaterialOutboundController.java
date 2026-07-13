package com.qinlan.module.fabaosi.controller.admin.materialoutbound;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo.MaterialOutboundPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo.MaterialOutboundRespVO;
import com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo.MaterialOutboundSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialoutbound.MaterialOutboundDO;
import com.qinlan.module.fabaosi.service.materialoutbound.MaterialOutboundService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.common.util.object.BeanUtils.toBean;

@Tag(name = "管理后台 - 物资出库")
@RestController
@RequestMapping("/fabaosi/material-outbound")
@Validated
public class MaterialOutboundController {

    @Resource
    private MaterialOutboundService materialOutboundService;

    @PostMapping("/create")
    @Operation(summary = "创建物资出库")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-outbound:create')")
    public CommonResult<Long> createMaterialOutbound(@Valid @RequestBody MaterialOutboundSaveReqVO createReqVO) {
        return success(materialOutboundService.createMaterialOutbound(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新物资出库")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-outbound:update')")
    public CommonResult<Boolean> updateMaterialOutbound(@Valid @RequestBody MaterialOutboundSaveReqVO updateReqVO) {
        materialOutboundService.updateMaterialOutbound(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除物资出库")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:material-outbound:delete')")
    public CommonResult<Boolean> deleteMaterialOutbound(@RequestParam("id") Long id) {
        materialOutboundService.deleteMaterialOutbound(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得物资出库")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-outbound:query')")
    public CommonResult<MaterialOutboundRespVO> getMaterialOutbound(@RequestParam("id") Long id) {
        MaterialOutboundDO materialOutbound = materialOutboundService.getMaterialOutbound(id);
        return success(toBean(materialOutbound, MaterialOutboundRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得物资出库分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:material-outbound:query')")
    public CommonResult<PageResult<MaterialOutboundRespVO>> getMaterialOutboundPage(@Valid MaterialOutboundPageReqVO pageReqVO) {
        PageResult<MaterialOutboundDO> pageResult = materialOutboundService.getMaterialOutboundPage(pageReqVO);
        return success(toBean(pageResult, MaterialOutboundRespVO.class));
    }

}
