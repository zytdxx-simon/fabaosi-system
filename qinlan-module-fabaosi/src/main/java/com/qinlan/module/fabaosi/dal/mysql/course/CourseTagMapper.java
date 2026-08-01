package com.qinlan.module.fabaosi.dal.mysql.course;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseTagDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 课程标签 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface CourseTagMapper extends BaseMapperX<CourseTagDO> {

    default List<CourseTagDO> selectListByTrainingId(Long trainingId) {
        return selectList(new LambdaQueryWrapperX<CourseTagDO>()
                .eq(CourseTagDO::getTrainingId, trainingId)
                .orderByAsc(CourseTagDO::getSort)
                .orderByAsc(CourseTagDO::getId));
    }

    default List<CourseTagDO> selectAllOrdered() {
        return selectList(new LambdaQueryWrapperX<CourseTagDO>()
                .orderByAsc(CourseTagDO::getTrainingId)
                .orderByAsc(CourseTagDO::getSort)
                .orderByAsc(CourseTagDO::getId));
    }

}
