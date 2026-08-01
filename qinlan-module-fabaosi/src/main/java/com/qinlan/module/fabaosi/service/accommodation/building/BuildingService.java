package com.qinlan.module.fabaosi.service.accommodation.building;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building.BuildingPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building.BuildingSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BuildingDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 住宿楼栋 Service
 */
public interface BuildingService {

    Long createBuilding(@Valid BuildingSaveReqVO reqVO);

    void updateBuilding(@Valid BuildingSaveReqVO reqVO);

    void deleteBuilding(Long id);

    void deleteBuildingList(List<Long> ids);

    BuildingDO getBuilding(Long id);

    PageResult<BuildingDO> getBuildingPage(BuildingPageReqVO reqVO);

    BuildingDO validateBuildingExists(Long id);

}
