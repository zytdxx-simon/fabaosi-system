package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room.RoomPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 房间 Mapper
 */
@Mapper
public interface RoomMapper extends BaseMapperX<RoomDO> {

    default PageResult<RoomDO> selectPage(RoomPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RoomDO>()
                .eqIfPresent(RoomDO::getUnitId, reqVO.getUnitId())
                .likeIfPresent(RoomDO::getRoomNo, reqVO.getRoomNo())
                .orderByAsc(RoomDO::getSort)
                .orderByDesc(RoomDO::getId));
    }

    default List<RoomDO> selectListByUnitId(Long unitId) {
        return selectList(new LambdaQueryWrapperX<RoomDO>()
                .eqIfPresent(RoomDO::getUnitId, unitId)
                .orderByAsc(RoomDO::getSort)
                .orderByDesc(RoomDO::getId));
    }

    default List<RoomDO> selectListByUnitIds(Collection<Long> unitIds) {
        return selectList(new LambdaQueryWrapperX<RoomDO>()
                .inIfPresent(RoomDO::getUnitId, unitIds)
                .orderByAsc(RoomDO::getSort)
                .orderByDesc(RoomDO::getId));
    }

    default Long selectCountByUnitId(Long unitId) {
        return selectCount(RoomDO::getUnitId, unitId);
    }

}
