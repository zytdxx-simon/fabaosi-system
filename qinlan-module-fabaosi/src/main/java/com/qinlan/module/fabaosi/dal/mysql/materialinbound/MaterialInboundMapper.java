package com.qinlan.module.fabaosi.dal.mysql.materialinbound;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 物资入库 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface MaterialInboundMapper extends BaseMapperX<MaterialInboundDO> {

    default PageResult<MaterialInboundDO> selectPage(MaterialInboundPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MaterialInboundDO>()
                .likeIfPresent(MaterialInboundDO::getMaterialName, reqVO.getMaterialName())
                .eqIfPresent(MaterialInboundDO::getCategoryId, reqVO.getCategoryId())
                .eqIfPresent(MaterialInboundDO::getIsForSale, reqVO.getIsForSale())
                .orderByDesc(MaterialInboundDO::getCreateTime));
    }

    /**
     * 按存放库房查询物资列表
     */
    default List<MaterialInboundDO> selectListByWarehouse(String warehouseName) {
        return selectList(new LambdaQueryWrapperX<MaterialInboundDO>()
                .eq(MaterialInboundDO::getStorageRoom, warehouseName)
                .orderByAsc(MaterialInboundDO::getMaterialName)
                .last("LIMIT 500"));
    }

    /**
     * 按物资名称查询库存列表（有入库记录的物资）
     */
    default List<MaterialInboundDO> selectStockListByMaterialName(String materialName) {
        return selectList(new LambdaQueryWrapperX<MaterialInboundDO>()
                .likeIfPresent(MaterialInboundDO::getMaterialName, materialName)
                .isNotNull(MaterialInboundDO::getStockQuantity)
                .orderByAsc(MaterialInboundDO::getStorageRoom)
                .last("LIMIT 50"));
    }

}
