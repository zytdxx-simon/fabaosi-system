package com.qinlan.module.fabaosi.service.fixedassetlocation;

import com.qinlan.module.fabaosi.dal.dataobject.fixedassetlocation.FixedAssetLocationDO;

import java.util.List;

public interface FixedAssetLocationService {

    List<FixedAssetLocationDO> getLocationTree(Long deptId);

    List<FixedAssetLocationDO> getLocationListByParentId(Long parentId);

    Long createLocation(FixedAssetLocationDO location);

    void updateLocation(FixedAssetLocationDO location);

    void deleteLocation(Long id);

}
