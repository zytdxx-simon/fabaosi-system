package com.qinlan.module.fabaosi.controller.admin.course;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseRespVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import com.qinlan.module.fabaosi.dal.mysql.training.TrainingMapper;
import com.qinlan.module.fabaosi.service.course.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 课程管理")
@RestController
@RequestMapping("/fabaosi/course")
@Validated
public class CourseController {

    @Resource
    private CourseService courseService;

    @Resource
    private TrainingMapper trainingMapper;

    @PostMapping("/create")
    @Operation(summary = "创建课程")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:create')")
    public CommonResult<Long> createCourse(@Valid @RequestBody CourseSaveReqVO createReqVO) {
        return success(courseService.createCourse(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新课程")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:update')")
    public CommonResult<Boolean> updateCourse(@Valid @RequestBody CourseSaveReqVO updateReqVO) {
        courseService.updateCourse(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除课程")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:delete')")
    public CommonResult<Boolean> deleteCourse(@RequestParam("id") Long id) {
        courseService.deleteCourse(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得课程")
    @Parameter(name = "id", description = "编号", required = true, example = "1")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    public CommonResult<CourseRespVO> getCourse(@RequestParam("id") Long id) {
        CourseDO course = courseService.getCourse(id);
        return success(convertToRespVO(course));
    }

    @GetMapping("/page")
    @Operation(summary = "获得课程分页")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    public CommonResult<PageResult<CourseRespVO>> getCoursePage(@Valid CoursePageReqVO pageReqVO) {
        PageResult<CourseDO> pageResult = courseService.getCoursePage(pageReqVO);
        PageResult<CourseRespVO> respPageResult = new PageResult<>();
        respPageResult.setTotal(pageResult.getTotal());
        respPageResult.setList(convertToRespVOList(pageResult.getList()));
        return success(respPageResult);
    }

    @PutMapping("/update-status")
    @Operation(summary = "更新课程状态（启用/停用）")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:update')")
    public CommonResult<Boolean> updateCourseStatus(@RequestParam("id") Long id,
                                                     @RequestParam("status") String status) {
        courseService.updateCourseStatus(id, status);
        return success(true);
    }

    private CourseRespVO convertToRespVO(CourseDO course) {
        if (course == null) {
            return null;
        }
        CourseRespVO respVO = new CourseRespVO();
        respVO.setId(course.getId());
        respVO.setTitle(course.getTitle());
        respVO.setAuthor(course.getAuthor());
        respVO.setTrainingId(course.getTrainingId());
        respVO.setCourseType(course.getCourseType());
        respVO.setPublishTime(course.getPublishTime());
        respVO.setCoverImage(course.getCoverImage());
        respVO.setAudioFile(course.getAudioFile());
        respVO.setContent(course.getContent());
        respVO.setClickCount(course.getClickCount());
        respVO.setStatus(course.getStatus());
        respVO.setCreateTime(course.getCreateTime());

        // 查询培训班名称
        if (course.getTrainingId() != null) {
            TrainingDO training = trainingMapper.selectById(course.getTrainingId());
            if (training != null) {
                respVO.setTrainingName(training.getTitle());
            }
        }

        return respVO;
    }

    private List<CourseRespVO> convertToRespVOList(List<CourseDO> list) {
        if (list == null || list.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 批量查询培训班信息
        List<Long> trainingIds = list.stream()
                .map(CourseDO::getTrainingId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, String> trainingNameMap = new HashMap<>();
        if (!trainingIds.isEmpty()) {
            List<TrainingDO> trainings = trainingMapper.selectBatchIds(trainingIds);
            trainingNameMap = trainings.stream()
                    .collect(Collectors.toMap(TrainingDO::getId, TrainingDO::getTitle));
        }

        final Map<Long, String> finalTrainingNameMap = trainingNameMap;
        return list.stream()
                .map(course -> {
                    CourseRespVO respVO = convertToRespVO(course);
                    if (course.getTrainingId() != null && finalTrainingNameMap.containsKey(course.getTrainingId())) {
                        respVO.setTrainingName(finalTrainingNameMap.get(course.getTrainingId()));
                    }
                    return respVO;
                })
                .collect(Collectors.toList());
    }

}
