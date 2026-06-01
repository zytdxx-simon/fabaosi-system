package com.qinlan.module.fabaosi.controller.admin.accommodation.resident;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentRespVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.resident.ResidentSaveReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.audit.AccommodationAuditRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.ResidentDO;
import com.qinlan.module.fabaosi.service.accommodation.resident.ResidentService;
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

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 管理后台 - 住宿人员档案
 */
@Tag(name = "管理后台 - 住宿人员档案")
@RestController
@RequestMapping("/fabaosi/accommodation/resident")
@Validated
public class ResidentController {

    @Resource
    private ResidentService residentService;

    @Resource
    private AccommodationAuditService accommodationAuditService;

    @PostMapping("/create")
    @Operation(summary = "创建住宿人员")
    @PreAuthorize("@ss.hasPermission('fabaosi:resident:create')")
    public CommonResult<Long> createResident(@Valid @RequestBody ResidentSaveReqVO reqVO) {
        return success(residentService.createResident(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新住宿人员")
    @PreAuthorize("@ss.hasPermission('fabaosi:resident:update')")
    public CommonResult<Boolean> updateResident(@Valid @RequestBody ResidentSaveReqVO reqVO) {
        residentService.updateResident(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除住宿人员")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:resident:delete')")
    public CommonResult<Boolean> deleteResident(@RequestParam("id") Long id) {
        residentService.deleteResident(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除住宿人员")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:resident:delete')")
    public CommonResult<Boolean> deleteResidentList(@RequestParam("ids") List<Long> ids) {
        residentService.deleteResidentList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得住宿人员")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:resident:query')")
    public CommonResult<ResidentRespVO> getResident(@RequestParam("id") Long id) {
        ResidentDO resident = residentService.getResident(id);
        return success(BeanUtils.toBean(resident, ResidentRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得住宿人员分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:resident:query')")
    public CommonResult<PageResult<ResidentRespVO>> getResidentPage(@Valid ResidentPageReqVO reqVO) {
        PageResult<ResidentDO> pageResult = residentService.getResidentPage(reqVO);
        return success(BeanUtils.toBean(pageResult, ResidentRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出住宿人员 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:resident:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid ResidentPageReqVO reqVO, HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<ResidentDO> list = residentService.getResidentPage(reqVO).getList();
        ExcelUtils.write(response, "住宿人员.xls", "数据", ResidentRespVO.class,
                BeanUtils.toBean(list, ResidentRespVO.class));
    }

    @GetMapping("/pending-audit-list")
    @Operation(summary = "获取待审核的住宿申请列表（用于床位管理入住）")
    @Parameter(name = "gender", description = "性别过滤：MAN-男 WOMAN-女", required = false)
    @PreAuthorize("@ss.hasPermission('fabaosi:accommodation:bed:check-in')")
    public CommonResult<List<AccommodationAuditRespVO>> getPendingAuditList(@RequestParam(value = "gender", required = false) String gender) {
        List<AccommodationAuditRespVO> list = accommodationAuditService.getPendingAuditListForCheckIn(gender);
        return success(list);
    }

}
