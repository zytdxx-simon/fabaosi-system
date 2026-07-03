package com.qinlan.module.fabaosi.service.accommodation.occupancy;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 床位占用记录 Service
 */
public interface BedOccupancyService {

    Long createBedOccupancy(@Valid BedOccupancySaveReqVO reqVO);

    void updateBedOccupancy(@Valid BedOccupancySaveReqVO reqVO);

    void deleteBedOccupancy(Long id);

    void deleteBedOccupancyList(List<Long> ids);

    BedOccupancyDO getBedOccupancy(Long id);

    PageResult<BedOccupancyDO> getBedOccupancyPage(BedOccupancyPageReqVO reqVO);

    BedOccupancyDO validateBedOccupancyExists(Long id);

    void temporaryLeave(Long id);

    /** 返回寺庙：将暂离的占用记录状态恢复为在住 */
    void returnFromLeave(Long id);

    /** 查询可调换的床位列表（空闲+已入住，排除当前床位） */
    List<Map<String, Object>> getSwapAvailableBeds(Long currentOccupancyId);

    /** 调换床位 */
    void swapBed(Long occupancyId, Long targetBedId);

}
