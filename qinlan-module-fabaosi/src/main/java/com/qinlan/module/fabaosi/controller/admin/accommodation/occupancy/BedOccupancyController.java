package com.qinlan.module.fabaosi.controller.admin.accommodation.occupancy;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import com.qinlan.module.fabaosi.service.accommodation.occupancy.BedOccupancyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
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

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 床位占用记录
 */
@Tag(name = "管理后台 - 床位占用记录")
@RestController
@RequestMapping("/fabaosi/accommodation/occupancy")
@Validated
public class BedOccupancyController {

    @Resource
    private BedOccupancyService bedOccupancyService;

    @PostMapping("/create")
    @Operation(summary = "创建占用记录")
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:create')")
    public CommonResult<Long> createBedOccupancy(@Valid @RequestBody BedOccupancySaveReqVO reqVO) {
        return success(bedOccupancyService.createBedOccupancy(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新占用记录")
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:update')")
    public CommonResult<Boolean> updateBedOccupancy(@Valid @RequestBody BedOccupancySaveReqVO reqVO) {
        bedOccupancyService.updateBedOccupancy(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除占用记录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:delete')")
    public CommonResult<Boolean> deleteBedOccupancy(@RequestParam("id") Long id) {
        bedOccupancyService.deleteBedOccupancy(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除占用记录")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:delete')")
    public CommonResult<Boolean> deleteBedOccupancyList(@RequestParam("ids") List<Long> ids) {
        bedOccupancyService.deleteBedOccupancyList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得占用记录")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:query')")
    public CommonResult<BedOccupancyRespVO> getBedOccupancy(@RequestParam("id") Long id) {
        BedOccupancyDO occupancy = bedOccupancyService.getBedOccupancy(id);
        return success(BeanUtils.toBean(occupancy, BedOccupancyRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得占用记录分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:query')")
    public CommonResult<PageResult<BedOccupancyRespVO>> getBedOccupancyPage(@Valid BedOccupancyPageReqVO reqVO) {
        PageResult<BedOccupancyDO> pageResult = bedOccupancyService.getBedOccupancyPage(reqVO);
        return success(BeanUtils.toBean(pageResult, BedOccupancyRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出占用记录 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid BedOccupancyPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<BedOccupancyDO> list = bedOccupancyService.getBedOccupancyPage(reqVO).getList();
        ExcelUtils.write(response, "床位占用记录.xls", "数据", BedOccupancyRespVO.class,
                BeanUtils.toBean(list, BedOccupancyRespVO.class));
    }

    @PutMapping("/temporary-leave")
    @Operation(summary = "标记为暂时离寺")
    @Parameter(name = "id", description = "占用记录编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:update')")
    public CommonResult<Boolean> temporaryLeave(@RequestParam("id") Long id) {
        bedOccupancyService.temporaryLeave(id);
        return success(true);
    }

    @GetMapping("/swap-available-beds")
    @Operation(summary = "查询可调换的床位列表")
    @Parameter(name = "occupancyId", description = "当前占用记录编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:update')")
    public CommonResult<List<Map<String, Object>>> getSwapAvailableBeds(@RequestParam("occupancyId") Long occupancyId) {
        return success(bedOccupancyService.getSwapAvailableBeds(occupancyId));
    }

    @PutMapping("/swap-bed")
    @Operation(summary = "调换床位")
    @Parameters({
            @Parameter(name = "occupancyId", description = "当前占用记录编号", required = true),
            @Parameter(name = "targetBedId", description = "目标床位ID", required = true)
    })
    @PreAuthorize("@ss.hasPermission('fabaosi:occupancy:update')")
    public CommonResult<Boolean> swapBed(@RequestParam("occupancyId") Long occupancyId,
                                          @RequestParam("targetBedId") Long targetBedId) {
        bedOccupancyService.swapBed(occupancyId, targetBedId);
        return success(true);
    }

}
