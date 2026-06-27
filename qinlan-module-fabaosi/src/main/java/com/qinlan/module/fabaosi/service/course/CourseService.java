package com.qinlan.module.fabaosi.service.course;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseViewRecordDO;

/**
 * 课程 Service 接口
 *
 * @author fabaosi
 */
public interface CourseService {

    /**
     * 创建课程
     */
    Long createCourse(CourseSaveReqVO createReqVO);

    /**
     * 更新课程
     */
    void updateCourse(CourseSaveReqVO updateReqVO);

    /**
     * 删除课程
     */
    void deleteCourse(Long id);

    /**
     * 获得课程
     */
    CourseDO getCourse(Long id);

    /**
     * 获得课程分页
     */
    PageResult<CourseDO> getCoursePage(CoursePageReqVO pageReqVO);

    /**
     * 更新课程状态
     */
    void updateCourseStatus(Long id, String status);

    /**
     * 增加课程浏览人次
     */
    void incrementViewCount(Long id);

    /**
     * 创建课程浏览记录
     */
    Long createViewRecord(Long courseId, Long userId, String userName, String userMobile, String ipAddress);

    /**
     * 更新课程浏览记录（离开时调用）
     */
    void updateViewRecord(Long recordId, Integer viewSeconds);

    /**
     * 分页查询课程浏览记录
     */
    PageResult<CourseViewRecordDO> getViewRecordPage(Long courseId, PageParam pageParam);

    /**
     * 获取课程的所有浏览记录（用于导出）
     */
    java.util.List<CourseViewRecordDO> getAllViewRecordsByCourseId(Long courseId);
}
