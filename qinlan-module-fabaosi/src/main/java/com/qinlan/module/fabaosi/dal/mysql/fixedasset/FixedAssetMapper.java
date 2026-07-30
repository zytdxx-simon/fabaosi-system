package com.qinlan.module.fabaosi.dal.mysql.fixedasset;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.fixedasset.vo.FixedAssetPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedasset.FixedAssetDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FixedAssetMapper extends BaseMapperX<FixedAssetDO> {

    default Long selectCountByDeptId(Long deptId) {
        return selectCount(new LambdaQueryWrapperX<FixedAssetDO>()
                .eq(FixedAssetDO::getDeptId, deptId));
    }

    default Long selectCountByLocationId(Long locationId) {
        return selectCount(new LambdaQueryWrapperX<FixedAssetDO>()
                .eq(FixedAssetDO::getLocationId, locationId));
    }

    default Long selectCountByCategoryId(Long categoryId) {
        return selectCount(new LambdaQueryWrapperX<FixedAssetDO>()
                .eq(FixedAssetDO::getCategoryId, categoryId));
    }

    default PageResult<FixedAssetDO> selectPage(FixedAssetPageReqVO reqVO) {
        LambdaQueryWrapperX<FixedAssetDO> wrapper = new LambdaQueryWrapperX<FixedAssetDO>()
                .eqIfPresent(FixedAssetDO::getDeptId, reqVO.getDeptId())
                .likeIfPresent(FixedAssetDO::getAssetName, reqVO.getAssetName())
                .likeIfPresent(FixedAssetDO::getSpecification, reqVO.getSpecification())
                .likeIfPresent(FixedAssetDO::getLocation, reqVO.getLocation())
                .likeIfPresent(FixedAssetDO::getUserName, reqVO.getUserName())
                .likeIfPresent(FixedAssetDO::getSupervisor, reqVO.getSupervisor())
                .eqIfPresent(FixedAssetDO::getCategoryId, reqVO.getCategoryId())
                .orderByDesc(FixedAssetDO::getId);
        // locationId = -1 表示筛选“未填写地点”的资产（location_id IS NULL）
        if (reqVO.getLocationId() != null && reqVO.getLocationId() == -1L) {
            wrapper.isNull(FixedAssetDO::getLocationId);
        } else {
            wrapper.eqIfPresent(FixedAssetDO::getLocationId, reqVO.getLocationId());
        }
        return selectPage(reqVO, wrapper);
    }

}
