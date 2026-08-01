package com.qinlan.module.fabaosi.controller.admin.buddhismactivity;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo.BuddhismActivityPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo.BuddhismActivityRespVO;
import com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo.BuddhismActivitySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhismactivity.BuddhismActivityDO;
import com.qinlan.module.fabaosi.service.buddhismactivity.BuddhismActivityService;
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

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils.getLoginUserNickname;

@Tag(name = "管理后台 - 佛事活动")
@RestController
@RequestMapping("/fabaosi/buddhism-activity")
@Validated
public class BuddhismActivityController {

    @Resource
    private BuddhismActivityService buddhismActivityService;

    @PostMapping("/create")
    @Operation(summary = "创建佛事活动")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism-activity:create')")
    public CommonResult<Long> createBuddhismActivity(@Valid @RequestBody BuddhismActivitySaveReqVO createReqVO) {
        return success(buddhismActivityService.createBuddhismActivity(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新佛事活动")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism-activity:update')")
    public CommonResult<Boolean> updateBuddhismActivity(@Valid @RequestBody BuddhismActivitySaveReqVO updateReqVO) {
        buddhismActivityService.updateBuddhismActivity(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除佛事活动")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism-activity:delete')")
    public CommonResult<Boolean> deleteBuddhismActivity(@RequestParam("id") Long id) {
        buddhismActivityService.deleteBuddhismActivity(id);
        return success(true);
    }

    @DeleteMapping("/delete-list")
    @Operation(summary = "批量删除佛事活动")
    @Parameter(name = "ids", description = "编号列表", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism-activity:delete')")
    public CommonResult<Boolean> deleteBuddhismActivityList(@RequestParam("ids") List<Long> ids) {
        buddhismActivityService.deleteBuddhismActivityListByIds(ids);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得佛事活动")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism-activity:query')")
    public CommonResult<BuddhismActivityRespVO> getBuddhismActivity(@RequestParam("id") Long id) {
        BuddhismActivityDO activity = buddhismActivityService.getBuddhismActivity(id);
        BuddhismActivityRespVO respVO = convertToRespVO(activity);
        return success(respVO);
    }

    @GetMapping("/page")
    @Operation(summary = "获得佛事活动分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism-activity:query')")
    public CommonResult<PageResult<BuddhismActivityRespVO>> getBuddhismActivityPage(@Valid BuddhismActivityPageReqVO pageReqVO) {
        PageResult<BuddhismActivityDO> pageResult = buddhismActivityService.getBuddhismActivityPage(pageReqVO);
        PageResult<BuddhismActivityRespVO> respPageResult = new PageResult<>();
        respPageResult.setTotal(pageResult.getTotal());
        respPageResult.setList(convertToRespVOList(pageResult.getList()));
        return success(respPageResult);
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出佛事活动 Excel")
    @PreAuthorize("@ss.hasPermission('fabaosi:buddhism-activity:export')")
    public void exportBuddhismActivityExcel(@Valid BuddhismActivityPageReqVO pageReqVO,
                                            HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(200);
        PageResult<BuddhismActivityDO> pageResult = buddhismActivityService.getBuddhismActivityPage(pageReqVO);
        // TODO: 实现Excel导出逻辑
    }

    private BuddhismActivityRespVO convertToRespVO(BuddhismActivityDO activity) {
        if (activity == null) {
            return null;
        }
        BuddhismActivityRespVO respVO = new BuddhismActivityRespVO();
        respVO.setId(activity.getId());
        respVO.setTitle(activity.getTitle());
        respVO.setBuddhismType(activity.getBuddhismType());
        respVO.setAuthor(activity.getAuthor());
        respVO.setStartTime(activity.getStartTime());
        respVO.setEndTime(activity.getEndTime());
        respVO.setCoverImage(activity.getCoverImage());
        respVO.setContent(activity.getContent());
        respVO.setRegistrationFormId(activity.getRegistrationFormId());
        respVO.setShowFinance(activity.getShowFinance());
        // TODO: 根据registrationFormId查询表单名称
        return respVO;
    }

    private List<BuddhismActivityRespVO> convertToRespVOList(List<BuddhismActivityDO> list) {
        if (list == null || list.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return list.stream()
                .map(this::convertToRespVO)
                .collect(java.util.stream.Collectors.toList());
    }

}
