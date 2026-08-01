package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.DailyStatsSummaryDO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

/**
 * 每日统计汇总 Mapper
 */
@Mapper
public interface DailyStatsSummaryMapper extends BaseMapperX<DailyStatsSummaryDO> {

    default DailyStatsSummaryDO selectByDate(LocalDate date) {
        return selectOne(new LambdaQueryWrapperX<DailyStatsSummaryDO>()
                .eq(DailyStatsSummaryDO::getStatsDate, date));
    }

    default List<DailyStatsSummaryDO> selectListByDateRange(LocalDate startDate, LocalDate endDate) {
        return selectList(new LambdaQueryWrapperX<DailyStatsSummaryDO>()
                .ge(DailyStatsSummaryDO::getStatsDate, startDate)
                .le(DailyStatsSummaryDO::getStatsDate, endDate)
                .orderByAsc(DailyStatsSummaryDO::getStatsDate));
    }

    default void deleteByDate(LocalDate date) {
        delete(new LambdaQueryWrapperX<DailyStatsSummaryDO>()
                .eq(DailyStatsSummaryDO::getStatsDate, date));
    }

    /**
     * 插入或更新汇总记录（ON DUPLICATE KEY UPDATE），避免唯一键冲突
     */
    @Insert("INSERT INTO fabaosi_daily_stats_summary " +
        "(stats_date, total_rooms, occupied_rooms, dirty_rooms, vacant_rooms, reserved_rooms, " +
        "total_beds, occupied_beds, dirty_beds, vacant_beds, reserved_beds, " +
        "total_people, male_monk_count, female_monk_count, male_laity_count, female_laity_count, " +
        "creator, create_time, updater, update_time, deleted, tenant_id) " +
        "VALUES (#{statsDate}, #{totalRooms}, #{occupiedRooms}, #{dirtyRooms}, #{vacantRooms}, #{reservedRooms}, " +
        "#{totalBeds}, #{occupiedBeds}, #{dirtyBeds}, #{vacantBeds}, #{reservedBeds}, " +
        "#{totalPeople}, #{maleMonkCount}, #{femaleMonkCount}, #{maleLaityCount}, #{femaleLaityCount}, " +
        "#{creator}, #{createTime}, #{updater}, #{updateTime}, 0, #{tenantId}) " +
        "ON DUPLICATE KEY UPDATE " +
        "total_rooms = VALUES(total_rooms), occupied_rooms = VALUES(occupied_rooms), " +
        "dirty_rooms = VALUES(dirty_rooms), vacant_rooms = VALUES(vacant_rooms), reserved_rooms = VALUES(reserved_rooms), " +
        "total_beds = VALUES(total_beds), occupied_beds = VALUES(occupied_beds), " +
        "dirty_beds = VALUES(dirty_beds), vacant_beds = VALUES(vacant_beds), reserved_beds = VALUES(reserved_beds), " +
        "total_people = VALUES(total_people), male_monk_count = VALUES(male_monk_count), " +
        "female_monk_count = VALUES(female_monk_count), male_laity_count = VALUES(male_laity_count), " +
        "female_laity_count = VALUES(female_laity_count), updater = VALUES(updater), update_time = VALUES(update_time)")
    void upsert(DailyStatsSummaryDO entity);

}
