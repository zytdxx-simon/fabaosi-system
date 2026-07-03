package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 床位占用记录 Mapper
 */
@Mapper
public interface BedOccupancyMapper extends BaseMapperX<BedOccupancyDO> {

    default PageResult<BedOccupancyDO> selectPage(BedOccupancyPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BedOccupancyDO>()
                .eqIfPresent(BedOccupancyDO::getBedId, reqVO.getBedId())
                .eqIfPresent(BedOccupancyDO::getResidentId, reqVO.getResidentId())
                .eqIfPresent(BedOccupancyDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BedOccupancyDO::getCheckInTime, reqVO.getCheckInTime())
                .betweenIfPresent(BedOccupancyDO::getCheckOutTime, reqVO.getCheckOutTime())
                .orderByDesc(BedOccupancyDO::getCheckInTime)
                .orderByDesc(BedOccupancyDO::getId));
    }

    default PageResult<BedOccupancyDO> selectPageByResidentIds(BedOccupancyPageReqVO reqVO, java.util.Set<Long> residentIds) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BedOccupancyDO>()
                .eqIfPresent(BedOccupancyDO::getBedId, reqVO.getBedId())
                .in(BedOccupancyDO::getResidentId, residentIds)
                .eqIfPresent(BedOccupancyDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(BedOccupancyDO::getCheckInTime, reqVO.getCheckInTime())
                .betweenIfPresent(BedOccupancyDO::getCheckOutTime, reqVO.getCheckOutTime())
                .orderByDesc(BedOccupancyDO::getCheckInTime)
                .orderByDesc(BedOccupancyDO::getId));
    }

    default List<BedOccupancyDO> selectListByBedId(Long bedId) {
        return selectList(new LambdaQueryWrapperX<BedOccupancyDO>()
                .eqIfPresent(BedOccupancyDO::getBedId, bedId)
                .orderByDesc(BedOccupancyDO::getCheckInTime)
                .orderByDesc(BedOccupancyDO::getId));
    }

    default BedOccupancyDO selectActiveByBedId(Long bedId) {
        List<BedOccupancyDO> list = selectList(new LambdaQueryWrapperX<BedOccupancyDO>()
                .eq(BedOccupancyDO::getBedId, bedId)
                .eq(BedOccupancyDO::getStatus, 0)
                .orderByDesc(BedOccupancyDO::getCheckInTime)
                .orderByDesc(BedOccupancyDO::getId)
                .last("LIMIT 1"));
        return list.isEmpty() ? null : list.get(0);
    }

    default Long selectActiveCountByResidentId(Long residentId) {
        return selectCount(new LambdaQueryWrapperX<BedOccupancyDO>()
                .eq(BedOccupancyDO::getResidentId, residentId)
                .eq(BedOccupancyDO::getStatus, 0));
    }

    default void updateActiveToCheckedOut(Long bedId, LocalDateTime checkOutTime, String remark) {
        // 查询所有活跃或暂离记录（可能存在多条异常数据）
        List<BedOccupancyDO> activeList = selectList(new LambdaQueryWrapperX<BedOccupancyDO>()
                .eq(BedOccupancyDO::getBedId, bedId)
                .in(BedOccupancyDO::getStatus, 0, 2)); // 0=在住, 2=暂离
        
        if (activeList.isEmpty()) {
            return;
        }
        
        // 如果有多条记录，全部标记为退房（修复脏数据）
        for (BedOccupancyDO active : activeList) {
            BedOccupancyDO updateObj = new BedOccupancyDO();
            updateObj.setId(active.getId());
            updateObj.setCheckOutTime(checkOutTime);
            updateObj.setStatus(1);
            if (remark != null) {
                updateObj.setRemark(remark);
            }
            updateById(updateObj);
        }
    }

}
