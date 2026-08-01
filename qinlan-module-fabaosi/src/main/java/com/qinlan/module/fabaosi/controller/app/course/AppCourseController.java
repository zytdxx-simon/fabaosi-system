package com.qinlan.module.fabaosi.controller.app.course;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qinlan.module.fabaosi.controller.app.course.vo.AppCourseRespVO;
import com.qinlan.module.fabaosi.controller.app.course.vo.MyCourseStatusRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseStudyRecordDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseTagDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseViewRecordDO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseStudyRecordMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseTagMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseViewRecordMapper;
import com.qinlan.module.fabaosi.dal.mysql.training.TrainingMapper;
import com.qinlan.module.fabaosi.service.course.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

/**
 * 移动端 - 课程（公开接口，无需登录）
 *
 * @author fabaosi
 */
@Tag(name = "移动端 - 课程（公开）")
@RestController
@RequestMapping("/fabaosi/course")
@Validated
@PermitAll
@Slf4j
public class AppCourseController {

    @Resource
    private CourseService courseService;

    @Resource
    private TrainingMapper trainingMapper;

    @Resource
    private CourseTagMapper courseTagMapper;

    @Resource
    private CourseStudyRecordMapper courseStudyRecordMapper;

    @Resource
    private CourseViewRecordMapper courseViewRecordMapper;

    @GetMapping("/public/list")
    @Operation(summary = "获取公开课程列表（无需登录，仅返回已启用的，支持按学修班过滤、标题搜索、标签筛选和分页）")
    @Parameter(name = "trainingId", description = "学修班ID")
    @Parameter(name = "title", description = "课程标题（模糊搜索）")
    @Parameter(name = "courseTagId", description = "课程标签ID")
    @Parameter(name = "pageNo", description = "页码（从1开始）")
    @Parameter(name = "pageSize", description = "每页条数（默认20，最大200）")
    public CommonResult<List<AppCourseRespVO>> getPublicCourseList(
            @RequestParam(value = "trainingId", required = false) Long trainingId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "courseTagId", required = false) Long courseTagId,
            @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", required = false, defaultValue = "20") Integer pageSize) {
        long startTime = System.currentTimeMillis();
        log.info("[AppCourseController][getPublicCourseList] 入口 trainingId={}, title={}, courseTagId={}, pageNo={}, pageSize={}",
                trainingId, title, courseTagId, pageNo, pageSize);
        // 分页查询：仅返回已启用的课程，pageSize 限制在 1-200 之间
        int safePageNo = pageNo == null || pageNo < 1 ? 1 : pageNo;
        int safePageSize = pageSize == null || pageSize < 1 ? 20 : Math.min(pageSize, 200);

        com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO pageReqVO =
                new com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO();
        pageReqVO.setPageNo(safePageNo);
        pageReqVO.setPageSize(safePageSize);
        pageReqVO.setTrainingId(trainingId);
        pageReqVO.setTitle(title);
        pageReqVO.setCourseTagId(courseTagId);
        pageReqVO.setStatus("ENABLE");

        log.info("[AppCourseController][getPublicCourseList] 调用 courseService.getCoursePage");
        List<CourseDO> list = courseService.getCoursePage(pageReqVO).getList();
        log.info("[AppCourseController][getPublicCourseList] 返回 list.size={}, cost={}ms", list.size(), System.currentTimeMillis() - startTime);
        return success(convertToRespVOList(list));
    }

    @GetMapping("/public/detail")
    @Operation(summary = "获取课程详情（无需登录）")
    @Parameter(name = "id", description = "课程编号", required = true)
    public CommonResult<AppCourseRespVO> getCourseDetail(@RequestParam("id") Long id) {
        CourseDO course = courseService.getCourse(id);
        return success(convertToRespVO(course));
    }

    @PutMapping("/increment-view-count")
    @Operation(summary = "增加课程浏览人次（无需登录）")
    @Parameter(name = "id", description = "课程编号", required = true)
    public CommonResult<Boolean> incrementViewCount(@RequestParam("id") Long id) {
        courseService.incrementViewCount(id);
        return success(true);
    }

    @PostMapping("/view-record/create")
    @Operation(summary = "创建课程浏览记录（进入页面时调用）")
    public CommonResult<Long> createViewRecord(
            HttpServletRequest request,
            @RequestParam("courseId") Long courseId,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "userName", required = false) String userName,
            @RequestParam(value = "userMobile", required = false) String userMobile) {
        // 从请求中获取IP地址
        String ipAddress = getClientIp(request);
        Long recordId = courseService.createViewRecord(courseId, userId, userName, userMobile, ipAddress);
        return success(recordId);
    }

    @PutMapping("/view-record/update")
    @Operation(summary = "更新课程浏览记录（离开页面时调用）")
    public CommonResult<Boolean> updateViewRecord(
            @RequestParam("recordId") Long recordId,
            @RequestParam("viewSeconds") Integer viewSeconds) {
        courseService.updateViewRecord(recordId, viewSeconds);
        return success(true);
    }

    private AppCourseRespVO convertToRespVO(CourseDO course) {
        if (course == null) {
            return null;
        }
        AppCourseRespVO respVO = new AppCourseRespVO();
        respVO.setId(course.getId());
        respVO.setTitle(course.getTitle());
        respVO.setAuthor(course.getAuthor());
        respVO.setTrainingId(course.getTrainingId());
        respVO.setCourseType(course.getCourseType());
        respVO.setPublishTime(course.getPublishTime());
        respVO.setCoverImage(course.getCoverImage());
        respVO.setAudioFile(course.getAudioFile());
        respVO.setCourseDuration(course.getCourseDuration());
        respVO.setContent(course.getContent());
        respVO.setClickCount(course.getClickCount());
        respVO.setViewCount(course.getViewCount());
        respVO.setStatus(course.getStatus());
        respVO.setSortOrder(course.getSortOrder());
        respVO.setCreateTime(course.getCreateTime());
        respVO.setUpdateTime(course.getUpdateTime());
        respVO.setCourseTagId(course.getCourseTagId());
        respVO.setLectureContentType(course.getLectureContentType());
        respVO.setAttachmentFile(course.getAttachmentFile());
        respVO.setAttachmentName(course.getAttachmentName());

        // 查询学修班名称
        if (course.getTrainingId() != null) {
            TrainingDO training = trainingMapper.selectById(course.getTrainingId());
            if (training != null) {
                respVO.setTrainingName(training.getTitle());
            }
        }

        // 查询课程标签名称
        if (course.getCourseTagId() != null) {
            CourseTagDO tag = courseTagMapper.selectById(course.getCourseTagId());
            if (tag != null) {
                respVO.setCourseTagName(tag.getName());
            }
        }

        return respVO;
    }

    private List<AppCourseRespVO> convertToRespVOList(List<CourseDO> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        // 批量查询学修班名称和课程标签名称，避免 N+1
        java.util.Set<Long> trainingIds = new java.util.HashSet<>();
        java.util.Set<Long> tagIds = new java.util.HashSet<>();
        for (CourseDO course : list) {
            if (course.getTrainingId() != null) {
                trainingIds.add(course.getTrainingId());
            }
            if (course.getCourseTagId() != null) {
                tagIds.add(course.getCourseTagId());
            }
        }
        // 1) 批量查学修班名称
        java.util.Map<Long, String> trainingNameMap = new java.util.HashMap<>();
        if (!trainingIds.isEmpty()) {
            List<TrainingDO> trainings = trainingMapper.selectBatchIds(trainingIds);
            for (TrainingDO training : trainings) {
                trainingNameMap.put(training.getId(), training.getTitle());
            }
        }
        // 2) 批量查课程标签名称
        java.util.Map<Long, String> tagNameMap = new java.util.HashMap<>();
        if (!tagIds.isEmpty()) {
            List<CourseTagDO> tags = courseTagMapper.selectBatchIds(tagIds);
            for (CourseTagDO tag : tags) {
                tagNameMap.put(tag.getId(), tag.getName());
            }
        }

        return list.stream().map(course -> {
            AppCourseRespVO vo = new AppCourseRespVO();
            vo.setId(course.getId());
            vo.setTitle(course.getTitle());
            vo.setAuthor(course.getAuthor());
            vo.setTrainingId(course.getTrainingId());
            vo.setCourseType(course.getCourseType());
            vo.setPublishTime(course.getPublishTime());
            vo.setCoverImage(course.getCoverImage());
            vo.setAudioFile(course.getAudioFile());
            vo.setCourseDuration(course.getCourseDuration());
            vo.setContent(course.getContent());
            vo.setClickCount(course.getClickCount());
            vo.setViewCount(course.getViewCount());
            vo.setStatus(course.getStatus());
            vo.setSortOrder(course.getSortOrder());
            vo.setCreateTime(course.getCreateTime());
            vo.setUpdateTime(course.getUpdateTime());
            vo.setCourseTagId(course.getCourseTagId());
            vo.setLectureContentType(course.getLectureContentType());
            vo.setAttachmentFile(course.getAttachmentFile());
            vo.setAttachmentName(course.getAttachmentName());

            // 从预加载的 Map 中获取学修班名称
            if (course.getTrainingId() != null) {
                vo.setTrainingName(trainingNameMap.get(course.getTrainingId()));
            }
            // 从预加载的 Map 中获取标签名称
            if (course.getCourseTagId() != null) {
                vo.setCourseTagName(tagNameMap.get(course.getCourseTagId()));
            }
            return vo;
        }).collect(Collectors.toList());
    }

    @GetMapping("/my-course-status")
    @Operation(summary = "获取我的课程学习状态（需要登录）")
    @Parameter(name = "trainingId", description = "学修班ID")
    public CommonResult<List<MyCourseStatusRespVO>> getMyCourseStatus(
            @RequestParam(value = "trainingId", required = false) Long trainingId) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        if (userId == null) {
            return success(Collections.emptyList());
        }

        // 1. 查询当前用户所有打卡完成的课程ID
        List<CourseStudyRecordDO> studyRecords = courseStudyRecordMapper.selectList(
                new LambdaQueryWrapper<CourseStudyRecordDO>()
                        .eq(CourseStudyRecordDO::getUserId, userId)
                        .select(CourseStudyRecordDO::getCourseId));
        Set<Long> completedCourseIds = studyRecords.stream()
                .map(CourseStudyRecordDO::getCourseId)
                .collect(Collectors.toSet());

        // 2. 查询当前用户所有浏览记录，按课程ID分组取最近浏览时间
        List<CourseViewRecordDO> viewRecords = courseViewRecordMapper.selectList(
                new LambdaQueryWrapper<CourseViewRecordDO>()
                        .eq(CourseViewRecordDO::getUserId, userId)
                        .select(CourseViewRecordDO::getCourseId, CourseViewRecordDO::getEnterTime)
                        .orderByDesc(CourseViewRecordDO::getEnterTime));
        Map<Long, LocalDateTime> latestViewTimeMap = new HashMap<>();
        for (CourseViewRecordDO record : viewRecords) {
            latestViewTimeMap.putIfAbsent(record.getCourseId(), record.getEnterTime());
        }

        // 3. 查询当前学修班下所有已启用的课程
        com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO pageReqVO =
                new com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO();
        pageReqVO.setPageNo(1);
        pageReqVO.setPageSize(200);
        pageReqVO.setTrainingId(trainingId);
        pageReqVO.setStatus("ENABLE");
        List<CourseDO> courses = courseService.getCoursePage(pageReqVO).getList();

        // 4. 组装每个课程的状态
        List<MyCourseStatusRespVO> result = new ArrayList<>();
        for (CourseDO course : courses) {
            MyCourseStatusRespVO vo = new MyCourseStatusRespVO();
            vo.setCourseId(course.getId());
            if (completedCourseIds.contains(course.getId())) {
                vo.setStatus("COMPLETED");
            } else if (latestViewTimeMap.containsKey(course.getId())) {
                vo.setStatus("IN_PROGRESS");
                vo.setLastViewTime(latestViewTimeMap.get(course.getId()));
            } else {
                vo.setStatus("NOT_STUDIED");
            }
            result.add(vo);
        }
        return success(result);
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 对于通过多个代理的情况，第一个IP为客户端真实IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

}
