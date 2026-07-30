package com.qinlan.module.fabaosi.controller.app.course;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionRespVO;
import com.qinlan.module.fabaosi.controller.app.course.vo.AppCourseRespVO;
import com.qinlan.module.fabaosi.service.course.CourseCollectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端 - 课程合集（公开接口，无需登录）
 *
 * @author fabaosi
 */
@Tag(name = "移动端 - 课程合集（公开）")
@RestController
@RequestMapping("/fabaosi/course-collection")
@Validated
@PermitAll
@Slf4j
public class AppCourseCollectionController {

    @Resource
    private CourseCollectionService courseCollectionService;

    @GetMapping("/public/list")
    @Operation(summary = "获取公开合集列表（无需登录，支持按学修班和标签过滤）")
    @Parameters({
            @Parameter(name = "trainingId", description = "学修班ID"),
            @Parameter(name = "courseTagId", description = "课程标签ID")
    })
    public CommonResult<List<CourseCollectionRespVO>> getPublicCollectionList(
            @RequestParam(value = "trainingId", required = false) Long trainingId,
            @RequestParam(value = "courseTagId", required = false) Long courseTagId) {
        long startTime = System.currentTimeMillis();
        log.info("[AppCourseCollectionController][getPublicCollectionList] 入口 trainingId={}, courseTagId={}", trainingId, courseTagId);
        CourseCollectionPageReqVO pageReqVO = new CourseCollectionPageReqVO();
        pageReqVO.setPageNo(1);
        pageReqVO.setPageSize(200);
        pageReqVO.setTrainingId(trainingId);
        pageReqVO.setCourseTagId(courseTagId);
        log.info("[AppCourseCollectionController][getPublicCollectionList] 调用 courseCollectionService.getCourseCollectionPage");
        List<CourseCollectionRespVO> list = courseCollectionService.getCourseCollectionPage(pageReqVO).getList();
        log.info("[AppCourseCollectionController][getPublicCollectionList] 返回 list.size={}, cost={}ms", list.size(), System.currentTimeMillis() - startTime);
        return success(list);
    }

    @GetMapping("/public/courses")
    @Operation(summary = "分页获取合集内的课程列表（无需登录）")
    @Parameters({
            @Parameter(name = "collectionId", description = "合集ID", required = true),
            @Parameter(name = "pageNo", description = "页码（从1开始）"),
            @Parameter(name = "pageSize", description = "每页条数（默认20，最大200）")
    })
    public CommonResult<List<AppCourseRespVO>> getCollectionCourses(
            @RequestParam("collectionId") Long collectionId,
            @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer pageSize) {
        long startTime = System.currentTimeMillis();
        log.info("[AppCourseCollectionController][getCollectionCourses] 入口 collectionId={}, pageNo={}, pageSize={}", collectionId, pageNo, pageSize);
        int safePageNo = pageNo == null || pageNo < 1 ? 1 : pageNo;
        int safePageSize = pageSize == null || pageSize < 1 ? 20 : Math.min(pageSize, 200);
        log.info("[AppCourseCollectionController][getCollectionCourses] 调用 courseCollectionService.getCollectionCoursesPage");
        List<AppCourseRespVO> list = courseCollectionService.getCollectionCoursesPage(collectionId, safePageNo, safePageSize);
        log.info("[AppCourseCollectionController][getCollectionCourses] 返回 list.size={}, cost={}ms", list.size(), System.currentTimeMillis() - startTime);
        return success(list);
    }
}
