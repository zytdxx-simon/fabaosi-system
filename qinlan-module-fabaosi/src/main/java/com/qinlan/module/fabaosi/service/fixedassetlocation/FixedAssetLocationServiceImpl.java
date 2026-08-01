package com.qinlan.module.fabaosi.service.fixedassetlocation;

import com.qinlan.module.fabaosi.dal.dataobject.fixedassetlocation.FixedAssetLocationDO;
import com.qinlan.module.fabaosi.dal.mysql.fixedasset.FixedAssetMapper;
import com.qinlan.module.fabaosi.dal.mysql.fixedassetlocation.FixedAssetLocationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.FIXED_ASSET_LOCATION_HAS_ASSETS;

@Slf4j
@Service
@Validated
public class FixedAssetLocationServiceImpl implements FixedAssetLocationService {

    @Resource
    private FixedAssetLocationMapper fixedAssetLocationMapper;

    @Resource
    private FixedAssetMapper fixedAssetMapper;

    @Override
    public List<FixedAssetLocationDO> getLocationTree(Long deptId) {
        if (deptId == null) {
            return fixedAssetLocationMapper.selectAll();
        }
        return fixedAssetLocationMapper.selectByDeptId(deptId);
    }

    @Override
    public List<FixedAssetLocationDO> getLocationListByParentId(Long parentId) {
        return fixedAssetLocationMapper.selectListByParentId(parentId);
    }

    @Override
    public Long createLocation(FixedAssetLocationDO location) {
        fixedAssetLocationMapper.insert(location);
        return location.getId();
    }

    @Override
    public void updateLocation(FixedAssetLocationDO location) {
        fixedAssetLocationMapper.updateById(location);
    }

    @Override
    public void deleteLocation(Long id) {
        // 检查该地点下是否有固定资产
        Long count = fixedAssetMapper.selectCountByLocationId(id);
        if (count != null && count > 0) {
            throw exception(FIXED_ASSET_LOCATION_HAS_ASSETS);
        }
        fixedAssetLocationMapper.deleteById(id);
    }

}
