package com.qinlan.module.fabaosi.controller.app.training;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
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
 * 移动端 - 培训课程（公开接口，无需登录）
 *
 * @author fabaosi
 */
@Tag(name = "移动端 - 培训课程（公开）")
@RestController
@RequestMapping("/fabaosi/mobile-training")
@Validated
@PermitAll
public class MobileTrainingController {

    @Resource
    private TrainingService trainingService;

    @GetMapping("/public/list")
    @Operation(summary = "获取公开培训列表（无需登录，仅返回已启用的）")
    public CommonResult<List<TrainingDO>> getPublicTrainingList() {
        return success(trainingService.getPublicTrainingList());
    }

    @GetMapping("/public/get")
    @Operation(summary = "获取培训课程详情（无需登录）")
    public CommonResult<TrainingDO> getTraining(@RequestParam("id") Long id) {
        return success(trainingService.getTraining(id));
    }

}
