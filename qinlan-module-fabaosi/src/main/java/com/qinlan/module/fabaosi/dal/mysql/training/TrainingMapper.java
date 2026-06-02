package com.qinlan.module.fabaosi.dal.mysql.training;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.training.vo.TrainingPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.training.TrainingDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 培训课程 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface TrainingMapper extends BaseMapperX<TrainingDO> {

    default PageResult<TrainingDO> selectPage(TrainingPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<TrainingDO>()
                .likeIfPresent(TrainingDO::getTitle, reqVO.getTitle())
                .eqIfPresent(TrainingDO::getLevel, reqVO.getLevel())
                .eqIfPresent(TrainingDO::getStatus, reqVO.getStatus())
                .orderByAsc(TrainingDO::getSort)
                .orderByDesc(TrainingDO::getId));
    }
}
