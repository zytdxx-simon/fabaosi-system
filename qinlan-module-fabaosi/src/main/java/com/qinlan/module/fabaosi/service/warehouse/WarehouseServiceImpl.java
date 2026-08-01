package com.qinlan.module.fabaosi.service.warehouse;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.warehouse.vo.WarehousePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouse.vo.WarehouseSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouse.WarehouseDO;
import com.qinlan.module.fabaosi.dal.mysql.warehouse.WarehouseMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 库房管理 Service 实现类
 *
 * @author 法宝寺
 */
@Service
@Validated
public class WarehouseServiceImpl implements WarehouseService {

    @Resource
    private WarehouseMapper warehouseMapper;

    @Override
    public Long createWarehouse(WarehouseSaveReqVO createReqVO) {
        // 插入
        WarehouseDO warehouse = new WarehouseDO();
        warehouse.setWarehouseCode(createReqVO.getWarehouseCode());
        warehouse.setWarehouseName(createReqVO.getWarehouseName());
        warehouse.setWarehouseType(createReqVO.getWarehouseType());
        warehouse.setLocation(createReqVO.getLocation());
        warehouse.setDeptId(createReqVO.getDeptId());
        warehouse.setManager(createReqVO.getManager());
        warehouse.setContactPhone(createReqVO.getContactPhone());
        warehouse.setStatus(createReqVO.getStatus());
        warehouse.setTemperatureHumidity(createReqVO.getTemperatureHumidity());
        warehouse.setCheckCycle(createReqVO.getCheckCycle());
        warehouse.setMaxCapacity(createReqVO.getMaxCapacity());
        warehouse.setRemark(createReqVO.getRemark());
        warehouseMapper.insert(warehouse);

        // 返回
        return warehouse.getId();
    }

    @Override
    public void updateWarehouse(WarehouseSaveReqVO updateReqVO) {
        // 校验存在
        validateWarehouseExists(updateReqVO.getId());
        // 更新
        WarehouseDO updateObj = new WarehouseDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setWarehouseCode(updateReqVO.getWarehouseCode());
        updateObj.setWarehouseName(updateReqVO.getWarehouseName());
        updateObj.setWarehouseType(updateReqVO.getWarehouseType());
        updateObj.setLocation(updateReqVO.getLocation());
        updateObj.setDeptId(updateReqVO.getDeptId());
        updateObj.setManager(updateReqVO.getManager());
        updateObj.setContactPhone(updateReqVO.getContactPhone());
        updateObj.setStatus(updateReqVO.getStatus());
        updateObj.setTemperatureHumidity(updateReqVO.getTemperatureHumidity());
        updateObj.setCheckCycle(updateReqVO.getCheckCycle());
        updateObj.setMaxCapacity(updateReqVO.getMaxCapacity());
        updateObj.setRemark(updateReqVO.getRemark());
        warehouseMapper.updateById(updateObj);
    }

    @Override
    public void deleteWarehouse(Long id) {
        // 校验存在
        validateWarehouseExists(id);
        // 删除
        warehouseMapper.deleteById(id);
    }

    private void validateWarehouseExists(Long id) {
        if (warehouseMapper.selectById(id) == null) {
            throw exception(WAREHOUSE_NOT_EXISTS);
        }
    }

    @Override
    public WarehouseDO getWarehouse(Long id) {
        return warehouseMapper.selectById(id);
    }

    @Override
    public PageResult<WarehouseDO> getWarehousePage(WarehousePageReqVO pageReqVO) {
        return warehouseMapper.selectPage(pageReqVO);
    }

}
