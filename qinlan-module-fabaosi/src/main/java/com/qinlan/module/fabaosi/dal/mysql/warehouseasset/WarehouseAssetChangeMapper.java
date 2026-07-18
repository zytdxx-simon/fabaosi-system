package com.qinlan.module.fabaosi.dal.mysql.warehouseasset;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.warehouseasset.WarehouseAssetChangeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 库房资产变更记录 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface WarehouseAssetChangeMapper extends BaseMapperX<WarehouseAssetChangeDO> {

    default List<WarehouseAssetChangeDO> selectByAssetId(Long assetId) {
        return selectList(new LambdaQueryWrapperX<WarehouseAssetChangeDO>()
                .eq(WarehouseAssetChangeDO::getAssetId, assetId)
                .orderByDesc(WarehouseAssetChangeDO::getModifyTime));
    }

}
