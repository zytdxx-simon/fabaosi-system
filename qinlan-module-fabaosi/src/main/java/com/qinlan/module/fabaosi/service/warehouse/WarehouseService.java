package com.qinlan.module.fabaosi.service.warehouse;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.warehouse.vo.WarehousePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouse.vo.WarehouseSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouse.WarehouseDO;

import javax.validation.Valid;

/**
 * 库房管理 Service 接口
 *
 * @author 法宝寺
 */
public interface WarehouseService {

    /**
     * 创建库房
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWarehouse(@Valid WarehouseSaveReqVO createReqVO);

    /**
     * 更新库房
     *
     * @param updateReqVO 更新信息
     */
    void updateWarehouse(@Valid WarehouseSaveReqVO updateReqVO);

    /**
     * 删除库房
     *
     * @param id 编号
     */
    void deleteWarehouse(Long id);

    /**
     * 获得库房
     *
     * @param id 编号
     * @return 库房
     */
    WarehouseDO getWarehouse(Long id);

    /**
     * 获得库房分页
     *
     * @param pageReqVO 分页查询
     * @return 库房分页
     */
    PageResult<WarehouseDO> getWarehousePage(WarehousePageReqVO pageReqVO);

}
