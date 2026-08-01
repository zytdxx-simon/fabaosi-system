package com.qinlan.module.fabaosi.service.materialoutbound;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo.MaterialOutboundPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo.MaterialOutboundSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundDO;
import com.qinlan.module.fabaosi.dal.dataobject.materialoutbound.MaterialOutboundDO;
import com.qinlan.module.fabaosi.dal.mysql.materialinbound.MaterialInboundMapper;
import com.qinlan.module.fabaosi.dal.mysql.materialoutbound.MaterialOutboundMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 物资出库 Service 实现类
 *
 * @author 法宝寺
 */
@Service
@Validated
public class MaterialOutboundServiceImpl implements MaterialOutboundService {

    @Resource
    private MaterialOutboundMapper materialOutboundMapper;

    @Resource
    private MaterialInboundMapper materialInboundMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMaterialOutbound(MaterialOutboundSaveReqVO createReqVO) {
        // 查询入库记录（根据物资名称和库房）
        MaterialInboundDO inboundRecord = materialInboundMapper.selectOne(
                MaterialInboundDO::getMaterialName, createReqVO.getMaterialName(),
                MaterialInboundDO::getStorageRoom, createReqVO.getWarehouseName()
        );
        
        if (inboundRecord == null) {
            throw exception(MATERIAL_INBOUND_NOT_EXISTS);
        }
        
        // 校验库存是否充足
        Integer currentStock = inboundRecord.getStockQuantity() != null ? inboundRecord.getStockQuantity() : 0;
        int outboundQty = createReqVO.getQuantity().intValue();
        if (currentStock < outboundQty) {
            throw exception(MATERIAL_OUTBOUND_STOCK_INSUFFICIENT, currentStock, outboundQty);
        }
        
        // 扣减库存
        MaterialInboundDO updateStock = new MaterialInboundDO();
        updateStock.setId(inboundRecord.getId());
        updateStock.setStockQuantity(currentStock - outboundQty);
        materialInboundMapper.updateById(updateStock);
        
        // 插入出库记录
        MaterialOutboundDO materialOutbound = new MaterialOutboundDO();
        materialOutbound.setOutboundType(createReqVO.getOutboundType());
        materialOutbound.setMaterialId(createReqVO.getMaterialId());
        materialOutbound.setMaterialName(createReqVO.getMaterialName());
        materialOutbound.setSpecification(createReqVO.getSpecification());
        materialOutbound.setUnit(createReqVO.getUnit());
        materialOutbound.setQuantity(createReqVO.getQuantity());
        materialOutbound.setReceiverName(createReqVO.getReceiverName());
        materialOutbound.setDeptId(createReqVO.getDeptId());
        materialOutbound.setPurpose(createReqVO.getPurpose());
        materialOutbound.setSalePrice(createReqVO.getSalePrice());
        materialOutbound.setSaleAmount(createReqVO.getSaleAmount());
        materialOutbound.setWarehouseId(createReqVO.getWarehouseId());
        materialOutbound.setWarehouseName(createReqVO.getWarehouseName());
        materialOutbound.setRemark(createReqVO.getRemark());
        materialOutbound.setOutboundTime(createReqVO.getOutboundTime());
        materialOutboundMapper.insert(materialOutbound);

        // 返回
        return materialOutbound.getId();
    }

    @Override
    public void updateMaterialOutbound(MaterialOutboundSaveReqVO updateReqVO) {
        // 校验存在
        validateMaterialOutboundExists(updateReqVO.getId());
        // 更新
        MaterialOutboundDO updateObj = new MaterialOutboundDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setOutboundType(updateReqVO.getOutboundType());
        updateObj.setMaterialId(updateReqVO.getMaterialId());
        updateObj.setMaterialName(updateReqVO.getMaterialName());
        updateObj.setSpecification(updateReqVO.getSpecification());
        updateObj.setUnit(updateReqVO.getUnit());
        updateObj.setQuantity(updateReqVO.getQuantity());
        updateObj.setReceiverName(updateReqVO.getReceiverName());
        updateObj.setDeptId(updateReqVO.getDeptId());
        updateObj.setPurpose(updateReqVO.getPurpose());
        updateObj.setSalePrice(updateReqVO.getSalePrice());
        updateObj.setSaleAmount(updateReqVO.getSaleAmount());
        updateObj.setWarehouseId(updateReqVO.getWarehouseId());
        updateObj.setWarehouseName(updateReqVO.getWarehouseName());
        updateObj.setRemark(updateReqVO.getRemark());
        updateObj.setOutboundTime(updateReqVO.getOutboundTime());
        materialOutboundMapper.updateById(updateObj);
    }

    @Override
    public void deleteMaterialOutbound(Long id) {
        // 校验存在
        validateMaterialOutboundExists(id);
        // 删除
        materialOutboundMapper.deleteById(id);
    }

    private void validateMaterialOutboundExists(Long id) {
        if (materialOutboundMapper.selectById(id) == null) {
            throw exception(MATERIAL_OUTBOUND_NOT_EXISTS);
        }
    }

    @Override
    public MaterialOutboundDO getMaterialOutbound(Long id) {
        return materialOutboundMapper.selectById(id);
    }

    @Override
    public PageResult<MaterialOutboundDO> getMaterialOutboundPage(MaterialOutboundPageReqVO pageReqVO) {
        return materialOutboundMapper.selectPage(pageReqVO);
    }

}
