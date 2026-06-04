package com.qinlan.module.fabaosi.service.course;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.mysql.course.CourseMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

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
        course.setContent(createReqVO.getContent());
        course.setClickCount(0);
        course.setStatus("ENABLE");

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
        updateObj.setContent(updateReqVO.getContent());

        courseMapper.updateById(updateObj);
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

    private void validateCourseExists(Long id) {
        if (courseMapper.selectById(id) == null) {
            throw exception(COURSE_NOT_EXISTS);
        }
    }

}
