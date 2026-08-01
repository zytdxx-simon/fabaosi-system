package com.qinlan.module.fabaosi.dal.mysql.inventorycheck;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.inventorycheck.InventoryCheckItemDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 盘点明细表 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface InventoryCheckItemMapper extends BaseMapperX<InventoryCheckItemDO> {

    default List<InventoryCheckItemDO> selectListByCheckId(Long checkId) {
        return selectList(new LambdaQueryWrapperX<InventoryCheckItemDO>()
                .eq(InventoryCheckItemDO::getCheckId, checkId)
                .orderByAsc(InventoryCheckItemDO::getId));
    }

    default void deleteByCheckId(Long checkId) {
        delete(new LambdaQueryWrapperX<InventoryCheckItemDO>()
                .eq(InventoryCheckItemDO::getCheckId, checkId));
    }

}
