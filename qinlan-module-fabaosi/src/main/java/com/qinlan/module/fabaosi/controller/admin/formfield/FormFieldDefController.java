package com.qinlan.module.fabaosi.controller.admin.formfield;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.formfield.vo.FormFieldDefPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.formfield.vo.FormFieldDefRespVO;
import com.qinlan.module.fabaosi.controller.admin.formfield.vo.FormFieldDefSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.formfield.FormFieldDefDO;
import com.qinlan.module.fabaosi.service.formfield.FormFieldDefService;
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

@Tag(name = "管理后台 - 法报寺基础字段定义")
@RestController
@RequestMapping("/fabaosi/form-field")
@Validated
public class FormFieldDefController {

    @Resource
    private FormFieldDefService fieldDefService;

    @PostMapping("/create")
    @Operation(summary = "新增基础字段")
    @PreAuthorize("@ss.hasPermission('fabaosi:form-field:create')")
    public CommonResult<Long> create(@Valid @RequestBody FormFieldDefSaveReqVO reqVO) {
        return success(fieldDefService.createFormFieldDef(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "修改基础字段")
    @PreAuthorize("@ss.hasPermission('fabaosi:form-field:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody FormFieldDefSaveReqVO reqVO) {
        fieldDefService.updateFormFieldDef(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除基础字段")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:form-field:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        fieldDefService.deleteFormFieldDef(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除基础字段")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:form-field:delete')")
    public CommonResult<Boolean> deleteList(@RequestParam("ids") List<Long> ids) {
        fieldDefService.deleteFormFieldDefList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取基础字段")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:form-field:query')")
    public CommonResult<FormFieldDefRespVO> get(@RequestParam("id") Long id) {
        FormFieldDefDO entity = fieldDefService.getFormFieldDef(id);
        return success(BeanUtils.toBean(entity, FormFieldDefRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获取基础字段分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:form-field:query')")
    public CommonResult<PageResult<FormFieldDefRespVO>> page(@Valid FormFieldDefPageReqVO reqVO) {
        PageResult<FormFieldDefDO> page = fieldDefService.getFormFieldDefPage(reqVO);
        return success(BeanUtils.toBean(page, FormFieldDefRespVO.class));
    }

    @GetMapping("/list-enabled")
    @Operation(summary = "获取启用中的字段定义列表（设计器字段池用）")
    @PreAuthorize("@ss.hasPermission('fabaosi:form-field:query')")
    public CommonResult<List<FormFieldDefRespVO>> listEnabled() {
        List<FormFieldDefDO> list = fieldDefService.getEnabledList();
        return success(BeanUtils.toBean(list, FormFieldDefRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出基础字段 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:form-field:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid FormFieldDefPageReqVO reqVO,
                            HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<FormFieldDefDO> list = fieldDefService.getFormFieldDefPage(reqVO).getList();
        ExcelUtils.write(response, "基础字段.xls", "数据", FormFieldDefRespVO.class,
                BeanUtils.toBean(list, FormFieldDefRespVO.class));
    }

}
