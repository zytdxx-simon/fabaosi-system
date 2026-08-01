package com.qinlan.module.fabaosi.dal.mysql.warehouseasset;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouseasset.WarehouseAssetDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 库房资产 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface WarehouseAssetMapper extends BaseMapperX<WarehouseAssetDO> {

    default PageResult<WarehouseAssetDO> selectPage(WarehouseAssetPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WarehouseAssetDO>()
                .eqIfPresent(WarehouseAssetDO::getWarehouseId, reqVO.getWarehouseId())
                .eqIfPresent(WarehouseAssetDO::getCategoryId, reqVO.getCategoryId())
                .likeIfPresent(WarehouseAssetDO::getMaterialName, reqVO.getMaterialName())
                .likeIfPresent(WarehouseAssetDO::getUserName, reqVO.getUserName())
                .geIfPresent(WarehouseAssetDO::getPurchaseDate, reqVO.getPurchaseDateStart())
                .leIfPresent(WarehouseAssetDO::getPurchaseDate, reqVO.getPurchaseDateEnd())
                .orderByDesc(WarehouseAssetDO::getId));
    }

    /**
     * 按库房名称查询资产列表
     */
    default List<WarehouseAssetDO> selectListByWarehouseId(Long warehouseId) {
        return selectList(new LambdaQueryWrapperX<WarehouseAssetDO>()
                .eq(WarehouseAssetDO::getWarehouseId, warehouseId)
                .orderByDesc(WarehouseAssetDO::getId)
                .last("LIMIT 200"));
    }

}
