package com.qinlan.module.fabaosi.controller.app.activity;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivityPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.activity.vo.ActivityRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.activity.ActivityDO;
import com.qinlan.module.fabaosi.dal.mysql.formsubmission.FormSubmissionMapper;
import com.qinlan.module.fabaosi.service.activity.ActivityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端活动 Controller（公开接口，无需登录）
 * 用于微信公众号等移动端场景访问
 *
 * @author 法报寺
 */
@Tag(name = "移动端 - 活动（公开）")
@RestController
@RequestMapping("/fabaosi/mobile-activity")
@Validated
@PermitAll
public class MobileActivityController {

    @Resource
    private ActivityService activityService;

    @Resource
    private FormSubmissionMapper formSubmissionMapper;

    @GetMapping("/public/list")
    @Operation(summary = "获取公开活动列表（无需登录）")
    public CommonResult<PageResult<ActivityRespVO>> getPublicActivityList(@Valid ActivityPageReqVO pageReqVO) {
        // 获取公开活动列表（只返回已发布、未删除的活动）
        PageResult<ActivityDO> pageResult = activityService.getPublicActivityPage(pageReqVO);
        PageResult<ActivityRespVO> respVOPageResult = BeanUtils.toBean(pageResult, ActivityRespVO.class);

        List<ActivityRespVO> activityList = respVOPageResult.getList();
        if (activityList != null && !activityList.isEmpty()) {
            // 批量一次性统计所有活动的已报名人数，避免 N+1
            List<Long> activityIds = activityList.stream().map(ActivityRespVO::getId).collect(Collectors.toList());
            Map<Long, Integer> countMap = formSubmissionMapper.toBizCountMap(
                    formSubmissionMapper.countGroupByBizId("activity", activityIds));
            for (ActivityRespVO activity : activityList) {
                activity.setRegisteredCount(countMap.getOrDefault(activity.getId(), 0));
            }
        }

        return success(respVOPageResult);
    }

    @GetMapping("/public/detail")
    @Operation(summary = "获取公开活动详情（无需登录）")
    @Parameter(name = "id", description = "活动编号", required = true, example = "1024")
    public CommonResult<ActivityRespVO> getPublicActivityDetail(@RequestParam("id") Long id) {
        // 获取公开活动详情
        ActivityDO activity = activityService.getPublicActivity(id);
        ActivityRespVO respVO = BeanUtils.toBean(activity, ActivityRespVO.class);

        // 查询已报名人数
        Map<Long, Integer> countMap = formSubmissionMapper.toBizCountMap(
                formSubmissionMapper.countGroupByBizId("activity", Collections.singletonList(id)));
        respVO.setRegisteredCount(countMap.getOrDefault(id, 0));

        return success(respVO);
    }

}
