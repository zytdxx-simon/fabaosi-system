package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.checkin.CheckinOrderPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.CheckinOrderDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 入住订单 Mapper
 */
@Mapper
public interface CheckinOrderMapper extends BaseMapperX<CheckinOrderDO> {

    default PageResult<CheckinOrderDO> selectPage(CheckinOrderPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<CheckinOrderDO>()
                .eqIfPresent(CheckinOrderDO::getStatus, reqVO.getStatus())
                .eqIfPresent(CheckinOrderDO::getBuildingId, reqVO.getBuildingId())
                .eqIfPresent(CheckinOrderDO::getRoomTypeId, reqVO.getRoomTypeId())
                .likeIfPresent(CheckinOrderDO::getResidentName, reqVO.getResidentName())
                .likeIfPresent(CheckinOrderDO::getBedDesc, reqVO.getBedDescKeyword())
                .betweenIfPresent(CheckinOrderDO::getCheckInDate, reqVO.getCheckInDate())
                .betweenIfPresent(CheckinOrderDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(CheckinOrderDO::getCreateTime)
                .orderByDesc(CheckinOrderDO::getId));
    }
}
