package com.qinlan.module.fabaosi.controller.admin.course;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseTagSaveReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseTagRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseTagDO;
import com.qinlan.module.fabaosi.service.course.CourseTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 课程标签")
@RestController
@RequestMapping("/fabaosi/course-tag")
@Validated
public class CourseTagController {

    @Resource
    private CourseTagService courseTagService;

    @GetMapping("/list")
    @Operation(summary = "获得标签列表（按学修班）")
    @Parameter(name = "trainingId", description = "学修班ID", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    public CommonResult<List<CourseTagRespVO>> getCourseTagList(@RequestParam("trainingId") Long trainingId) {
        List<CourseTagDO> list = courseTagService.getCourseTagListByTrainingId(trainingId);
        List<CourseTagRespVO> result = list.stream().map(this::convertToRespVO).collect(Collectors.toList());
        return success(result);
    }

    @GetMapping("/all")
    @Operation(summary = "获得所有学修班的标签列表（含学修班名称，Redis缓存）")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    public CommonResult<List<CourseTagRespVO>> getAllCourseTags() {
        return success(courseTagService.getAllCourseTagsWithTrainingName());
    }

    @PostMapping("/create")
    @Operation(summary = "创建标签")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:create')")
    public CommonResult<Long> createCourseTag(@Valid @RequestBody CourseTagSaveReqVO createReqVO) {
        return success(courseTagService.createCourseTag(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新标签")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:update')")
    public CommonResult<Boolean> updateCourseTag(@Valid @RequestBody CourseTagSaveReqVO updateReqVO) {
        courseTagService.updateCourseTag(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除标签")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:delete')")
    public CommonResult<Boolean> deleteCourseTag(@RequestParam("id") Long id) {
        courseTagService.deleteCourseTag(id);
        return success(true);
    }

    private CourseTagRespVO convertToRespVO(CourseTagDO tag) {
        CourseTagRespVO respVO = new CourseTagRespVO();
        respVO.setId(tag.getId());
        respVO.setTrainingId(tag.getTrainingId());
        respVO.setName(tag.getName());
        respVO.setSort(tag.getSort());
        respVO.setCreateTime(tag.getCreateTime());
        return respVO;
    }

}
