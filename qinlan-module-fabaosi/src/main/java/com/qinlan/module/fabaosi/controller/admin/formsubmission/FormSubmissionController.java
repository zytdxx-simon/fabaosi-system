package com.qinlan.module.fabaosi.controller.admin.formsubmission;

import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionAdminSubmitReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionBatchUpdateReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionRespVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionSubmitReqVO;
import com.qinlan.module.fabaosi.controller.admin.formsubmission.vo.FormSubmissionUpdateStatusReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO;
import com.qinlan.module.fabaosi.enums.SubmissionStatusEnum;
import com.qinlan.module.fabaosi.service.formsubmission.FormSubmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:update')")
    public CommonResult<Boolean> updateStatus(@Valid @RequestBody FormSubmissionUpdateStatusReqVO reqVO) {
        // 如果是拒绝操作，需要获取活动ID用于黑名单检查
        Long activityId = null;
        Boolean addToBlacklist = reqVO.getAddToBlacklist();
        
        if (reqVO.getStatus() != null && reqVO.getStatus() == 2) { // 2-已拒绝
            com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO submission = 
                    submissionService.getSubmission(reqVO.getId());
            if (submission != null) {
                activityId = submission.getBizId();
            }
        }
        
        // 根据blacklistType处理
        String blacklistType = reqVO.getBlacklistType();
        if (blacklistType != null) {
            if ("none".equals(blacklistType)) {
                addToBlacklist = false;
            } else if (com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_ALL_ACTIVITY.equals(blacklistType)) {
                activityId = null;
                addToBlacklist = true;
            } else if (com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_THIS_ACTIVITY.equals(blacklistType)) {
                addToBlacklist = true;
            }
        }
        
        submissionService.updateSubmissionStatus(reqVO.getId(), reqVO.getStatus(), reqVO.getReason(), addToBlacklist, activityId);
        
        // 如果是处理完成（状态3），更新备注
        if (reqVO.getStatus() != null && SubmissionStatusEnum.COMPLETED.equals(reqVO.getStatus())) {
            submissionService.completeSubmission(reqVO.getId(), reqVO.getRemark());
        }
        
        return success(true);
    }

    @PutMapping("/batch-update-status")
    @Operation(summary = "批量更新报名状态")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:update')")
    public CommonResult<Boolean> batchUpdateStatus(@Valid @RequestBody FormSubmissionBatchUpdateReqVO reqVO) {
        Long activityId = null;
        Boolean addToBlacklist = reqVO.getAddToBlacklist();
        
        if (reqVO.getIds() != null && !reqVO.getIds().isEmpty()) {
            com.qinlan.module.fabaosi.dal.dataobject.formsubmission.FormSubmissionDO submission = 
                    submissionService.getSubmission(reqVO.getIds().get(0));
            if (submission != null) {
                activityId = submission.getBizId();
            }
        }
        
        String blacklistType = reqVO.getBlacklistType();
        if (blacklistType != null) {
            if ("none".equals(blacklistType)) {
                addToBlacklist = false;
            } else if (com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_ALL_ACTIVITY.equals(blacklistType)) {
                activityId = null;
                addToBlacklist = true;
            } else if (com.qinlan.module.fabaosi.service.blacklist.BlacklistService.BLACKLIST_TYPE_THIS_ACTIVITY.equals(blacklistType)) {
                addToBlacklist = true;
            }
        }
        
        submissionService.batchUpdateSubmissionStatus(
                reqVO.getIds(), 
                reqVO.getStatus(), 
                reqVO.getReason(), 
                addToBlacklist,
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

    @PostMapping("/admin-submit")
    @Operation(summary = "管理后台手动添加报名（跳过校验，默认审核通过）")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:create')")
    public CommonResult<Long> adminSubmit(@Valid @RequestBody FormSubmissionAdminSubmitReqVO reqVO) {
        return success(submissionService.adminSubmit(reqVO));
    }

    @GetMapping("/download-template")
    @Operation(summary = "下载导入报名模板 Excel（含中文表头和隐藏映射 sheet）")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:query')")
    public void downloadTemplate(@RequestParam("formId") Long formId,
                                  HttpServletResponse response) throws IOException {
        submissionService.downloadImportTemplate(formId, response);
    }

    @PostMapping("/import-excel")
    @Operation(summary = "导入 Excel 报名数据(默认审核通过)")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:create')")
    public CommonResult<Integer> importExcel(@RequestParam("file") MultipartFile file,
                                              @RequestParam("formId") Long formId,
                                              @RequestParam("bizType") String bizType,
                                              @RequestParam("bizId") Long bizId) throws IOException {
        return success(submissionService.importExcel(file, formId, bizType, bizId));
    }

    @PutMapping("/update-field-value")
    @Operation(summary = "更新报名字段值")
    @PreAuthorize("@ss.hasPermission('fabaosi:form:submission:update')")
    public CommonResult<Boolean> updateFieldValue(
            @RequestParam("submissionId") Long submissionId,
            @RequestParam("fieldCode") String fieldCode,
            @RequestParam("value") String value) {
        submissionService.updateSubmissionFieldValue(submissionId, fieldCode, value);
        return success(true);
    }

}
