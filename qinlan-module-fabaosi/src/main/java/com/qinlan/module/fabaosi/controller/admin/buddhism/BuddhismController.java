package com.qinlan.module.fabaosi.controller.admin.buddhism;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.buddhism.vo.BuddhismPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.buddhism.vo.BuddhismRespVO;
import com.qinlan.module.fabaosi.controller.admin.buddhism.vo.BuddhismSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhism.BuddhismDO;
import com.qinlan.module.fabaosi.service.buddhism.BuddhismService;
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

@Tag(name = "管理后台 - 佛事")
@RestController
@RequestMapping("/fabaosi/buddhism")
@Validated
public class BuddhismController {

    @Resource
    private BuddhismService buddhismService;

    @PostMapping("/create")
    @Operation(summary = "创建佛事")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism:create')")
    public CommonResult<Long> createBuddhism(@Valid @RequestBody BuddhismSaveReqVO reqVO) {
        return success(buddhismService.createBuddhism(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新佛事")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism:update')")
    public CommonResult<Boolean> updateBuddhism(@Valid @RequestBody BuddhismSaveReqVO reqVO) {
        buddhismService.updateBuddhism(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除佛事")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism:delete')")
    public CommonResult<Boolean> deleteBuddhism(@RequestParam("id") Long id) {
        buddhismService.deleteBuddhism(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除佛事")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism:delete')")
    public CommonResult<Boolean> deleteBuddhismList(@RequestParam("ids") List<Long> ids) {
        buddhismService.deleteBuddhismList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得佛事")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism:query')")
    public CommonResult<BuddhismRespVO> getBuddhism(@RequestParam("id") Long id) {
        BuddhismDO buddhism = buddhismService.getBuddhism(id);
        return success(BeanUtils.toBean(buddhism, BuddhismRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得佛事分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism:query')")
    public CommonResult<PageResult<BuddhismRespVO>> getBuddhismPage(@Valid BuddhismPageReqVO reqVO) {
        PageResult<BuddhismDO> pageResult = buddhismService.getBuddhismPage(reqVO);
        return success(BeanUtils.toBean(pageResult, BuddhismRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出佛事 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportBuddhismExcel(@Valid BuddhismPageReqVO reqVO,
                                    HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<BuddhismDO> list = buddhismService.getBuddhismPage(reqVO).getList();
        ExcelUtils.write(response, "佛事.xls", "数据", BuddhismRespVO.class,
                BeanUtils.toBean(list, BuddhismRespVO.class));
    }

}
