package com.qinlan.module.fabaosi.controller.admin.accommodation.audit;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditBatchReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditRespVO;
import com.qinlan.module.fabaosi.service.accommodation.audit.AccommodationAuditService;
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

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 住宿审核")
@RestController
@RequestMapping("/fabaosi/accommodation/audit")
@Validated
public class AccommodationAuditController {

    @Resource
    private AccommodationAuditService accommodationAuditService;

    @GetMapping("/page")
    @Operation(summary = "获得住宿审核分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:audit:query')")
    public CommonResult<PageResult<AccommodationAuditRespVO>> getAccommodationAuditPage(@Valid AccommodationAuditPageReqVO reqVO) {
        return success(accommodationAuditService.getAccommodationAuditPage(reqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得住宿审核详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:audit:query')")
    public CommonResult<AccommodationAuditRespVO> getAccommodationAudit(@RequestParam("id") Long id) {
        return success(accommodationAuditService.getAccommodationAuditDetail(id));
    }

    @PutMapping("/audit")
    @Operation(summary = "审核住宿申请")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:audit:audit')")
    public CommonResult<Boolean> auditAccommodation(@Valid @RequestBody AccommodationAuditReqVO reqVO) {
        accommodationAuditService.auditAccommodation(
                reqVO.getId(),
                reqVO.getStatus(),
                reqVO.getReason(),
                reqVO.getAddToBlacklist(),
                reqVO.getRoomId(),
                reqVO.getLiveBeginDate(),
                reqVO.getLiveEndDate()
        );
        return success(true);
    }

    @PutMapping("/batch-audit")
    @Operation(summary = "批量审核住宿申请")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:audit:audit')")
    public CommonResult<Boolean> batchAuditAccommodation(@Valid @RequestBody AccommodationAuditBatchReqVO reqVO) {
        accommodationAuditService.batchAuditAccommodation(
                reqVO.getIds(),
                reqVO.getStatus(),
                reqVO.getReason(),
                reqVO.getAddToBlacklist()
        );
        return success(true);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导岀住宿审核Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:audit:export')")
    @ApiAccessLog(operateType = cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT)
    public void exportAccommodationAuditExcel(@Valid AccommodationAuditPageReqVO reqVO,
                                               HttpServletResponse response) throws IOException {
        reqVO.setPageSize(200); // 最多导岀200条
        List<AccommodationAuditRespVO> list = accommodationAuditService.getAccommodationAuditList(reqVO);
        ExcelUtils.write(response, "住宿审核列表.xls", "住宿审核列表", AccommodationAuditRespVO.class, list);
    }

    @GetMapping("/available-rooms")
    @Operation(summary = "获取空闲房间列表")
    @Parameter(name = "gender", description = "性别：MAN-男 WOMAN-女", required = true)
    @Parameter(name = "startDate", description = "入住开始日期 YYYY-MM-DD")
    @Parameter(name = "endDate", description = "预计离开日期 YYYY-MM-DD")
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:audit:query')")
    public CommonResult<List<AccommodationAuditRespVO.RoomInfoVO>> getAvailableRooms(
            @RequestParam("gender") String gender,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate) {
        return success(accommodationAuditService.getAvailableRooms(gender, startDate, endDate));
    }

}
