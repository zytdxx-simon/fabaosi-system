package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.CheckinOrderLogDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 入住订单操作流水 Mapper
 */
@Mapper
public interface CheckinOrderLogMapper extends BaseMapperX<CheckinOrderLogDO> {

    default List<CheckinOrderLogDO> selectListByOrderId(Long orderId) {
        return selectList(new LambdaQueryWrapperX<CheckinOrderLogDO>()
                .eq(CheckinOrderLogDO::getOrderId, orderId)
                .orderByDesc(CheckinOrderLogDO::getOperateTime));
    }
}
