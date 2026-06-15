package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDailySnapshotDO;
import org.apache.ibatis.annotations.Insert;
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

    /**
     * 插入或更新快照记录（ON DUPLICATE KEY UPDATE），避免唯一键冲突
     */
    @Insert("INSERT INTO fabaosi_room_daily_snapshot " +
        "(snapshot_date, room_id, room_status, total_beds, occupied_beds, dirty_beds, vacant_beds, reserved_beds, resident_count, " +
        "creator, create_time, updater, update_time, deleted, tenant_id) " +
        "VALUES (#{snapshotDate}, #{roomId}, #{roomStatus}, #{totalBeds}, #{occupiedBeds}, #{dirtyBeds}, #{vacantBeds}, #{reservedBeds}, #{residentCount}, " +
        "#{creator}, #{createTime}, #{updater}, #{updateTime}, 0, #{tenantId}) " +
        "ON DUPLICATE KEY UPDATE " +
        "room_status = VALUES(room_status), total_beds = VALUES(total_beds), occupied_beds = VALUES(occupied_beds), " +
        "dirty_beds = VALUES(dirty_beds), vacant_beds = VALUES(vacant_beds), reserved_beds = VALUES(reserved_beds), " +
        "resident_count = VALUES(resident_count), updater = VALUES(updater), update_time = VALUES(update_time)")
    void upsert(RoomDailySnapshotDO entity);

    /**
     * 查询指定日期的所有记录（包括逻辑删除的）
     * 使用自定义SQL绕过逻辑删除过滤器
     */
    @org.apache.ibatis.annotations.Select("SELECT * FROM fabaosi_room_daily_snapshot WHERE snapshot_date = #{date}")
    @org.apache.ibatis.annotations.ResultType(RoomDailySnapshotDO.class)
    List<RoomDailySnapshotDO> selectListIncludeDeleted(LocalDate date);
    
    /**
     * 物理删除指定日期的所有记录（绕过逻辑删除）
     */
    @org.apache.ibatis.annotations.Delete("DELETE FROM fabaosi_room_daily_snapshot WHERE snapshot_date = #{date}")
    void physicalDeleteByDate(LocalDate date);

}
