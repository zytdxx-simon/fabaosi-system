package com.qinlan.module.fabaosi.controller.admin.finance;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoRespVO;
import com.qinlan.module.fabaosi.controller.admin.finance.vo.FinanceInfoSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.finance.FinanceInfoDO;
import com.qinlan.module.fabaosi.service.finance.FinanceInfoService;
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

@Tag(name = "管理后台 - 财务信息")
@RestController
@RequestMapping("/fabaosi/finance-info")
@Validated
public class FinanceInfoController {

    @Resource
    private FinanceInfoService financeInfoService;

    @PostMapping("/create")
    @Operation(summary = "创建财务信息")
    @PreAuthorize("@ss.hasPermission('fabaosi:finance-info:create')")
    public CommonResult<Long> createFinanceInfo(@Valid @RequestBody FinanceInfoSaveReqVO reqVO) {
        return success(financeInfoService.createFinanceInfo(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新财务信息")
    @PreAuthorize("@ss.hasPermission('fabaosi:finance-info:update')")
    public CommonResult<Boolean> updateFinanceInfo(@Valid @RequestBody FinanceInfoSaveReqVO reqVO) {
        financeInfoService.updateFinanceInfo(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除财务信息")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:finance-info:delete')")
    public CommonResult<Boolean> deleteFinanceInfo(@RequestParam("id") Long id) {
        financeInfoService.deleteFinanceInfo(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除财务信息")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:finance-info:delete')")
    public CommonResult<Boolean> deleteFinanceInfoList(@RequestParam("ids") List<Long> ids) {
        financeInfoService.deleteFinanceInfoList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得财务信息")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:finance-info:query')")
    public CommonResult<FinanceInfoRespVO> getFinanceInfo(@RequestParam("id") Long id) {
        FinanceInfoDO financeInfo = financeInfoService.getFinanceInfo(id);
        return success(BeanUtils.toBean(financeInfo, FinanceInfoRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得财务信息分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:finance-info:query')")
    public CommonResult<PageResult<FinanceInfoRespVO>> getFinanceInfoPage(@Valid FinanceInfoPageReqVO reqVO) {
        PageResult<FinanceInfoDO> pageResult = financeInfoService.getFinanceInfoPage(reqVO);
        return success(BeanUtils.toBean(pageResult, FinanceInfoRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出财务信息 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:finance-info:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportFinanceInfoExcel(@Valid FinanceInfoPageReqVO reqVO,
                                       HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<FinanceInfoDO> list = financeInfoService.getFinanceInfoPage(reqVO).getList();
        ExcelUtils.write(response, "财务信息.xls", "数据", FinanceInfoRespVO.class,
                BeanUtils.toBean(list, FinanceInfoRespVO.class));
    }

}
