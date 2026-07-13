package com.qinlan.module.fabaosi.service.inventorycheck;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo.InventoryCheckItemVO;
import com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo.InventoryCheckPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo.InventoryCheckSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.inventorycheck.InventoryCheckDO;
import com.qinlan.module.fabaosi.dal.dataobject.inventorycheck.InventoryCheckItemDO;
import com.qinlan.module.fabaosi.dal.mysql.inventorycheck.InventoryCheckItemMapper;
import com.qinlan.module.fabaosi.dal.mysql.inventorycheck.InventoryCheckMapper;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundDO;
import com.qinlan.module.fabaosi.dal.mysql.materialinbound.MaterialInboundMapper;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 盘点 Service 实现类
 *
 * @author 法宝寺
 */
@Service
@Validated
public class InventoryCheckServiceImpl implements InventoryCheckService {

    @Resource
    private InventoryCheckMapper inventoryCheckMapper;

    @Resource
    private InventoryCheckItemMapper inventoryCheckItemMapper;

    @Resource
    private MaterialInboundMapper materialInboundMapper;

    @Override
    public Long createInventoryCheck(InventoryCheckSaveReqVO createReqVO) {
        // 1. 生成盘点单号：CK + 日期 + 序号
        String checkNo = generateCheckNo();

        // 2. 插入主表
        InventoryCheckDO checkDO = InventoryCheckDO.builder()
                .checkNo(checkNo)
                .warehouseId(createReqVO.getWarehouseId())
                .warehouseName(createReqVO.getWarehouseName())
                .checkType(createReqVO.getCheckType())
                .status(0) // 草稿
                .checkUser(createReqVO.getCheckUser())
                .remark(createReqVO.getRemark())
                .build();
        inventoryCheckMapper.insert(checkDO);

        // 3. 如果有传入明细列表（抽盘），直接保存
        if (createReqVO.getItems() != null && !createReqVO.getItems().isEmpty()) {
            for (InventoryCheckItemVO itemVO : createReqVO.getItems()) {
                int realQty = itemVO.getRealQty() != null ? itemVO.getRealQty() : 0;
                int sysQty = itemVO.getSysQty() != null ? itemVO.getSysQty() : 0;
                int diffQty = realQty - sysQty;

                InventoryCheckItemDO itemDO = InventoryCheckItemDO.builder()
                        .checkId(checkDO.getId())
                        .materialId(itemVO.getMaterialId())
                        .materialCode(itemVO.getMaterialCode())
                        .materialName(itemVO.getMaterialName())
                        .specification(itemVO.getSpecification())
                        .unit(itemVO.getUnit())
                        .categoryId(itemVO.getCategoryId())
                        .categoryName(itemVO.getCategoryName())
                        .sysQty(sysQty)
                        .realQty(realQty)
                        .diffQty(diffQty)
                        .diffReason(itemVO.getDiffReason())
                        .remark(itemVO.getRemark())
                        .build();
                inventoryCheckItemMapper.insert(itemDO);
            }
        }

        return checkDO.getId();
    }

    @Override
    public void updateInventoryCheck(InventoryCheckSaveReqVO updateReqVO) {
        // 校验存在且状态为草稿
        validateInventoryCheckExists(updateReqVO.getId());
        InventoryCheckDO existing = inventoryCheckMapper.selectById(updateReqVO.getId());
        if (existing.getStatus() != 0) {
            throw exception(INVENTORY_CHECK_STATUS_NOT_DRAFT);
        }

        // 更新主表
        InventoryCheckDO updateObj = InventoryCheckDO.builder()
                .id(updateReqVO.getId())
                .warehouseId(updateReqVO.getWarehouseId())
                .warehouseName(updateReqVO.getWarehouseName())
                .checkType(updateReqVO.getCheckType())
                .checkUser(updateReqVO.getCheckUser())
                .remark(updateReqVO.getRemark())
                .build();
        inventoryCheckMapper.updateById(updateObj);

        // 更新明细
        if (updateReqVO.getItems() != null) {
            // 先删除旧明细
            inventoryCheckItemMapper.deleteByCheckId(updateReqVO.getId());
            // 保存新明细
            for (InventoryCheckItemVO itemVO : updateReqVO.getItems()) {
                int realQty = itemVO.getRealQty() != null ? itemVO.getRealQty() : 0;
                int sysQty = itemVO.getSysQty() != null ? itemVO.getSysQty() : 0;
                int diffQty = realQty - sysQty;

                InventoryCheckItemDO itemDO = InventoryCheckItemDO.builder()
                        .checkId(updateReqVO.getId())
                        .materialId(itemVO.getMaterialId())
                        .materialCode(itemVO.getMaterialCode())
                        .materialName(itemVO.getMaterialName())
                        .specification(itemVO.getSpecification())
                        .unit(itemVO.getUnit())
                        .categoryId(itemVO.getCategoryId())
                        .categoryName(itemVO.getCategoryName())
                        .sysQty(sysQty)
                        .realQty(realQty)
                        .diffQty(diffQty)
                        .diffReason(itemVO.getDiffReason())
                        .remark(itemVO.getRemark())
                        .build();
                inventoryCheckItemMapper.insert(itemDO);
            }
        }
    }

    @Override
    public void deleteInventoryCheck(Long id) {
        validateInventoryCheckExists(id);
        InventoryCheckDO checkDO = inventoryCheckMapper.selectById(id);
        if (checkDO.getStatus() != 0 && checkDO.getStatus() != 3) {
            throw exception(INVENTORY_CHECK_STATUS_NOT_DRAFT);
        }
        // 删除明细
        inventoryCheckItemMapper.deleteByCheckId(id);
        // 删除主表
        inventoryCheckMapper.deleteById(id);
    }

    @Override
    public InventoryCheckDO getInventoryCheck(Long id) {
        return inventoryCheckMapper.selectById(id);
    }

    @Override
    public List<InventoryCheckItemDO> getCheckItemList(Long checkId) {
        return inventoryCheckItemMapper.selectListByCheckId(checkId);
    }

    @Override
    public PageResult<InventoryCheckDO> getInventoryCheckPage(InventoryCheckPageReqVO pageReqVO) {
        return inventoryCheckMapper.selectPage(pageReqVO);
    }

    @Override
    public void submitInventoryCheck(Long id, List<InventoryCheckItemVO> items) {
        // 校验存在且状态为草稿
        validateInventoryCheckExists(id);
        InventoryCheckDO checkDO = inventoryCheckMapper.selectById(id);
        if (checkDO.getStatus() != 0) {
            throw exception(INVENTORY_CHECK_STATUS_NOT_DRAFT);
        }

        // 更新明细（实盘数量、差异），同时调整库存
        inventoryCheckItemMapper.deleteByCheckId(id);
        for (InventoryCheckItemVO itemVO : items) {
            int realQty = itemVO.getRealQty() != null ? itemVO.getRealQty() : 0;
            int sysQty = itemVO.getSysQty() != null ? itemVO.getSysQty() : 0;
            int diffQty = realQty - sysQty;

            InventoryCheckItemDO itemDO = InventoryCheckItemDO.builder()
                    .checkId(id)
                    .materialId(itemVO.getMaterialId())
                    .materialCode(itemVO.getMaterialCode())
                    .materialName(itemVO.getMaterialName())
                    .specification(itemVO.getSpecification())
                    .unit(itemVO.getUnit())
                    .categoryId(itemVO.getCategoryId())
                    .categoryName(itemVO.getCategoryName())
                    .sysQty(sysQty)
                    .realQty(realQty)
                    .diffQty(diffQty)
                    .diffReason(itemVO.getDiffReason())
                    .remark(itemVO.getRemark())
                    .build();
            inventoryCheckItemMapper.insert(itemDO);

            // 更新物资库存：以实盘数量覆盖账面库存
            if (itemVO.getMaterialId() != null) {
                MaterialInboundDO materialDO = materialInboundMapper.selectById(itemVO.getMaterialId());
                if (materialDO != null) {
                    materialDO.setStockQuantity(realQty);
                    materialInboundMapper.updateById(materialDO);
                }
            }
        }

        // 更新主表状态为【已盘点】
        InventoryCheckDO updateObj = InventoryCheckDO.builder()
                .id(id)
                .status(1)
                .build();
        inventoryCheckMapper.updateById(updateObj);
    }

    @Override
    public void auditInventoryCheck(Long id) {
        validateInventoryCheckExists(id);
        InventoryCheckDO checkDO = inventoryCheckMapper.selectById(id);
        if (checkDO.getStatus() != 1) {
            throw exception(INVENTORY_CHECK_STATUS_NOT_CHECKED);
        }

        // 更新状态为【审核完成】，禁止修改实盘数量
        InventoryCheckDO updateObj = InventoryCheckDO.builder()
                .id(id)
                .status(2)
                .auditTime(LocalDateTime.now())
                .build();
        inventoryCheckMapper.updateById(updateObj);
    }

    @Override
    public void cancelInventoryCheck(Long id) {
        validateInventoryCheckExists(id);
        InventoryCheckDO checkDO = inventoryCheckMapper.selectById(id);
        if (checkDO.getStatus() == 2) {
            throw exception(INVENTORY_CHECK_STATUS_NOT_DRAFT);
        }

        InventoryCheckDO updateObj = InventoryCheckDO.builder()
                .id(id)
                .status(3)
                .build();
        inventoryCheckMapper.updateById(updateObj);
    }

    private void validateInventoryCheckExists(Long id) {
        if (inventoryCheckMapper.selectById(id) == null) {
            throw exception(INVENTORY_CHECK_NOT_EXISTS);
        }
    }

    /**
     * 生成盘点单号：CK + 日期（yyyyMMdd）+ 4位序号
     */
    private String generateCheckNo() {
        String datePrefix = "CK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        // 查询当天已有的最大序号
        // 简单实现：直接用时间戳
        String suffix = String.valueOf(System.currentTimeMillis()).substring(9);
        return datePrefix + suffix;
    }

    @Override
    public List<InventoryCheckItemVO> getMaterialsByWarehouse(String warehouseName) {
        List<MaterialInboundDO> materials = materialInboundMapper.selectListByWarehouse(warehouseName);
        List<InventoryCheckItemVO> items = new ArrayList<>();
        for (MaterialInboundDO material : materials) {
            InventoryCheckItemVO itemVO = new InventoryCheckItemVO();
            itemVO.setMaterialId(material.getId());
            itemVO.setMaterialCode(material.getMaterialCode());
            itemVO.setMaterialName(material.getMaterialName());
            itemVO.setSpecification(material.getSpecification());
            itemVO.setUnit(material.getUnit());
            itemVO.setCategoryId(material.getCategoryId());
            itemVO.setSysQty(material.getStockQuantity() != null ? material.getStockQuantity() : 0);
            items.add(itemVO);
        }
        return items;
    }

}
