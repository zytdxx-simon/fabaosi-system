package com.qinlan.module.fabaosi.controller.admin.form;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormRespVO;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.service.form.FormService;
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

@Tag(name = "管理后台 - 法报寺表单")
@RestController
@RequestMapping("/fabaosi/form")
@Validated
public class FormController {

    @Resource
    private FormService formService;

    @PostMapping("/create")
    @Operation(summary = "新增表单")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:create')")
    public CommonResult<Long> create(@Valid @RequestBody FormSaveReqVO reqVO) {
        return success(formService.createForm(reqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "修改表单")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:update')")
    public CommonResult<Boolean> update(@Valid @RequestBody FormSaveReqVO reqVO) {
        formService.updateForm(reqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除表单")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:form:delete')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        formService.deleteForm(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除表单")
    @Parameter(name = "ids", description = "编号��表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:form:delete')")
    public CommonResult<Boolean> deleteList(@RequestParam("ids") List<Long> ids) {
        formService.deleteFormList(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获取表单（不含字段，列表场景使用）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:query')")
    public CommonResult<FormRespVO> get(@RequestParam("id") Long id) {
        FormDO entity = formService.getForm(id);
        return success(BeanUtils.toBean(entity, FormRespVO.class));
    }

    @GetMapping("/detail")
    @Operation(summary = "获取表单详情（含字段定义合并，设计器/填写页用）")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:query')")
    public CommonResult<FormDetailRespVO> detail(@RequestParam("id") Long id) {
        return success(formService.getFormDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获取表单分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:query')")
    public CommonResult<PageResult<FormRespVO>> page(@Valid FormPageReqVO reqVO) {
        PageResult<FormDO> page = formService.getFormPage(reqVO);
        return success(BeanUtils.toBean(page, FormRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出表单 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid FormPageReqVO reqVO,
                            HttpServletResponse response) throws IOException {
        reqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<FormDO> list = formService.getFormPage(reqVO).getList();
        ExcelUtils.write(response, "表单.xls", "数据", FormRespVO.class,
                BeanUtils.toBean(list, FormRespVO.class));
    }

}
