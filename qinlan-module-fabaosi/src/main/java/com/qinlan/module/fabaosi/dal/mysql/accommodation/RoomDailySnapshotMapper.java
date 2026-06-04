package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDailySnapshotDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 房间每日快照 Mapper
 */
@Mapper
public interface RoomDailySnapshotMapper extends BaseMapperX<RoomDailySnapshotDO> {

    default List<RoomDailySnapshotDO> selectListByDate(LocalDate date) {
        return selectList(new LambdaQueryWrapperX<RoomDailySnapshotDO>()
                .eq(RoomDailySnapshotDO::getSnapshotDate, date));
    }

    default List<RoomDailySnapshotDO> selectListByDateAndStatus(LocalDate date, String status) {
        return selectList(new LambdaQueryWrapperX<RoomDailySnapshotDO>()
                .eq(RoomDailySnapshotDO::getSnapshotDate, date)
                .eqIfPresent(RoomDailySnapshotDO::getRoomStatus, status));
    }

    default void deleteByDate(LocalDate date) {
        delete(new LambdaQueryWrapperX<RoomDailySnapshotDO>()
                .eq(RoomDailySnapshotDO::getSnapshotDate, date));
    }

}
