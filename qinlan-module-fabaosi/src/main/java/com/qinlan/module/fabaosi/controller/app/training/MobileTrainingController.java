package com.qinlan.module.fabaosi.controller.app.training;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionMapper;
import com.qinlan.module.fabaosi.service.training.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端 - 学修课程（公开接口，无需登录）
 *
 * @author fabaosi
 */
@Tag(name = "移动端 - 学修课程（公开）")
@RestController
@RequestMapping("/fabaosi/mobile-training")
@Validated
@PermitAll
public class MobileTrainingController {

    @Resource
    private TrainingService trainingService;

    @Resource
    private FormSubmissionMapper formSubmissionMapper;

    @GetMapping("/public/list")
    @Operation(summary = "获取公开学修列表(无需登录,仅返回已启用的)")
    public CommonResult<List<TrainingDO>> getPublicTrainingList() {
        List<TrainingDO> list = trainingService.getPublicTrainingList();
        if (list == null || list.isEmpty()) {
            return success(list);
        }
        // 批量一次性统计所有学修班的当前报名人数（排除已拒绝），避免 N+1
        List<Long> trainingIds = list.stream().map(TrainingDO::getId).collect(Collectors.toList());
        Map<Long, Integer> countMap = formSubmissionMapper.toBizCountMap(
                formSubmissionMapper.countGroupByBizIdExcludeRejected("training", trainingIds));
        for (TrainingDO training : list) {
            training.setCurrentParticipants(countMap.getOrDefault(training.getId(), 0));
        }
        return success(list);
    }

    @GetMapping("/public/get")
    @Operation(summary = "获取学修课程详情(无需登录)")
    public CommonResult<TrainingDO> getTraining(@RequestParam("id") Long id) {
        TrainingDO training = trainingService.getTraining(id);
        if (training != null) {
            // 查询当前报名人数
            Map<Long, Integer> countMap = formSubmissionMapper.toBizCountMap(
                    formSubmissionMapper.countGroupByBizIdExcludeRejected("training", Collections.singletonList(id)));
            training.setCurrentParticipants(countMap.getOrDefault(id, 0));
        }
        return success(training);
    }

}
