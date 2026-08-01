package com.qinlan.module.fabaosi.controller.app.formsubmission;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.qinlan.module.fabaosi.controller.admin.form.vo.FormDetailRespVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionSubmitReqVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyAccommodationDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyAccommodationRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyFeedbackDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyFeedbackRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMySubmissionDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMySubmissionRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyZhunianDetailRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppMyZhunianRespVO;
import com.qinlan.module.fabaosi.controller.app.formsubmission.vo.AppSubmissionStatusRespVO;
import com.qinlan.module.fabaosi.service.form.FormService;
import com.qinlan.module.fabaosi.service.formsubmission.FormSubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端 - 表单提交
 * 
 * 接口权限说明：
 * - getFormDetail: 公开接口（无需登录，用于展示报名表单）
 * - submit/checkDuplicate: 需认证接口（需要微信授权登录）
 *
 * @author 法宝寺
 */
@Tag(name = "移动端 - 表单提交")
@RestController
@RequestMapping("/fabaosi/mobile-form-submission")
@Validated
public class MobileFormSubmissionController {

    @Resource
    private FormSubmissionService submissionService;

    @Resource
    private FormService formService;

    @PostMapping("/submit")
    @Operation(summary = "提交表单（需登录）")
    public CommonResult<Long> submit(@Valid @RequestBody FormSubmissionSubmitReqVO reqVO) {
        return success(submissionService.submit(reqVO));
    }

    @GetMapping("/check-duplicate")
    @Operation(summary = "检查姓名是否已报名（需登录）")
    public CommonResult<Boolean> checkDuplicate(
            @RequestParam("formId") Long formId,
            @RequestParam("bizType") String bizType,
            @RequestParam("bizId") Long bizId,
            @RequestParam("name") String name) {
        return success(submissionService.checkDuplicateName(formId, bizType, bizId, name));
    }

    @GetMapping("/check-submitted")
    @Operation(summary = "检查当前用户是否已提交（需登录）")
    public CommonResult<Boolean> checkSubmitted(
            @RequestParam("formId") Long formId,
            @RequestParam("bizType") String bizType,
            @RequestParam("bizId") Long bizId) {
        return success(submissionService.checkSubmitted(formId, bizType, bizId));
    }

    @GetMapping("/submission-status")
    @Operation(summary = "获取当前用户报名提交状态（需登录）")
    public CommonResult<AppSubmissionStatusRespVO> getSubmissionStatus(
            @RequestParam("bizType") String bizType,
            @RequestParam("bizId") Long bizId) {
        return success(submissionService.getSubmissionStatus(bizType, bizId));
    }

    @GetMapping("/mobile-form/detail")
    @Operation(summary = "获取表单详情（公开接口，用于移动端报名）")
    public CommonResult<FormDetailRespVO> getFormDetail(@RequestParam("id") Long id) {
        return success(formService.getFormDetail(id));
    }

    @GetMapping("/my-list")
    @Operation(summary = "获取当前用户的报名记录列表（需登录）")
    public CommonResult<List<AppMySubmissionRespVO>> getMyList(@RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(java.util.Collections.emptyList());
        }
        return success(submissionService.getMySubmissions(userId, pageSize));
    }

    @GetMapping("/detail/{id}")
    @Operation(summary = "获取报名详情（需登录）")
    public CommonResult<AppMySubmissionDetailRespVO> getSubmissionDetail(@PathVariable("id") Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(null);
        }
        return success(submissionService.getMySubmissionDetail(id, userId));
    }

    @GetMapping("/my-accommodations")
    @Operation(summary = "获取当前用户的住宿申请列表（需登录）")
    public CommonResult<List<AppMyAccommodationRespVO>> getMyAccommodations(@RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(java.util.Collections.emptyList());
        }
        return success(submissionService.getMyAccommodations(userId, pageSize));
    }

    @GetMapping("/accommodation-detail/{id}")
    @Operation(summary = "获取住宿申请详情（需登录）")
    public CommonResult<AppMyAccommodationDetailRespVO> getAccommodationDetail(@PathVariable("id") Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(null);
        }
        return success(submissionService.getMyAccommodationDetail(id, userId));
    }

    @GetMapping("/accommodation-form")
    @Operation(summary = "获取住宿申请表单（公开接口，用于移动端申请住宿）")
    public CommonResult<FormDetailRespVO> getAccommodationForm() {
        // 根据form_type='accommodation'动态查找表单，不需要写死ID
        return success(formService.getFormDetailByType("accommodation"));
    }

    @GetMapping("/zhunian-form")
    @Operation(summary = "获取助念申请表单（公开接口，用于移动端申请助念）")
    public CommonResult<FormDetailRespVO> getZhunianForm() {
        // 根据form_type='zhunian'动态查找表单，不需要写死ID
        return success(formService.getFormDetailByType("zhunian"));
    }

    @GetMapping("/feedback-form")
    @Operation(summary = "获取信息上报表单（公开接口，用于移动端信息上报）")
    public CommonResult<FormDetailRespVO> getFeedbackForm() {
        // 根据form_type='feedback'动态查找表单，不需要写死ID
        return success(formService.getFormDetailByType("feedback"));
    }

    @GetMapping("/training-form")
    @Operation(summary = "获取学修报名表单（公开接口，用于移动端学修报名）")
    public CommonResult<FormDetailRespVO> getTrainingForm() {
        // 根据form_type='TrainingType'动态查找表单，不需要写死ID
        return success(formService.getFormDetailByType("TrainingType"));
    }

    @GetMapping("/my-zhunian")
    @Operation(summary = "获取当前用户的助念申请列表（需登录）")
    public CommonResult<List<AppMyZhunianRespVO>> getMyZhunianList(@RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(java.util.Collections.emptyList());
        }
        return success(submissionService.getMyZhunianList(userId, pageSize));
    }

    @GetMapping("/zhunian-detail/{id}")
    @Operation(summary = "获取助念申请详情（需登录）")
    public CommonResult<AppMyZhunianDetailRespVO> getZhunianDetail(@PathVariable("id") Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(null);
        }
        return success(submissionService.getMyZhunianDetail(id, userId));
    }

    @GetMapping("/my-feedback")
    @Operation(summary = "获取当前用户的寺务上报列表（需登录）")
    public CommonResult<List<AppMyFeedbackRespVO>> getMyFeedbackList(@RequestParam(value = "pageSize", defaultValue = "20") Integer pageSize) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(java.util.Collections.emptyList());
        }
        return success(submissionService.getMyFeedbackList(userId, pageSize));
    }

    @GetMapping("/feedback-detail/{id}")
    @Operation(summary = "获取寺务上报详情（需登录）")
    public CommonResult<AppMyFeedbackDetailRespVO> getFeedbackDetail(@PathVariable("id") Long id) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(null);
        }
        return success(submissionService.getMyFeedbackDetail(id, userId));
    }

}
