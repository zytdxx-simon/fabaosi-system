package com.qinlan.module.fabaosi.service.course;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionRespVO;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionSaveReqVO;
import com.qinlan.module.fabaosi.controller.app.course.vo.AppCourseRespVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseCollectionDO;

import java.util.List;

/**
 * 课程合集 Service 接口
 *
 * @author fabaosi
 */
public interface CourseCollectionService {

    /**
     * 创建课程合集
     */
    Long createCourseCollection(CourseCollectionSaveReqVO createReqVO);

    /**
     * 更新课程合集
     */
    void updateCourseCollection(CourseCollectionSaveReqVO updateReqVO);

    /**
     * 删除课程合集
     */
    void deleteCourseCollection(Long id);

    /**
     * 获得课程合集详情（含课程ID列表）
     */
    CourseCollectionRespVO getCourseCollectionDetail(Long id);

    /**
     * 获得课程合集
     */
    CourseCollectionDO getCourseCollection(Long id);

    /**
     * 获得课程合集分页
     */
    PageResult<CourseCollectionRespVO> getCourseCollectionPage(CourseCollectionPageReqVO pageReqVO);

    /**
     * 获取合集中的课程ID列表
     */
    List<Long> getCourseIdsByCollectionId(Long collectionId);

    /**
     * 分页获取合集中的课程列表（按合集内排序）
     */
    List<AppCourseRespVO> getCollectionCoursesPage(Long collectionId, int pageNo, int pageSize);

}
