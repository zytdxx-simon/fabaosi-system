package com.qinlan.module.fabaosi.service.course;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.infra.service.file.FileService;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseViewRecordDO;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseViewRecordMapper;
import com.qinlan.module.fabaosi.util.AudioDurationUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;

import javax.annotation.Resource;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.COURSE_NOT_EXISTS;

/**
 * 课程 Service 实现类
 *
 * @author fabaosi
 */
@Slf4j
@Service
@Validated
public class CourseServiceImpl implements CourseService {

    @Resource
    private CourseMapper courseMapper;

    @Resource
    private CourseViewRecordMapper courseViewRecordMapper;

    @Resource
    private FileService fileService;

    @Override
    public Long createCourse(CourseSaveReqVO createReqVO) {
        log.info("[createCourse] 创建课程: title={}, trainingId={}, courseType={}, publishTime={}, sortOrder={}, lectureContentType={}, attachmentFile={}, attachmentName={}", 
            createReqVO.getTitle(), createReqVO.getTrainingId(), createReqVO.getCourseType(), 
            createReqVO.getPublishTime(), createReqVO.getSortOrder(),
            createReqVO.getLectureContentType(), createReqVO.getAttachmentFile(), createReqVO.getAttachmentName());
        CourseDO course = new CourseDO();
        course.setTitle(createReqVO.getTitle());
        course.setAuthor(createReqVO.getAuthor());
        course.setTrainingId(createReqVO.getTrainingId());
        course.setCourseType(createReqVO.getCourseType());
        course.setPublishTime(createReqVO.getPublishTime());
        course.setCoverImage(createReqVO.getCoverImage());
        course.setAudioFile(createReqVO.getAudioFile());
        course.setCourseDuration(resolveCourseDuration(createReqVO));
        course.setContent(createReqVO.getContent());
        course.setClickCount(0);
        course.setViewCount(0);
        course.setStatus("ENABLE");
        course.setSortOrder(createReqVO.getSortOrder() != null ? createReqVO.getSortOrder() : 0);
        course.setCourseTagId(createReqVO.getCourseTagId());
        course.setLectureContentType(createReqVO.getLectureContentType());
        course.setAttachmentFile(createReqVO.getAttachmentFile());
        course.setAttachmentName(createReqVO.getAttachmentName());

        courseMapper.insert(course);
        log.info("[createCourse] 课程创建成功: id={}, title={}, trainingId={}, status={}", 
            course.getId(), course.getTitle(), course.getTrainingId(), course.getStatus());
        return course.getId();
    }

    @Override
    public void updateCourse(CourseSaveReqVO updateReqVO) {
        log.info("[updateCourse] 更新课程: id={}, courseType={}, lectureContentType={}, attachmentFile={}, attachmentName={}", 
            updateReqVO.getId(), updateReqVO.getCourseType(), 
            updateReqVO.getLectureContentType(), updateReqVO.getAttachmentFile(), updateReqVO.getAttachmentName());
        validateCourseExists(updateReqVO.getId());

        CourseDO updateObj = new CourseDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setTitle(updateReqVO.getTitle());
        updateObj.setAuthor(updateReqVO.getAuthor());
        updateObj.setTrainingId(updateReqVO.getTrainingId());
        updateObj.setCourseType(updateReqVO.getCourseType());
        updateObj.setPublishTime(updateReqVO.getPublishTime());
        updateObj.setCoverImage(updateReqVO.getCoverImage());
        updateObj.setAudioFile(updateReqVO.getAudioFile());
        updateObj.setCourseDuration(resolveCourseDuration(updateReqVO));
        updateObj.setContent(updateReqVO.getContent());
        updateObj.setSortOrder(updateReqVO.getSortOrder());
        updateObj.setCourseTagId(updateReqVO.getCourseTagId());
        updateObj.setLectureContentType(updateReqVO.getLectureContentType());
        updateObj.setAttachmentFile(updateReqVO.getAttachmentFile());
        updateObj.setAttachmentName(updateReqVO.getAttachmentName());

        courseMapper.updateById(updateObj);
    }

    /**
     * 解析课程时长：音频类型课程自动通过 ffprobe 检测时长
     */
    private Integer resolveCourseDuration(CourseSaveReqVO reqVO) {
        log.info("[resolveCourseDuration] 入口参数: courseType={}, audioFile={}, courseDuration={}", 
            reqVO.getCourseType(), reqVO.getAudioFile(), reqVO.getCourseDuration());
            
        // 音频类型且有音频文件 → 后端自动检测时长（大小写不敏感）
        String courseType = reqVO.getCourseType();
        boolean isAudio = courseType != null && courseType.toUpperCase().equals("AUDIO");
            
        if (isAudio && reqVO.getAudioFile() != null && !reqVO.getAudioFile().isEmpty()) {
            try {
                String audioUrl = reqVO.getAudioFile();
                Long configId = AudioDurationUtils.parseConfigId(audioUrl);
                String filePath = AudioDurationUtils.parseFilePath(audioUrl);
                log.info("[resolveCourseDuration] 解析结果: configId={}, filePath={}", configId, filePath);
                
                if (configId != null && filePath != null) {
                    // 优先尝试：获取物理路径，直接传给 ffprobe（零拷贝，毫秒级）
                    long t0 = System.currentTimeMillis();
                    String physicalPath = fileService.getFilePath(configId, filePath);
                    if (physicalPath != null) {
                        log.info("[resolveCourseDuration] 本地文件路径: {}", physicalPath);
                        int detected = AudioDurationUtils.detectDurationByPath(physicalPath);
                        long t1 = System.currentTimeMillis();
                        log.info("[resolveCourseDuration] 路径模式检测完成: {} 秒, 耗时: {}ms", detected, (t1 - t0));
                        if (detected > 0) {
                            return detected;
                        }
                    } else {
                        // 非本地存储，降级为读取内容方式
                        log.info("[resolveCourseDuration] 非本地存储，降级为内容读取模式");
                        byte[] content = fileService.getFileContent(configId, filePath);
                        long t1 = System.currentTimeMillis();
                        log.info("[resolveCourseDuration] 文件读取完成, 大小: {} 字节, 耗时: {}ms", content.length, (t1 - t0));
                        String ext = AudioDurationUtils.getFileExtension(audioUrl);
                        int detected = AudioDurationUtils.detectDurationSeconds(content, ext);
                        long t2 = System.currentTimeMillis();
                        log.info("[resolveCourseDuration] 内容模式检测完成: {} 秒, 耗时: {}ms", detected, (t2 - t1));
                        if (detected > 0) {
                            return detected;
                        }
                    }
                } else {
                    // 外部 URL：通过 HTTP 下载检测
                    log.info("[resolveCourseDuration] 外部 URL，开始下载检测");
                    int detected = AudioDurationUtils.detectDurationFromUrl(audioUrl);
                    log.info("[resolveCourseDuration] 外部 URL 检测完成: {} 秒", detected);
                    if (detected > 0) {
                        return detected;
                    }
                }
            } catch (Exception e) {
                log.error("[resolveCourseDuration] 检测音频时长异常", e);
            }
        } else {
            log.info("[resolveCourseDuration] 不满足检测条件，使用前端传入值: {}", reqVO.getCourseDuration());
        }
        // 其他情况使用前端传入的值
        return reqVO.getCourseDuration();
    }

    @Override
    public void deleteCourse(Long id) {
        validateCourseExists(id);
        courseMapper.deleteById(id);
    }

    @Override
    public CourseDO getCourse(Long id) {
        return courseMapper.selectById(id);
    }

    @Override
    public PageResult<CourseDO> getCoursePage(CoursePageReqVO pageReqVO) {
        return courseMapper.selectPage(pageReqVO);
    }

    @Override
    public void updateCourseStatus(Long id, String status) {
        validateCourseExists(id);
        CourseDO updateObj = new CourseDO();
        updateObj.setId(id);
        updateObj.setStatus(status);
        courseMapper.updateById(updateObj);
    }

    @Override
    public void incrementViewCount(Long id) {
        // 查询当前课程
        CourseDO course = courseMapper.selectById(id);
        if (course == null) {
            return;
        }
        // 增加浏览人次
        CourseDO updateObj = new CourseDO();
        updateObj.setId(id);
        updateObj.setViewCount(course.getViewCount() == null ? 1 : course.getViewCount() + 1);
        courseMapper.updateById(updateObj);
    }

    private void validateCourseExists(Long id) {
        if (courseMapper.selectById(id) == null) {
            throw exception(COURSE_NOT_EXISTS);
        }
    }

    @Override
    public Long createViewRecord(Long courseId, Long userId, String userName, String userMobile, String ipAddress) {
        CourseViewRecordDO record = CourseViewRecordDO.builder()
                .courseId(courseId)
                .userId(userId)
                .userName(userName)
                .userMobile(userMobile)
                .ipAddress(ipAddress)
                .enterTime(LocalDateTime.now())
                .viewSeconds(0)
                .build();
        courseViewRecordMapper.insert(record);
        return record.getId();
    }

    @Override
    public void updateViewRecord(Long recordId, Integer viewSeconds) {
        CourseViewRecordDO record = courseViewRecordMapper.selectById(recordId);
        if (record == null) {
            return;
        }
        CourseViewRecordDO updateObj = new CourseViewRecordDO();
        updateObj.setId(recordId);
        updateObj.setLeaveTime(LocalDateTime.now());
        updateObj.setViewSeconds(viewSeconds);
        courseViewRecordMapper.updateById(updateObj);
    }

    @Override
    public PageResult<CourseViewRecordDO> getViewRecordPage(Long courseId, PageParam pageParam) {
        return courseViewRecordMapper.selectPageByCourseId(courseId, pageParam);
    }

    @Override
    public java.util.List<CourseViewRecordDO> getAllViewRecordsByCourseId(Long courseId) {
        return courseViewRecordMapper.selectListByCourseId(courseId);
    }

}
