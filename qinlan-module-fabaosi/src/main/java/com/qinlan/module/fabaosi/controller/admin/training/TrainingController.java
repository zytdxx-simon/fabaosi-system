package com.qinlan.module.fabaosi.controller.admin.training;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingRespVO;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.form.FormDO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import com.qinlan.module.fabaosi.dal.mysql.form.FormMapper;
import com.qinlan.module.fabaosi.service.training.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 学修课程")
@RestController
@RequestMapping("/fabaosi/training")
@Validated
public class TrainingController {

    @Resource
    private TrainingService trainingService;

    @Resource
    private FormMapper formMapper;

    @PostMapping("/create")
    @Operation(summary = "创建学修课程")
    @PreAuthorize("@ss.hasPermission('fabaosi:training:create')")
    public CommonResult<Long> createTraining(@Valid @RequestBody TrainingSaveReqVO createReqVO) {
        return success(trainingService.createTraining(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新学修课程")
    @PreAuthorize("@ss.hasPermission('fabaosi:training:update')")
    public CommonResult<Boolean> updateTraining(@Valid @RequestBody TrainingSaveReqVO updateReqVO) {
        trainingService.updateTraining(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除学修课程")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:training:delete')")
    public CommonResult<Boolean> deleteTraining(@RequestParam("id") Long id) {
        trainingService.deleteTraining(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得学修课程")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('fabaosi:training:query')")
    public CommonResult<TrainingRespVO> getTraining(@RequestParam("id") Long id) {
        TrainingDO training = trainingService.getTraining(id);
        TrainingRespVO respVO = convertToRespVO(training);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得学修课程分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:training:query')")
    public CommonResult<PageResult<TrainingRespVO>> getTrainingPage(@Valid TrainingPageReqVO pageReqVO) {
        PageResult<TrainingDO> pageResult = trainingService.getTrainingPage(pageReqVO);
        PageResult<TrainingRespVO> respPageResult = new PageResult<>();
        respPageResult.setTotal(pageResult.getTotal());
        respPageResult.setList(convertToRespVOList(pageResult.getList()));
        return success(respPageResult);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新学修课程状态（启用/停用）")
    @PreAuthorize("@ss.hasPermission('fabaosi:training:update')")
    public CommonResult<Boolean> updateTrainingStatus(@RequestParam("id") Long id,
                                                       @RequestParam("status") String status) {
        trainingService.updateTrainingStatus(id, status);
        return success(true);
    }

    private TrainingRespVO convertToRespVO(TrainingDO training) {
        if (training == null) {
            return null;
        }
        TrainingRespVO respVO = new TrainingRespVO();
        respVO.setId(training.getId());
        respVO.setTitle(training.getTitle());
        respVO.setSubtitle(training.getSubtitle());
        respVO.setDescription(training.getDescription());
        respVO.setDuration(training.getDuration());
        respVO.setSchedule(training.getSchedule());
        respVO.setMaxParticipants(training.getMaxParticipants());
        respVO.setCurrentParticipants(training.getCurrentParticipants());
        respVO.setLevel(training.getLevel());
        respVO.setTheme(training.getTheme());
        respVO.setSort(training.getSort());
        respVO.setFormId(training.getFormId());
        respVO.setStatus(training.getStatus());
        respVO.setOpenRegistration(training.getOpenRegistration());
        respVO.setCreateTime(training.getCreateTime());

        // 查询表单名称
        if (training.getFormId() != null) {
            FormDO form = formMapper.selectById(training.getFormId());
            if (form != null) {
                respVO.setFormName(form.getName());
            }
        }

        return respVO;
    }

    private List<TrainingRespVO> convertToRespVOList(List<TrainingDO> list) {
        if (list == null || list.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 批量查询表单信息
        List<Long> formIds = list.stream()
                .map(TrainingDO::getFormId)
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
                .map(training -> {
                    TrainingRespVO respVO = convertToRespVO(training);
                    if (training.getFormId() != null && finalFormNameMap.containsKey(training.getFormId())) {
                        respVO.setFormName(finalFormNameMap.get(training.getFormId()));
                    }
                    return respVO;
                })
                .collect(Collectors.toList());
    }

}
