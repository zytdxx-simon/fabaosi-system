package com.qinlan.module.fabaosi.dal.mysql.course;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseCollectionCourseDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 课程合集-课程关联 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface CourseCollectionCourseMapper extends BaseMapperX<CourseCollectionCourseDO> {

    default List<CourseCollectionCourseDO> selectListByCollectionId(Long collectionId) {
        return selectList(new LambdaQueryWrapperX<CourseCollectionCourseDO>()
                .eq(CourseCollectionCourseDO::getCollectionId, collectionId)
                .orderByAsc(CourseCollectionCourseDO::getSortOrder));
    }

    default void deleteByCollectionId(Long collectionId) {
        delete(new LambdaQueryWrapperX<CourseCollectionCourseDO>()
                .eq(CourseCollectionCourseDO::getCollectionId, collectionId));
    }

    default List<CourseCollectionCourseDO> selectListByCollectionIds(List<Long> collectionIds) {
        return selectList(new LambdaQueryWrapperX<CourseCollectionCourseDO>()
                .in(CourseCollectionCourseDO::getCollectionId, collectionIds));
    }

}
