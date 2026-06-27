package com.qinlan.module.fabaosi.controller.app.training;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;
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
import java.util.List;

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
        // 为每个学修班统计当前报名人数
        for (TrainingDO training : list) {
            Long currentCount = formSubmissionMapper.selectCount(
                    Wrappers.<FormSubmissionDO>lambdaQuery()
                            .eq(FormSubmissionDO::getBizType, "training")
                            .eq(FormSubmissionDO::getBizId, training.getId())
                            .ne(FormSubmissionDO::getStatus, 2) // 排除已拒绝
            );
            training.setCurrentParticipants(currentCount != null ? currentCount.intValue() : 0);
        }
        return success(list);
    }

    @GetMapping("/public/get")
    @Operation(summary = "获取学修课程详情(无需登录)")
    public CommonResult<TrainingDO> getTraining(@RequestParam("id") Long id) {
        TrainingDO training = trainingService.getTraining(id);
        if (training != null) {
            // 查询当前报名人数
            Long currentCount = formSubmissionMapper.selectCount(
                    Wrappers.<FormSubmissionDO>lambdaQuery()
                            .eq(FormSubmissionDO::getBizType, "training")
                            .eq(FormSubmissionDO::getBizId, id)
                            .ne(FormSubmissionDO::getStatus, 2) // 排除已拒绝
            );
            training.setCurrentParticipants(currentCount != null ? currentCount.intValue() : 0);
        }
        return success(training);
    }

}
