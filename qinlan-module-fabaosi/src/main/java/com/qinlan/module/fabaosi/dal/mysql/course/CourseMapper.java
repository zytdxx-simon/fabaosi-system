package com.qinlan.module.fabaosi.dal.mysql.course;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CoursePageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface CourseMapper extends BaseMapperX<CourseDO> {

    default PageResult<CourseDO> selectPage(CoursePageReqVO reqVO) {
        LambdaQueryWrapperX<CourseDO> query = new LambdaQueryWrapperX<CourseDO>()
                .likeIfPresent(CourseDO::getTitle, reqVO.getTitle())
                .eqIfPresent(CourseDO::getTrainingId, reqVO.getTrainingId())
                .eqIfPresent(CourseDO::getCourseType, reqVO.getCourseType())
                .eqIfPresent(CourseDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CourseDO::getCourseTagId, reqVO.getCourseTagId());
        // 管理后台按发布时间倒序，移动端按排序字段正序
        if (reqVO.isOrderByPublishTime()) {
            query.orderByDesc(CourseDO::getPublishTime);
        } else {
            query.orderByAsc(CourseDO::getSortOrder);
        }
        query.orderByDesc(CourseDO::getId);
        return selectPage(reqVO, query);
    }

    default Long selectCountByCourseTagId(Long courseTagId) {
        return selectCount(new LambdaQueryWrapperX<CourseDO>()
                .eq(CourseDO::getCourseTagId, courseTagId));
    }
}
