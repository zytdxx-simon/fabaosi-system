package com.qinlan.module.fabaosi.service.course;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseViewRecordDO;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseMapper;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseViewRecordMapper;
import com.qinlan.module.fabaosi.util.AudioDurationUtils;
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
@Service
@Validated
public class CourseServiceImpl implements CourseService {

    @Resource
    private CourseMapper courseMapper;

    @Resource
    private CourseViewRecordMapper courseViewRecordMapper;

    @Override
    public Long createCourse(CourseSaveReqVO createReqVO) {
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

        courseMapper.insert(course);
        return course.getId();
    }

    @Override
    public void updateCourse(CourseSaveReqVO updateReqVO) {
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

        courseMapper.updateById(updateObj);
    }

    /**
     * 解析课程时长：音频类型课程自动通过 ffprobe 检测时长
     */
    private Integer resolveCourseDuration(CourseSaveReqVO reqVO) {
        // 音频类型且有音频文件 → 后端自动检测时长
        if ("AUDIO".equals(reqVO.getCourseType()) && reqVO.getAudioFile() != null && !reqVO.getAudioFile().isEmpty()) {
            int detected = AudioDurationUtils.detectDurationSeconds(reqVO.getAudioFile());
            if (detected > 0) {
                return detected;
            }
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
