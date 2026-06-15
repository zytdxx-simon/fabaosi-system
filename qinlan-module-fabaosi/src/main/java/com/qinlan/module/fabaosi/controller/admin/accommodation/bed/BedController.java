package com.qinlan.module.fabaosi.controller.admin.accommodation.bed;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;
import com.qinlan.module.fabaosi.service.accommodation.bed.BedService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 住宿床位
 */
@Tag(name = "管理后台 - 住宿床位")
@RestController
@RequestMapping("/fabaosi/accommodation/bed")
@Validated
public class BedController {

    @Resource
    private BedService bedService;

    @PostMapping("/create")
    @Operation(summary = "创建床位")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:create')")
    public CommonResult<Long> createBed(@Valid @RequestBody BedSaveReqVO reqVO) {
        return success(bedService.createBed(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新床位")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:update')")
    public CommonResult<Boolean> updateBed(@Valid @RequestBody BedSaveReqVO reqVO) {
        bedService.updateBed(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除床位")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:delete')")
    public CommonResult<Boolean> deleteBed(@RequestParam("id") Long id) {
        bedService.deleteBed(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除床位")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:delete')")
    public CommonResult<Boolean> deleteBedList(@RequestParam("ids") List<Long> ids) {
        bedService.deleteBedList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得床位")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:query')")
    public CommonResult<BedRespVO> getBed(@RequestParam("id") Long id) {
        BedDO bed = bedService.getBed(id);
        return success(BeanUtils.toBean(bed, BedRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得床位分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:query')")
    public CommonResult<PageResult<BedRespVO>> getBedPage(@Valid BedPageReqVO reqVO) {
        PageResult<BedDO> pageResult = bedService.getBedPage(reqVO);
        return success(BeanUtils.toBean(pageResult, BedRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出床位 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid BedPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<BedDO> list = bedService.getBedPage(reqVO).getList();
        ExcelUtils.write(response, "床位.xls", "数据", BedRespVO.class,
                BeanUtils.toBean(list, BedRespVO.class));
    }

    @PostMapping("/check-in")
    @Operation(summary = "入住")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:check-in')")
    public CommonResult<Boolean> checkIn(
            @RequestParam("bedId") Long bedId,
            @RequestParam("residentId") Long residentId,
            @RequestParam(value = "checkInTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime checkInTime,
            @RequestParam(value = "expectedCheckOutTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime expectedCheckOutTime,
            @RequestParam(value = "remark", required = false) String remark) {
        if (checkInTime == null) {
            checkInTime = LocalDateTime.now();
        }
        bedService.checkIn(bedId, residentId, checkInTime, expectedCheckOutTime, remark);
        return success(true);
    }

    @PostMapping("/check-out")
    @Operation(summary = "退房")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:check-out')")
    public CommonResult<Boolean> checkOut(
            @RequestParam("bedId") Long bedId,
            @RequestParam(value = "checkOutTime", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime checkOutTime,
            @RequestParam(value = "remark", required = false) String remark) {
        if (checkOutTime == null) {
            checkOutTime = LocalDateTime.now();
        }
        bedService.checkOut(bedId, checkOutTime, remark);
        return success(true);
    }

    @PutMapping("/mark-cleaned")
    @Operation(summary = "标记打扫完成")
    @Parameter(name = "bedId", description = "床位ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:update')")
    public CommonResult<Boolean> markCleaned(@RequestParam("bedId") Long bedId) {
        bedService.markCleaned(bedId);
        return success(true);
    }

}
