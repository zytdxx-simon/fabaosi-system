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
        return selectPage(reqVO, new LambdaQueryWrapperX<CourseDO>()
                .likeIfPresent(CourseDO::getTitle, reqVO.getTitle())
                .eqIfPresent(CourseDO::getTrainingId, reqVO.getTrainingId())
                .eqIfPresent(CourseDO::getCourseType, reqVO.getCourseType())
                .eqIfPresent(CourseDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CourseDO::getCourseTagId, reqVO.getCourseTagId())
                .orderByAsc(CourseDO::getSortOrder)
                .orderByDesc(CourseDO::getId));
    }

    default Long selectCountByCourseTagId(Long courseTagId) {
        return selectCount(new LambdaQueryWrapperX<CourseDO>()
                .eq(CourseDO::getCourseTagId, courseTagId));
    }
}
