package com.qinlan.module.fabaosi.controller.admin.course;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionRespVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionSaveReqVO;
import com.qinlan.module.fabaosi.service.course.CourseCollectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 课程合集")
@RestController
@RequestMapping("/fabaosi/course-collection")
@Validated
public class CourseCollectionController {

    @Resource
    private CourseCollectionService courseCollectionService;

    @PostMapping("/create")
    @Operation(summary = "创建课程合集")
    @PreAuthorize("@ss.hasPermission('fabaosi:course-collection:create')")
    public CommonResult<Long> createCourseCollection(@Valid @RequestBody CourseCollectionSaveReqVO createReqVO) {
        return success(courseCollectionService.createCourseCollection(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新课程合集")
    @PreAuthorize("@ss.hasPermission('fabaosi:course-collection:update')")
    public CommonResult<Boolean> updateCourseCollection(@Valid @RequestBody CourseCollectionSaveReqVO updateReqVO) {
        courseCollectionService.updateCourseCollection(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除课程合集")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course-collection:delete')")
    public CommonResult<Boolean> deleteCourseCollection(@RequestParam("id") Long id) {
        courseCollectionService.deleteCourseCollection(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得课程合集详情")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course-collection:query')")
    public CommonResult<CourseCollectionRespVO> getCourseCollection(@RequestParam("id") Long id) {
        return success(courseCollectionService.getCourseCollectionDetail(id));
    }

    @GetMapping("/page")
    @Operation(summary = "获得课程合集分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:course-collection:query')")
    public CommonResult<PageResult<CourseCollectionRespVO>> getCourseCollectionPage(@Valid CourseCollectionPageReqVO pageReqVO) {
        return success(courseCollectionService.getCourseCollectionPage(pageReqVO));
    }

    @GetMapping("/course-ids")
    @Operation(summary = "获取合集中的课程ID列表")
    @Parameter(name = "collectionId", description = "合集ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course-collection:query')")
    public CommonResult<List<Long>> getCourseIdsByCollectionId(@RequestParam("collectionId") Long collectionId) {
        return success(courseCollectionService.getCourseIdsByCollectionId(collectionId));
    }

}
