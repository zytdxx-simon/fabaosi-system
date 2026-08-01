package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.building.BuildingPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BuildingDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 楼栋 Mapper
 */
@Mapper
public interface BuildingMapper extends BaseMapperX<BuildingDO> {

    default PageResult<BuildingDO> selectPage(BuildingPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BuildingDO>()
                .eqIfPresent(BuildingDO::getRoomTypeId, reqVO.getRoomTypeId())
                .likeIfPresent(BuildingDO::getName, reqVO.getName())
                .orderByAsc(BuildingDO::getSort)
                .orderByDesc(BuildingDO::getId));
    }

    default List<BuildingDO> selectListByRoomTypeId(Long roomTypeId) {
        return selectList(new LambdaQueryWrapperX<BuildingDO>()
                .eqIfPresent(BuildingDO::getRoomTypeId, roomTypeId)
                .orderByAsc(BuildingDO::getSort)
                .orderByDesc(BuildingDO::getId));
    }

    default List<BuildingDO> selectListByRoomTypeIds(Collection<Long> roomTypeIds) {
        return selectList(new LambdaQueryWrapperX<BuildingDO>()
                .inIfPresent(BuildingDO::getRoomTypeId, roomTypeIds)
                .orderByAsc(BuildingDO::getSort)
                .orderByDesc(BuildingDO::getId));
    }

    default Long selectCountByRoomTypeId(Long roomTypeId) {
        return selectCount(BuildingDO::getRoomTypeId, roomTypeId);
    }

}
