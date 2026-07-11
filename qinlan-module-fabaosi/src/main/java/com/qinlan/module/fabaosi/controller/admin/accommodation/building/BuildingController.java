package com.qinlan.module.fabaosi.controller.admin.accommodation.building;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building.BuildingPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building.BuildingRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building.BuildingSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BuildingDO;
import com.qinlan.module.fabaosi.service.accommodation.building.BuildingService;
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
 * 管理后台 - 住宿楼栋
 */
@Tag(name = "管理后台 - 住宿楼栋")
@RestController
@RequestMapping("/fabaosi/accommodation/building")
@Validated
public class BuildingController {

    @Resource
    private BuildingService buildingService;

    @PostMapping("/create")
    @Operation(summary = "创建楼栋")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:building:manage')")
    public CommonResult<Long> createBuilding(@Valid @RequestBody BuildingSaveReqVO reqVO) {
        return success(buildingService.createBuilding(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新楼栋")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:building:manage')")
    public CommonResult<Boolean> updateBuilding(@Valid @RequestBody BuildingSaveReqVO reqVO) {
        buildingService.updateBuilding(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除楼栋")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:building:manage')")
    public CommonResult<Boolean> deleteBuilding(@RequestParam("id") Long id) {
        buildingService.deleteBuilding(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除楼栋")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:building:manage')")
    public CommonResult<Boolean> deleteBuildingList(@RequestParam("ids") List<Long> ids) {
        buildingService.deleteBuildingList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得楼栋")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:building:manage')")
    public CommonResult<BuildingRespVO> getBuilding(@RequestParam("id") Long id) {
        BuildingDO building = buildingService.getBuilding(id);
        return success(BeanUtils.toBean(building, BuildingRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得楼栋分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:building:manage')")
    public CommonResult<PageResult<BuildingRespVO>> getBuildingPage(@Valid BuildingPageReqVO reqVO) {
        PageResult<BuildingDO> pageResult = buildingService.getBuildingPage(reqVO);
        return success(BeanUtils.toBean(pageResult, BuildingRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出楼栋 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:building:manage')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid BuildingPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<BuildingDO> list = buildingService.getBuildingPage(reqVO).getList();
        ExcelUtils.write(response, "楼栋.xls", "数据", BuildingRespVO.class,
                BeanUtils.toBean(list, BuildingRespVO.class));
    }

}
