package com.qinlan.module.fabaosi.dal.mysql.warehouse;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.warehouse.vo.WarehousePageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouse.WarehouseDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库房管理 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface WarehouseMapper extends BaseMapperX<WarehouseDO> {

    default PageResult<WarehouseDO> selectPage(WarehousePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<WarehouseDO>()
                .likeIfPresent(WarehouseDO::getWarehouseCode, reqVO.getWarehouseCode())
                .likeIfPresent(WarehouseDO::getWarehouseName, reqVO.getWarehouseName())
                .eqIfPresent(WarehouseDO::getWarehouseType, reqVO.getWarehouseType())
                .eqIfPresent(WarehouseDO::getStatus, reqVO.getStatus())
                .orderByDesc(WarehouseDO::getCreateTime));
    }

}
