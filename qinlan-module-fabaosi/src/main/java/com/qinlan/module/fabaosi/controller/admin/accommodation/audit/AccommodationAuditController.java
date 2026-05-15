package com.qinlan.module.fabaosi.controller.admin.accommodation.audit;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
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
                reqVO.getAddToBlacklist()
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

}
