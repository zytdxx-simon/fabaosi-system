package com.qinlan.module.fabaosi.controller.admin.formsubmission;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionBatchUpdateReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionRespVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionSubmitReqVO;
import com.qinlan.module.fabaosi.service.formsubmission.FormSubmissionService;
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

import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;
import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 法报寺表单提交")
@RestController
@RequestMapping("/fabaosi/form-submission")
@Validated
public class FormSubmissionController {

    @Resource
    private FormSubmissionService submissionService;

    @PostMapping("/submit")
    @Operation(summary = "提交表单（前台填写也可调用）")
    public CommonResult<Long> submit(@Valid @RequestBody FormSubmissionSubmitReqVO reqVO) {
        return success(submissionService.submit(reqVO));
    }

    @GetMapping("/check-duplicate")
    @Operation(summary = "检查姓名是否已报名")
    public CommonResult<Boolean> checkDuplicate(
            @RequestParam("formId") Long formId,
            @RequestParam("bizType") String bizType,
            @RequestParam("bizId") Long bizId,
            @RequestParam("name") String name) {
        return success(submissionService.checkDuplicateName(formId, bizType, bizId, name));
    }

    @GetMapping("/get")
    @Operation(summary = "获取提交详情")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:query')")
    public CommonResult<FormSubmissionRespVO> get(@RequestParam("id") Long id) {
        return success(submissionService.getSubmissionDetail(id));
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除提交")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:query')")
    public CommonResult<Boolean> delete(@RequestParam("id") Long id) {
        submissionService.deleteSubmission(id);
        return success(true);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新报名状态")
    @Parameter(name = "id", description = "编号", required = true)
    @Parameter(name = "status", description = "状态：1-已通过，2-已拒绝", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:update')")
    public CommonResult<Boolean> updateStatus(
            @RequestParam("id") Long id,
            @RequestParam("status") Integer status) {
        submissionService.updateSubmissionStatus(id, status);
        return success(true);
    }

    @PutMapping("/batch-update-status")
    @Operation(summary = "批量更新报名状态")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:update')")
    public CommonResult<Boolean> batchUpdateStatus(@Valid @RequestBody FormSubmissionBatchUpdateReqVO reqVO) {
        // 从第一条报名记录中获取活动ID
        Long activityId = null;
        if (reqVO.getIds() != null && !reqVO.getIds().isEmpty()) {
            com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO submission = 
                    submissionService.getSubmission(reqVO.getIds().get(0));
            if (submission != null) {
                activityId = submission.getBizId();
            }
        }
        
        // 如果blacklistType为all_activity表示所有活动黑名单，此时activityId传null
        if (com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_ALL_ACTIVITY.equals(reqVO.getBlacklistType())) {
            activityId = null;
        }
        
        submissionService.batchUpdateSubmissionStatus(
                reqVO.getIds(), 
                reqVO.getStatus(), 
                reqVO.getReason(), 
                reqVO.getAddToBlacklist(),
                activityId
        );
        return success(true);
    }

    @PostMapping("/page")
    @Operation(summary = "提交分页（POST 形式以承载字段过滤数组）")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:query')")
    public CommonResult<PageResult<FormSubmissionRespVO>> page(@Valid @RequestBody FormSubmissionPageReqVO reqVO) {
        return success(submissionService.getSubmissionPage(reqVO));
    }

    @PostMapping("/export-excel")
    @Operation(summary = "导出表单提交记录 Excel（动态列）")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportExcel(@Valid @RequestBody FormSubmissionPageReqVO reqVO,
                            HttpServletResponse response) throws IOException {
        submissionService.exportSubmissionExcel(reqVO, response);
    }

}
