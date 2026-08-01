package com.qinlan.module.fabaosi.controller.admin.volunteer;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.volunteer.vo.VolunteerRecruitPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.volunteer.vo.VolunteerRecruitRespVO;
import com.qinlan.module.fabaosi.controller.admin.volunteer.vo.VolunteerRecruitSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.dal.dataobject.volunteer.VolunteerRecruitDO;
import com.qinlan.module.fabaosi.dal.mysql.form.FormMapper;
import com.qinlan.module.fabaosi.service.volunteer.VolunteerRecruitService;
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

@Tag(name = "管理后台 - 志工招募")
@RestController
@RequestMapping("/fabaosi/volunteer-recruit")
@Validated
public class VolunteerRecruitController {

    @Resource
    private VolunteerRecruitService volunteerRecruitService;

    @Resource
    private FormMapper formMapper;

    @PostMapping("/create")
    @Operation(summary = "创建志工招募")
    @PreAuthorize("@ss.hasPermission('fabaosi:volunteer-recruit:create')")
    public CommonResult<Long> createVolunteerRecruit(@Valid @RequestBody VolunteerRecruitSaveReqVO createReqVO) {
        return success(volunteerRecruitService.createVolunteerRecruit(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新志工招募")
    @PreAuthorize("@ss.hasPermission('fabaosi:volunteer-recruit:update')")
    public CommonResult<Boolean> updateVolunteerRecruit(@Valid @RequestBody VolunteerRecruitSaveReqVO updateReqVO) {
        volunteerRecruitService.updateVolunteerRecruit(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除志工招募")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:volunteer-recruit:delete')")
    public CommonResult<Boolean> deleteVolunteerRecruit(@RequestParam("id") Long id) {
        volunteerRecruitService.deleteVolunteerRecruit(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除志工招募")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:volunteer-recruit:delete')")
    public CommonResult<Boolean> deleteVolunteerRecruitList(@RequestParam("ids") List<Long> ids) {
        volunteerRecruitService.deleteVolunteerRecruitListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得志工招募")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('fabaosi:volunteer-recruit:query')")
    public CommonResult<VolunteerRecruitRespVO> getVolunteerRecruit(@RequestParam("id") Long id) {
        VolunteerRecruitDO recruit = volunteerRecruitService.getVolunteerRecruit(id);
        return success(convertToRespVO(recruit));
    }

    @GetMapping("/page")
    @Operation(summary = "获得志工招募分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:volunteer-recruit:query')")
    public CommonResult<PageResult<VolunteerRecruitRespVO>> getVolunteerRecruitPage(@Valid VolunteerRecruitPageReqVO pageReqVO) {
        PageResult<VolunteerRecruitDO> pageResult = volunteerRecruitService.getVolunteerRecruitPage(pageReqVO);
        PageResult<VolunteerRecruitRespVO> respPageResult = new PageResult<>();
        respPageResult.setTotal(pageResult.getTotal());
        respPageResult.setList(convertToRespVOList(pageResult.getList()));
        return success(respPageResult);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出志工招募 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:volunteer-recruit:export')")
    public void exportVolunteerRecruitExcel(@Valid VolunteerRecruitPageReqVO pageReqVO,
                                           HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(200);
        // TODO: 实现Excel导出逻辑
    }

    private VolunteerRecruitRespVO convertToRespVO(VolunteerRecruitDO recruit) {
        if (recruit == null) {
            return null;
        }
        VolunteerRecruitRespVO respVO = new VolunteerRecruitRespVO();
        respVO.setId(recruit.getId());
        respVO.setTitle(recruit.getTitle());
        respVO.setAuthor(recruit.getAuthor());
        respVO.setPublishTime(recruit.getPublishTime());
        respVO.setDepartment(recruit.getDepartment());
        respVO.setContent(recruit.getContent());
        respVO.setFormId(recruit.getFormId());
        respVO.setVolunteerType(recruit.getVolunteerType());
        respVO.setCreateTime(recruit.getCreateTime());

        if (recruit.getFormId() != null) {
            FormDO form = formMapper.selectById(recruit.getFormId());
            if (form != null) {
                respVO.setFormName(form.getName());
            }
        }

        return respVO;
    }

    private List<VolunteerRecruitRespVO> convertToRespVOList(List<VolunteerRecruitDO> list) {
        if (list == null || list.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        List<Long> formIds = list.stream()
                .map(VolunteerRecruitDO::getFormId)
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
                .map(recruit -> {
                    VolunteerRecruitRespVO respVO = convertToRespVO(recruit);
                    if (recruit.getFormId() != null && finalFormNameMap.containsKey(recruit.getFormId())) {
                        respVO.setFormName(finalFormNameMap.get(recruit.getFormId()));
                    }
                    return respVO;
                })
                .collect(Collectors.toList());
    }

}
