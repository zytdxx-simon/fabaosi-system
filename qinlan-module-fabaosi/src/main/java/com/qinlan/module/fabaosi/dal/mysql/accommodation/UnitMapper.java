package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.unit.UnitPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.UnitDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 单元 Mapper
 */
@Mapper
public interface UnitMapper extends BaseMapperX<UnitDO> {

    default PageResult<UnitDO> selectPage(UnitPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<UnitDO>()
                .eqIfPresent(UnitDO::getBuildingId, reqVO.getBuildingId())
                .likeIfPresent(UnitDO::getName, reqVO.getName())
                .orderByAsc(UnitDO::getSort)
                .orderByDesc(UnitDO::getId));
    }

    default List<UnitDO> selectListByBuildingId(Long buildingId) {
        return selectList(new LambdaQueryWrapperX<UnitDO>()
                .eqIfPresent(UnitDO::getBuildingId, buildingId)
                .orderByAsc(UnitDO::getSort)
                .orderByDesc(UnitDO::getId));
    }

    default List<UnitDO> selectListByBuildingIds(Collection<Long> buildingIds) {
        return selectList(new LambdaQueryWrapperX<UnitDO>()
                .inIfPresent(UnitDO::getBuildingId, buildingIds)
                .orderByAsc(UnitDO::getSort)
                .orderByDesc(UnitDO::getId));
    }

    default Long selectCountByBuildingId(Long buildingId) {
        return selectCount(UnitDO::getBuildingId, buildingId);
    }

}
