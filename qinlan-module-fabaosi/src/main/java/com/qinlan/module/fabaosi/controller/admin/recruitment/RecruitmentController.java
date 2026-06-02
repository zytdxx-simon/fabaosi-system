package com.qinlan.module.fabaosi.controller.admin.recruitment;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.recruitment.vo.RecruitmentPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.recruitment.vo.RecruitmentRespVO;
import com.qinlan.module.fabaosi.controller.admin.recruitment.vo.RecruitmentSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.dal.dataobject.recruitment.RecruitmentDO;
import com.qinlan.module.fabaosi.dal.mysql.form.FormMapper;
import com.qinlan.module.fabaosi.service.recruitment.RecruitmentService;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 寺院招聘")
@RestController
@RequestMapping("/fabaosi/recruitment")
@Validated
public class RecruitmentController {

    @Resource
    private RecruitmentService recruitmentService;

    @Resource
    private FormMapper formMapper;

    @PostMapping("/create")
    @Operation(summary = "创建寺院招聘")
    @PreAuthorize("@ss.hasPermission('fabaosi:recruitment:create')")
    public CommonResult<Long> createRecruitment(@Valid @RequestBody RecruitmentSaveReqVO createReqVO) {
        return success(recruitmentService.createRecruitment(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新寺院招聘")
    @PreAuthorize("@ss.hasPermission('fabaosi:recruitment:update')")
    public CommonResult<Boolean> updateRecruitment(@Valid @RequestBody RecruitmentSaveReqVO updateReqVO) {
        recruitmentService.updateRecruitment(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除寺院招聘")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:recruitment:delete')")
    public CommonResult<Boolean> deleteRecruitment(@RequestParam("id") Long id) {
        recruitmentService.deleteRecruitment(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除寺院招聘")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:recruitment:delete')")
    public CommonResult<Boolean> deleteRecruitmentList(@RequestParam("ids") List<Long> ids) {
        recruitmentService.deleteRecruitmentListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得寺院招聘")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('fabaosi:recruitment:query')")
    public CommonResult<RecruitmentRespVO> getRecruitment(@RequestParam("id") Long id) {
        RecruitmentDO recruitment = recruitmentService.getRecruitment(id);
        RecruitmentRespVO respVO = convertToRespVO(recruitment);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得寺院招聘分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:recruitment:query')")
    public CommonResult<PageResult<RecruitmentRespVO>> getRecruitmentPage(@Valid RecruitmentPageReqVO pageReqVO) {
        PageResult<RecruitmentDO> pageResult = recruitmentService.getRecruitmentPage(pageReqVO);
        PageResult<RecruitmentRespVO> respPageResult = new PageResult<>();
        respPageResult.setTotal(pageResult.getTotal());
        respPageResult.setList(convertToRespVOList(pageResult.getList()));
        return success(respPageResult);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出寺院招聘 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:recruitment:export')")
    public void exportRecruitmentExcel(@Valid RecruitmentPageReqVO pageReqVO,
                                       HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(200);
        PageResult<RecruitmentDO> pageResult = recruitmentService.getRecruitmentPage(pageReqVO);
        // TODO: 实现Excel导出逻辑
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新寺院招聘状态（启用/停用）")
    @PreAuthorize("@ss.hasPermission('fabaosi:recruitment:update')")
    public CommonResult<Boolean> updateRecruitmentStatus(@RequestParam("id") Long id,
                                                          @RequestParam("status") String status) {
        recruitmentService.updateRecruitmentStatus(id, status);
        return success(true);
    }

    private RecruitmentRespVO convertToRespVO(RecruitmentDO recruitment) {
        if (recruitment == null) {
            return null;
        }
        RecruitmentRespVO respVO = new RecruitmentRespVO();
        respVO.setId(recruitment.getId());
        respVO.setTitle(recruitment.getTitle());
        respVO.setAuthor(recruitment.getAuthor());
        respVO.setPublishTime(recruitment.getPublishTime());
        respVO.setDepartment(recruitment.getDepartment());
        respVO.setRecruitType(recruitment.getRecruitType());
        respVO.setSalary(recruitment.getSalary());
        respVO.setContent(recruitment.getContent());
        respVO.setFormId(recruitment.getFormId());
        respVO.setStatus(recruitment.getStatus());
        respVO.setCreateTime(recruitment.getCreateTime());
        
        // 查询表单名称
        if (recruitment.getFormId() != null) {
            FormDO form = formMapper.selectById(recruitment.getFormId());
            if (form != null) {
                respVO.setFormName(form.getName());
            }
        }
        
        return respVO;
    }

    private List<RecruitmentRespVO> convertToRespVOList(List<RecruitmentDO> list) {
        if (list == null || list.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        // 批量查询表单信息
        List<Long> formIds = list.stream()
                .map(RecruitmentDO::getFormId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());
        
        Map<Long, String> formNameMap = new HashMap<>();
        if (!formIds.isEmpty()) {
            List<FormDO> forms = formMapper.selectBatchIds(formIds);
            formNameMap = forms.stream()
                    .collect(Collectors.toMap(FormDO::getId, FormDO::getName));
        }
        
        final Map<Long, String> finalFormNameMap = formNameMap;
        return list.stream()
                .map(recruitment -> {
                    RecruitmentRespVO respVO = convertToRespVO(recruitment);
                    if (recruitment.getFormId() != null && finalFormNameMap.containsKey(recruitment.getFormId())) {
                        respVO.setFormName(finalFormNameMap.get(recruitment.getFormId()));
                    }
                    return respVO;
                })
                .collect(Collectors.toList());
    }

}
