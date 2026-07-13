package com.qinlan.module.fabaosi.dal.mysql.inventorycheck;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo.InventoryCheckPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.inventorycheck.InventoryCheckDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 盘点主表 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface InventoryCheckMapper extends BaseMapperX<InventoryCheckDO> {

    default PageResult<InventoryCheckDO> selectPage(InventoryCheckPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<InventoryCheckDO>()
                .eqIfPresent(InventoryCheckDO::getWarehouseId, reqVO.getWarehouseId())
                .likeIfPresent(InventoryCheckDO::getCheckNo, reqVO.getCheckNo())
                .eqIfPresent(InventoryCheckDO::getStatus, reqVO.getStatus())
                .eqIfPresent(InventoryCheckDO::getCheckType, reqVO.getCheckType())
                .orderByDesc(InventoryCheckDO::getId));
    }

}
