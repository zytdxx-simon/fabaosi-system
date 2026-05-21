package com.qinlan.module.fabaosi.dal.mysql.buddhismactivity;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.buddhismactivity.vo.BuddhismActivityPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.buddhismactivity.BuddhismActivityDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 佛事活动 Mapper
 *
 * @author fabaosi
 */
@Mapper
public interface BuddhismActivityMapper extends BaseMapperX<BuddhismActivityDO> {

    default PageResult<BuddhismActivityDO> selectPage(BuddhismActivityPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BuddhismActivityDO>()
                .likeIfPresent(BuddhismActivityDO::getTitle, reqVO.getTitle())
                .eqIfPresent(BuddhismActivityDO::getBuddhismType, reqVO.getBuddhismType())
                .likeIfPresent(BuddhismActivityDO::getAuthor, reqVO.getAuthor())
                .betweenIfPresent(BuddhismActivityDO::getStartTime, reqVO.getStartTime())
                .betweenIfPresent(BuddhismActivityDO::getEndTime, reqVO.getEndTime())
                .orderByDesc(BuddhismActivityDO::getId));
    }

}
