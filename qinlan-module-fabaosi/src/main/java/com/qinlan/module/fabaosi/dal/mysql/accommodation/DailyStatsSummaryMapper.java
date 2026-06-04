package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.DailyStatsSummaryDO;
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

}
