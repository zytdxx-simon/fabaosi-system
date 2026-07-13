package com.qinlan.module.fabaosi.controller.admin.course;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.apilog.core.annotation.ApiAccessLog;
import cn.iocoder.yudao.framework.excel.core.util.ExcelUtils;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseRespVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseSaveReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseStudyRecordRespVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseViewRecordRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.appuser.AppUserDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseStudyRecordDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseTagDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseViewRecordDO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import com.qinlan.module.fabaosi.dal.mysql.appuser.AppUserMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseStudyRecordMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseTagMapper;
import com.qinlan.module.fabaosi.dal.mysql.training.TrainingMapper;
import com.qinlan.module.fabaosi.service.course.CourseService;
import com.qinlan.module.fabaosi.util.AudioDurationUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;
import static cn.iocoder.yudao.framework.apilog.core.enums.OperateTypeEnum.EXPORT;

@Tag(name = "管理后台 - 课程管理")
@RestController
@RequestMapping("/fabaosi/course")
@Validated
@Slf4j
public class CourseController {

    @Resource
    private CourseService courseService;

    @Resource
    private FileService fileService;

    @Resource
    private TrainingMapper trainingMapper;

    @Resource
    private CourseTagMapper courseTagMapper;

    @Resource
    private CourseStudyRecordMapper courseStudyRecordMapper;

    @Resource
    private AppUserMapper appUserMapper;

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

    @GetMapping("/detect-audio-duration")
    @Operation(summary = "检测音频文件时长")
    @Parameter(name = "url", description = "音频文件URL", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    public CommonResult<Integer> detectAudioDuration(@RequestParam("url") String url) {
        // long tStart = System.currentTimeMillis();
        // log.info("[detectAudioDuration] ① 入口, url={}", url);
        
        // 从 URL 中解析 configId 和文件路径
        Long configId = AudioDurationUtils.parseConfigId(url);
        String filePath = AudioDurationUtils.parseFilePath(url);
        // long tParse = System.currentTimeMillis();
        // log.info("[detectAudioDuration] ② 解析完成, configId={}, filePath={}, 耗时={}ms", 
        //     configId, filePath, (tParse - tStart));
        
        if (configId != null && filePath != null) {
            // 本地文件：优先用物理路径直接检测（零拷贝）
            try {
                // long t1 = System.currentTimeMillis();
                String physicalPath = fileService.getFilePath(configId, filePath);
                // long t2 = System.currentTimeMillis();
                // log.info("[detectAudioDuration] ③ getFilePath完成, physicalPath={}, 耗时={}ms", 
                //     physicalPath, (t2 - t1));
                
                if (physicalPath != null) {
                    int duration = AudioDurationUtils.detectDurationByPath(physicalPath);
                    // long t3 = System.currentTimeMillis();
                    // log.info("[detectAudioDuration] ④ detectDurationByPath完成, duration={}, 耗时={}ms, 总耗时={}ms", 
                    //     duration, (t3 - t2), (t3 - tStart));
                    return success(duration);
                } else {
                    // 非本地存储，降级为读取内容方式
                    // log.info("[detectAudioDuration] ③' 非本地存储，降级为内容读取模式");
                    // long t2b = System.currentTimeMillis();
                    byte[] content = fileService.getFileContent(configId, filePath);
                    // long t3b = System.currentTimeMillis();
                    // log.info("[detectAudioDuration] ④' getFileContent完成, 大小={}字节, 耗时={}ms", 
                    //     content.length, (t3b - t2b));
                    String ext = AudioDurationUtils.getFileExtension(url);
                    int duration = AudioDurationUtils.detectDurationSeconds(content, ext);
                    // long t4b = System.currentTimeMillis();
                    // log.info("[detectAudioDuration] ⑤' detectDurationSeconds完成, duration={}, 耗时={}ms, 总耗时={}ms", 
                    //     duration, (t4b - t3b), (t4b - tStart));
                    return success(duration);
                }
            } catch (Exception e) {
                log.error("[detectAudioDuration] 本地文件检测失败, url={}", url, e);
                return success(0);
            }
        } else if (url.startsWith("http://") || url.startsWith("https://")) {
            // 外部 URL：后端下载后再检测
            // log.info("[detectAudioDuration] ③ 外部URL，开始下载检测");
            // long t2 = System.currentTimeMillis();
            int duration = AudioDurationUtils.detectDurationFromUrl(url);
            // long t3 = System.currentTimeMillis();
            // log.info("[detectAudioDuration] ④ 外部URL检测完成, duration={}, 耗时={}ms, 总耗时={}ms", 
            //     duration, (t3 - t2), (t3 - tStart));
            return success(duration);
        }
        // log.info("[detectAudioDuration] 未匹配任何模式, 返回0, 总耗时={}ms", (System.currentTimeMillis() - tStart));
        return success(0);
    }

    @DeleteMapping("/delete-audio-file")
    @Operation(summary = "删除课程音频文件")
    @Parameter(name = "url", description = "音频文件URL", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:update')")
    public CommonResult<Boolean> deleteAudioFile(@RequestParam("url") String url) {
        // 从 URL 中解析 configId 和文件路径
        Long configId = AudioDurationUtils.parseConfigId(url);
        String filePath = AudioDurationUtils.parseFilePath(url);
        if (configId != null && filePath != null) {
            try {
                fileService.deleteFileByConfigIdAndPath(configId, filePath);
                return success(true);
            } catch (Exception e) {
                log.error("[deleteAudioFile] 删除音频文件失败, url={}", url, e);
                return success(false);
            }
        }
        // 外部URL无法删除
        return success(false);
    }

    @GetMapping("/study-records")
    @Operation(summary = "查询课程的学习心得列表（不分页）")
    @Parameter(name = "courseId", description = "课程编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    public CommonResult<List<CourseStudyRecordRespVO>> getStudyRecords(@RequestParam("courseId") Long courseId) {
        // 查询该课程的所有学习记录
        List<CourseStudyRecordDO> records = courseStudyRecordMapper.selectList(
                CourseStudyRecordDO::getCourseId, courseId);

        if (records.isEmpty()) {
            return success(Collections.emptyList());
        }

        // 批量查询用户信息
        List<Long> userIds = records.stream()
                .map(CourseStudyRecordDO::getUserId)
                .distinct()
                .collect(Collectors.toList());
        List<AppUserDO> users = appUserMapper.selectBatchIds(userIds);
        Map<Long, AppUserDO> userMap = users.stream()
                .collect(Collectors.toMap(AppUserDO::getId, u -> u));

        // 组装响应
        List<CourseStudyRecordRespVO> result = records.stream()
                .map(record -> {
                    CourseStudyRecordRespVO vo = new CourseStudyRecordRespVO();
                    vo.setId(record.getId());
                    vo.setCourseId(record.getCourseId());
                    vo.setUserId(record.getUserId());
                    vo.setStudyTime(record.getStudyTime());
                    vo.setStudyNotes(record.getStudyNotes());
                    vo.setCreateTime(record.getCreateTime());

                    AppUserDO user = userMap.get(record.getUserId());
                    if (user != null) {
                        vo.setUserName(user.getName());
                        vo.setUserMobile(user.getMobile());
                    }
                    return vo;
                })
                .sorted(Comparator.comparing(CourseStudyRecordRespVO::getCreateTime).reversed())
                .collect(Collectors.toList());

        return success(result);
    }

    @GetMapping("/study-records/page")
    @Operation(summary = "查询课程的学习心得列表（分页）")
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    public CommonResult<PageResult<CourseStudyRecordRespVO>> getStudyRecordsPage(
            @RequestParam("courseId") Long courseId,
            @RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        // 查询该课程的所有学习记录
        List<CourseStudyRecordDO> records = courseStudyRecordMapper.selectList(
                CourseStudyRecordDO::getCourseId, courseId);

        if (records.isEmpty()) {
            return success(new PageResult<>(Collections.emptyList(), 0L));
        }

        // 批量查询用户信息
        List<Long> userIds = records.stream()
                .map(CourseStudyRecordDO::getUserId)
                .distinct()
                .collect(Collectors.toList());
        List<AppUserDO> users = appUserMapper.selectBatchIds(userIds);
        Map<Long, AppUserDO> userMap = users.stream()
                .collect(Collectors.toMap(AppUserDO::getId, u -> u));

        // 组装响应并按时间倒序
        List<CourseStudyRecordRespVO> allRecords = records.stream()
                .map(record -> {
                    CourseStudyRecordRespVO vo = new CourseStudyRecordRespVO();
                    vo.setId(record.getId());
                    vo.setCourseId(record.getCourseId());
                    vo.setUserId(record.getUserId());
                    vo.setStudyTime(record.getStudyTime());
                    vo.setStudyNotes(record.getStudyNotes());
                    vo.setCreateTime(record.getCreateTime());

                    AppUserDO user = userMap.get(record.getUserId());
                    if (user != null) {
                        vo.setUserName(user.getName());
                        vo.setUserMobile(user.getMobile());
                    }
                    return vo;
                })
                .sorted(Comparator.comparing(CourseStudyRecordRespVO::getCreateTime).reversed())
                .collect(Collectors.toList());

        // 手动分页
        long total = allRecords.size();
        int fromIndex = (pageNo - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, allRecords.size());
        List<CourseStudyRecordRespVO> pageList = fromIndex < total
                ? allRecords.subList(fromIndex, toIndex)
                : Collections.emptyList();

        return success(new PageResult<>(pageList, total));
    }

    @GetMapping("/study-records/export")
    @Operation(summary = "导出课程学习心得")
    @Parameter(name = "courseId", description = "课程编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportStudyRecords(@RequestParam("courseId") Long courseId,
                                    HttpServletResponse response) throws IOException {
        List<CourseStudyRecordRespVO> records = getStudyRecords(courseId).getData();
        ExcelUtils.write(response, "学习心得.xls", "数据", CourseStudyRecordRespVO.class, records);
    }

    @GetMapping("/view-records/page")
    @Operation(summary = "分页查询课程浏览记录")
    @Parameter(name = "courseId", description = "课程编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    public CommonResult<PageResult<CourseViewRecordRespVO>> getViewRecordPage(
            @RequestParam("courseId") Long courseId,
            @Valid PageParam pageParam) {
        PageResult<CourseViewRecordDO> pageResult = courseService.getViewRecordPage(courseId, pageParam);
        PageResult<CourseViewRecordRespVO> respPageResult = new PageResult<>();
        respPageResult.setTotal(pageResult.getTotal());
        respPageResult.setList(pageResult.getList().stream().map(this::convertToViewRecordRespVO).collect(java.util.stream.Collectors.toList()));
        return success(respPageResult);
    }

    @GetMapping("/view-records/export")
    @Operation(summary = "导出课程浏览记录")
    @Parameter(name = "courseId", description = "课程编号", required = true)
    @PreAuthorize("@ss.hasPermission('fabaosi:course:query')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportViewRecords(@RequestParam("courseId") Long courseId,
                                   HttpServletResponse response) throws IOException {
        // 查询所有浏览记录（不分页）
        List<CourseViewRecordDO> allRecords = courseService.getAllViewRecordsByCourseId(courseId);
        List<CourseViewRecordRespVO> records = allRecords.stream()
                .map(this::convertToViewRecordRespVO)
                .collect(Collectors.toList());
        ExcelUtils.write(response, "浏览记录.xls", "数据", CourseViewRecordRespVO.class, records);
    }

    private CourseViewRecordRespVO convertToViewRecordRespVO(CourseViewRecordDO record) {
        if (record == null) {
            return null;
        }
        CourseViewRecordRespVO respVO = new CourseViewRecordRespVO();
        respVO.setId(record.getId());
        respVO.setCourseId(record.getCourseId());
        respVO.setUserId(record.getUserId());
        respVO.setUserName(record.getUserName());
        respVO.setUserMobile(record.getUserMobile());
        respVO.setIpAddress(record.getIpAddress());
        respVO.setEnterTime(record.getEnterTime());
        respVO.setLeaveTime(record.getLeaveTime());
        respVO.setViewSeconds(record.getViewSeconds());
        return respVO;
    }

    private CourseRespVO convertToRespVO(CourseDO course) {
        CourseRespVO respVO = new CourseRespVO();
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
        respVO.setCourseTagId(course.getCourseTagId());
        respVO.setCreateTime(course.getCreateTime());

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

    private List<CourseRespVO> convertToRespVOList(List<CourseDO> list) {
        if (list == null || list.isEmpty()) {
            return java.util.Collections.emptyList();
        }

        // 批量查询学修班信息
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

        // 批量查询课程标签信息
        List<Long> tagIds = list.stream()
                .map(CourseDO::getCourseTagId)
                .filter(id -> id != null)
                .distinct()
                .collect(Collectors.toList());

        Map<Long, String> tagNameMap = new HashMap<>();
        if (!tagIds.isEmpty()) {
            List<CourseTagDO> tags = courseTagMapper.selectBatchIds(tagIds);
            tagNameMap = tags.stream()
                    .collect(Collectors.toMap(CourseTagDO::getId, CourseTagDO::getName));
        }

        final Map<Long, String> finalTrainingNameMap = trainingNameMap;
        final Map<Long, String> finalTagNameMap = tagNameMap;
        return list.stream()
                .map(course -> {
                    CourseRespVO respVO = convertToRespVO(course);
                    if (course.getTrainingId() != null && finalTrainingNameMap.containsKey(course.getTrainingId())) {
                        respVO.setTrainingName(finalTrainingNameMap.get(course.getTrainingId()));
                    }
                    if (course.getCourseTagId() != null && finalTagNameMap.containsKey(course.getCourseTagId())) {
                        respVO.setCourseTagName(finalTagNameMap.get(course.getCourseTagId()));
                    }
                    return respVO;
                })
                .collect(Collectors.toList());
    }

}
