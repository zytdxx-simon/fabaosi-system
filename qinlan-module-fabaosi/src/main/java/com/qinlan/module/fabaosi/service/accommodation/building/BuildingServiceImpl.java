package com.qinlan.module.fabaosi.service.accommodation.building;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building.BuildingPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building.BuildingSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BuildingDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BuildingMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.UnitMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.BUILDING_NOT_EXISTS;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.BUILDING_HAS_UNIT;

/**
 * 住宿楼栋 Service 实现类
 */
@Service
@Validated
public class BuildingServiceImpl implements BuildingService {

    @Resource
    private BuildingMapper buildingMapper;

    @Resource
    private UnitMapper unitMapper;

    @Override
    public Long createBuilding(BuildingSaveReqVO reqVO) {
        BuildingDO building = BeanUtils.toBean(reqVO, BuildingDO.class);
        buildingMapper.insert(building);
        return building.getId();
    }

    @Override
    public void updateBuilding(BuildingSaveReqVO reqVO) {
        validateBuildingExists(reqVO.getId());
        BuildingDO updateObj = BeanUtils.toBean(reqVO, BuildingDO.class);
        buildingMapper.updateById(updateObj);
    }

    @Override
    public void deleteBuilding(Long id) {
        validateBuildingExists(id);
        Long count = unitMapper.selectCountByBuildingId(id);
        if (count > 0) {
            throw exception(BUILDING_HAS_UNIT);
        }
        buildingMapper.deleteById(id);
    }

    @Override
    public void deleteBuildingList(List<Long> ids) {
        for (Long id : ids) {
            deleteBuilding(id);
        }
    }

    @Override
    public BuildingDO getBuilding(Long id) {
        return buildingMapper.selectById(id);
    }

    @Override
    public PageResult<BuildingDO> getBuildingPage(BuildingPageReqVO reqVO) {
        return buildingMapper.selectPage(reqVO);
    }

    @Override
    public BuildingDO validateBuildingExists(Long id) {
        BuildingDO building = buildingMapper.selectById(id);
        if (building == null) {
            throw exception(BUILDING_NOT_EXISTS);
        }
        return building;
    }

}
