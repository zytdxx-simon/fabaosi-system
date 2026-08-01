package com.qinlan.module.fabaosi.controller.admin.accommodation.unit;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit.UnitPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit.UnitRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit.UnitSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.UnitDO;
import com.qinlan.module.fabaosi.service.accommodation.unit.UnitService;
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

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 住宿单元
 */
@Tag(name = "管理后台 - 住宿单元")
@RestController
@RequestMapping("/fabaosi/accommodation/unit")
@Validated
public class UnitController {

    @Resource
    private UnitService unitService;

    @PostMapping("/create")
    @Operation(summary = "创建单元")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:unit:manage')")
    public CommonResult<Long> createUnit(@Valid @RequestBody UnitSaveReqVO reqVO) {
        return success(unitService.createUnit(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新单元")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:unit:manage')")
    public CommonResult<Boolean> updateUnit(@Valid @RequestBody UnitSaveReqVO reqVO) {
        unitService.updateUnit(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除单元")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:unit:manage')")
    public CommonResult<Boolean> deleteUnit(@RequestParam("id") Long id) {
        unitService.deleteUnit(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除单元")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:unit:manage')")
    public CommonResult<Boolean> deleteUnitList(@RequestParam("ids") List<Long> ids) {
        unitService.deleteUnitList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得单元")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:unit:manage')")
    public CommonResult<UnitRespVO> getUnit(@RequestParam("id") Long id) {
        UnitDO unit = unitService.getUnit(id);
        return success(BeanUtils.toBean(unit, UnitRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得单元分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:unit:manage')")
    public CommonResult<PageResult<UnitRespVO>> getUnitPage(@Valid UnitPageReqVO reqVO) {
        PageResult<UnitDO> pageResult = unitService.getUnitPage(reqVO);
        return success(BeanUtils.toBean(pageResult, UnitRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出单元 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:unit:manage')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid UnitPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<UnitDO> list = unitService.getUnitPage(reqVO).getList();
        ExcelUtils.write(response, "单元.xls", "数据", UnitRespVO.class,
                BeanUtils.toBean(list, UnitRespVO.class));
    }

}
