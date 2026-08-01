package com.qinlan.module.fabaosi.controller.app.course;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.controller.app.course.vo.AppCourseTagRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseTagDO;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseTagMapper;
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
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端 - 课程标签（公开接口，无需登录）
 *
 * @author fabaosi
 */
@Tag(name = "移动端 - 课程标签（公开）")
@RestController
@RequestMapping("/fabaosi/course-tag")
@Validated
@PermitAll
public class AppCourseTagController {

    @Resource
    private CourseTagMapper courseTagMapper;

    @GetMapping("/public/list")
    @Operation(summary = "获取课程标签列表（按学修班）")
    @Parameter(name = "trainingId", description = "学修班ID", required = true)
    public CommonResult<List<AppCourseTagRespVO>> getPublicTagList(
            @RequestParam("trainingId") Long trainingId) {
        List<CourseTagDO> tagList = courseTagMapper.selectListByTrainingId(trainingId);
        if (tagList == null || tagList.isEmpty()) {
            return success(Collections.emptyList());
        }
        List<AppCourseTagRespVO> result = tagList.stream().map(tag -> {
            AppCourseTagRespVO vo = new AppCourseTagRespVO();
            vo.setId(tag.getId());
            vo.setName(tag.getName());
            vo.setSort(tag.getSort());
            return vo;
        }).collect(Collectors.toList());
        return success(result);
    }
}
