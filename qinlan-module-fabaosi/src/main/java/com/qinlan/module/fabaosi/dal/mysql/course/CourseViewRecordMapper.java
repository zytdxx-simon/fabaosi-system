package com.qinlan.module.fabaosi.dal.mysql.course;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.course.CourseViewRecordDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 课程浏览记录 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface CourseViewRecordMapper extends BaseMapperX<CourseViewRecordDO> {

    default PageResult<CourseViewRecordDO> selectPageByCourseId(Long courseId, PageParam pageParam) {
        return selectPage(pageParam, new LambdaQueryWrapperX<CourseViewRecordDO>()
                .eq(CourseViewRecordDO::getCourseId, courseId)
                .orderByDesc(CourseViewRecordDO::getEnterTime));
    }

    default List<CourseViewRecordDO> selectListByCourseId(Long courseId) {
        return selectList(new LambdaQueryWrapperX<CourseViewRecordDO>()
                .eq(CourseViewRecordDO::getCourseId, courseId)
                .orderByDesc(CourseViewRecordDO::getEnterTime));
    }

}
