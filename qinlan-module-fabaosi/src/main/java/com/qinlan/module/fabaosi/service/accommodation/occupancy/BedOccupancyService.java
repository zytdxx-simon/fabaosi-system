package com.qinlan.module.fabaosi.service.accommodation.occupancy;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancyPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.occupancy.BedOccupancySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedOccupancyDO;

import javax.validation.Valid;
import java.util.List;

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

}
