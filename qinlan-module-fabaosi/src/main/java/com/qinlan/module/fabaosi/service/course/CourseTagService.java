package com.qinlan.module.fabaosi.service.course;

import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseTagRespVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseTagSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseTagDO;

import java.util.List;

/**
 * 课程标签 Service 接口
 *
 * @author fabaosi
 */
public interface CourseTagService {

    /**
     * 创建课程标签
     */
    Long createCourseTag(CourseTagSaveReqVO createReqVO);

    /**
     * 更新课程标签
     */
    void updateCourseTag(CourseTagSaveReqVO updateReqVO);

    /**
     * 删除课程标签
     */
    void deleteCourseTag(Long id);

    /**
     * 获得课程标签
     */
    CourseTagDO getCourseTag(Long id);

    /**
     * 按学修班ID获取标签列表
     */
    List<CourseTagDO> getCourseTagListByTrainingId(Long trainingId);

    /**
     * 获取所有学修班的课程标签（含学修班名称），优先从 Redis 缓存读取
     */
    List<CourseTagRespVO> getAllCourseTagsWithTrainingName();

}
