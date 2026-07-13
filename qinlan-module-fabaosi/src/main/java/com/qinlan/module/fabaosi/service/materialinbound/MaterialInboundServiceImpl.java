package com.qinlan.module.fabaosi.service.materialinbound;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialcategory.MaterialCategoryDO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundDO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinfo.MaterialInfoDO;
import com.qinlan.module.fabaosi.dal.mysql.materialcategory.MaterialCategoryMapper;
import com.qinlan.module.fabaosi.dal.mysql.materialinbound.MaterialInboundChangeMapper;
import com.qinlan.module.fabaosi.dal.mysql.materialinbound.MaterialInboundMapper;
import com.qinlan.module.fabaosi.service.materialinfo.MaterialInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;

import java.time.LocalDateTime;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 物资入库 Service 实现类
 *
 * @author 法宝寺
 */
@Slf4j
@Service
@Validated
public class MaterialInboundServiceImpl implements MaterialInboundService {

    @Resource
    private MaterialInboundMapper materialInboundMapper;

    @Resource
    private MaterialInboundChangeMapper materialInboundChangeMapper;

    @Resource
    private MaterialInfoService materialInfoService;

    @Resource
    private MaterialCategoryMapper materialCategoryMapper;

    @Override
    public Long createMaterialInbound(MaterialInboundSaveReqVO createReqVO) {
        // 查询分类名称
        String categoryName = getCategoryNameById(createReqVO.getCategoryId());
        
        // 查询相同物资+相同库房是否已有记录
        MaterialInboundDO existingRecord = materialInboundMapper.selectOne(
                MaterialInboundDO::getMaterialName, createReqVO.getMaterialName(),
                MaterialInboundDO::getStorageRoom, createReqVO.getStorageRoom()
        );
        
        if (existingRecord != null) {
            // 已有记录，累加库存数量
            Integer currentStock = existingRecord.getStockQuantity() != null ? existingRecord.getStockQuantity() : 0;
            Integer newStock = currentStock + createReqVO.getQuantity();
            MaterialInboundDO updateObj = new MaterialInboundDO();
            updateObj.setId(existingRecord.getId());
            updateObj.setStockQuantity(newStock);
            materialInboundMapper.updateById(updateObj);
            // 记录变更
            saveChangeRecord(existingRecord.getId(), currentStock, newStock, "新增入库");
            return existingRecord.getId();
        }
        
        // 插入新记录
        MaterialInboundDO materialInbound = new MaterialInboundDO();
        materialInbound.setMaterialName(createReqVO.getMaterialName());
        materialInbound.setMaterialCode(createReqVO.getMaterialCode());
        materialInbound.setSpecification(createReqVO.getSpecification());
        materialInbound.setUnit(createReqVO.getUnit());
        materialInbound.setPurchasePrice(createReqVO.getPurchasePrice());
        materialInbound.setSuggestedPrice(createReqVO.getSuggestedPrice());
        materialInbound.setWarningStock(createReqVO.getWarningStock());
        materialInbound.setCategoryId(createReqVO.getCategoryId());
        materialInbound.setCategoryName(categoryName);
        materialInbound.setIsForSale(createReqVO.getIsForSale());
        materialInbound.setStorageRoom(createReqVO.getStorageRoom());
        materialInbound.setShelfLife(createReqVO.getShelfLife());
        materialInbound.setStockQuantity(createReqVO.getQuantity());
        materialInbound.setRemark(createReqVO.getRemark());
        materialInboundMapper.insert(materialInbound);

        // 记录变更（新增入库）
        saveChangeRecord(materialInbound.getId(), 0, createReqVO.getQuantity(), "新增入库");

        // 同步到物资信息表
        syncToMaterialInfo(createReqVO);

        // 返回
        return materialInbound.getId();
    }

    @Override
    public void updateMaterialInbound(MaterialInboundSaveReqVO updateReqVO) {
        // 校验存在
        validateMaterialInboundExists(updateReqVO.getId());
        // 查询分类名称
        String categoryName = getCategoryNameById(updateReqVO.getCategoryId());
        // 更新
        MaterialInboundDO updateObj = new MaterialInboundDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setMaterialName(updateReqVO.getMaterialName());
        updateObj.setMaterialCode(updateReqVO.getMaterialCode());
        updateObj.setSpecification(updateReqVO.getSpecification());
        updateObj.setUnit(updateReqVO.getUnit());
        updateObj.setPurchasePrice(updateReqVO.getPurchasePrice());
        updateObj.setSuggestedPrice(updateReqVO.getSuggestedPrice());
        updateObj.setWarningStock(updateReqVO.getWarningStock());
        updateObj.setCategoryId(updateReqVO.getCategoryId());
        updateObj.setCategoryName(categoryName);
        updateObj.setIsForSale(updateReqVO.getIsForSale());
        updateObj.setStorageRoom(updateReqVO.getStorageRoom());
        updateObj.setShelfLife(updateReqVO.getShelfLife());
        updateObj.setRemark(updateReqVO.getRemark());
        materialInboundMapper.updateById(updateObj);

        // 同步到物资信息表
        syncToMaterialInfo(updateReqVO);
    }

    @Override
    public void deleteMaterialInbound(Long id) {
        // 校验存在
        validateMaterialInboundExists(id);
        // 删除
        materialInboundMapper.deleteById(id);
    }

    @Override
    public void reverseMaterialInbound(Long id) {
        // 校验存在
        MaterialInboundDO record = materialInboundMapper.selectById(id);
        if (record == null) {
            throw exception(MATERIAL_INBOUND_NOT_EXISTS);
        }
        // 校验未红冲
        if (record.getReversed() != null && record.getReversed() == 1) {
            throw exception(MATERIAL_INBOUND_ALREADY_REVERSED);
        }
        
        // 根据物资名称+库房查找库存记录
        MaterialInboundDO stockRecord = materialInboundMapper.selectOne(
                MaterialInboundDO::getMaterialName, record.getMaterialName(),
                MaterialInboundDO::getStorageRoom, record.getStorageRoom()
        );
        
        if (stockRecord != null) {
            // 反向扣减库存（减去本次入库的数量）
            Integer currentStock = stockRecord.getStockQuantity() != null ? stockRecord.getStockQuantity() : 0;
            Integer reverseQty = record.getStockQuantity() != null ? record.getStockQuantity() : 0;
            MaterialInboundDO stockUpdate = new MaterialInboundDO();
            stockUpdate.setId(stockRecord.getId());
            stockUpdate.setStockQuantity(Math.max(0, currentStock - reverseQty));
            materialInboundMapper.updateById(stockUpdate);
        }
        
        // 标记入库记录为已红冲
        MaterialInboundDO updateObj = new MaterialInboundDO();
        updateObj.setId(id);
        updateObj.setReversed(1);
        materialInboundMapper.updateById(updateObj);
    }

    private void validateMaterialInboundExists(Long id) {
        if (materialInboundMapper.selectById(id) == null) {
            throw exception(MATERIAL_INBOUND_NOT_EXISTS);
        }
    }

    @Override
    public MaterialInboundDO getMaterialInbound(Long id) {
        return materialInboundMapper.selectById(id);
    }

    @Override
    public PageResult<MaterialInboundDO> getMaterialInboundPage(MaterialInboundPageReqVO pageReqVO) {
        return materialInboundMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MaterialInboundDO> getStockListByMaterialName(String materialName) {
        return materialInboundMapper.selectStockListByMaterialName(materialName);
    }

    /**
     * 根据分类ID查询分类名称
     */
    private String getCategoryNameById(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        MaterialCategoryDO category = materialCategoryMapper.selectById(categoryId);
        return category != null ? category.getName() : null;
    }

    /**
     * 同步物资信息到物资信息表
     */
    private void syncToMaterialInfo(MaterialInboundSaveReqVO reqVO) {
        // 只有当物资编码不为空时才同步
        if (reqVO.getMaterialCode() == null || reqVO.getMaterialCode().trim().isEmpty()) {
            return;
        }

        String categoryName = getCategoryNameById(reqVO.getCategoryId());

        MaterialInfoDO materialInfo = MaterialInfoDO.builder()
                .materialCode(reqVO.getMaterialCode())
                .materialName(reqVO.getMaterialName())
                .categoryId(reqVO.getCategoryId())
                .categoryName(categoryName)
                .unit(reqVO.getUnit())
                .specification(reqVO.getSpecification())
                .build();

        materialInfoService.saveOrUpdateMaterialInfo(materialInfo);
    }

    @Override
    public void changeMaterialInbound(MaterialInboundChangeReqVO changeReqVO) {
        // 校验入库记录存在
        MaterialInboundDO inbound = materialInboundMapper.selectById(changeReqVO.getId());
        if (inbound == null) {
            throw exception(MATERIAL_INBOUND_NOT_EXISTS);
        }

        // 记录变更前库存
        Integer beforeStock = inbound.getStockQuantity();

        // 更新规格型号（如果有变化）
        if (changeReqVO.getSpecification() != null
                && !changeReqVO.getSpecification().equals(inbound.getSpecification())) {
            inbound.setSpecification(changeReqVO.getSpecification());
        }

        // 更新库存
        inbound.setStockQuantity(changeReqVO.getAfterStock());
        materialInboundMapper.updateById(inbound);

        // 保存变更记录
        saveChangeRecord(changeReqVO.getId(), beforeStock, changeReqVO.getAfterStock(), changeReqVO.getRemark());

        log.info("[changeMaterialInbound] 物资库存变更成功, 入库ID={}, 变更前={}, 变更后={}",
                changeReqVO.getId(), beforeStock, changeReqVO.getAfterStock());
    }

    @Override
    public List<MaterialInboundChangeDO> getChangeHistory(Long id) {
        return materialInboundChangeMapper.selectByInboundId(id);
    }

    /**
     * 保存变更记录
     */
    private void saveChangeRecord(Long inboundId, Integer beforeStock, Integer afterStock, String remark) {
        Long modifierId = SecurityFrameworkUtils.getLoginUserId();
        String modifierName = SecurityFrameworkUtils.getLoginUserNickname();

        MaterialInboundChangeDO changeRecord = new MaterialInboundChangeDO();
        changeRecord.setInboundId(inboundId);
        changeRecord.setModifierId(modifierId);
        changeRecord.setModifierName(modifierName);
        changeRecord.setModifyTime(LocalDateTime.now());
        changeRecord.setBeforeStock(beforeStock);
        changeRecord.setAfterStock(afterStock);
        changeRecord.setRemark(remark);
        materialInboundChangeMapper.insert(changeRecord);
    }

    @Override
    public List<MaterialInboundDO> getMaterialListByWarehouse(String warehouseName) {
        return materialInboundMapper.selectListByWarehouse(warehouseName);
    }

}
