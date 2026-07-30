package com.qinlan.module.fabaosi.dal.mysql.course;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.course.vo.CourseCollectionPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseCollectionDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 课程合集 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface CourseCollectionMapper extends BaseMapperX<CourseCollectionDO> {

    default PageResult<CourseCollectionDO> selectPage(CourseCollectionPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CourseCollectionDO>()
                .likeIfPresent(CourseCollectionDO::getName, reqVO.getName())
                .eqIfPresent(CourseCollectionDO::getTrainingId, reqVO.getTrainingId())
                .eqIfPresent(CourseCollectionDO::getCourseTagId, reqVO.getCourseTagId())
                .orderByDesc(CourseCollectionDO::getId));
    }

}
