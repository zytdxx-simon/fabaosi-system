package com.qinlan.module.fabaosi.service.inventorycheck;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo.InventoryCheckPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo.InventoryCheckSaveReqVO;
import com.qinlan.module.fabaosi.controller.admin.inventorycheck.vo.InventoryCheckItemVO;
import com.qinlan.module.fabaosi.dal.dataobject.inventorycheck.InventoryCheckDO;
import com.qinlan.module.fabaosi.dal.dataobject.inventorycheck.InventoryCheckItemDO;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 盘点 Service 接口
 *
 * @author 法宝寺
 */
public interface InventoryCheckService {

    /**
     * 创建盘点单
     */
    Long createInventoryCheck(InventoryCheckSaveReqVO createReqVO);

    /**
     * 更新盘点单
     */
    void updateInventoryCheck(InventoryCheckSaveReqVO updateReqVO);

    /**
     * 删除盘点单
     */
    void deleteInventoryCheck(Long id);

    /**
     * 获得盘点单详情（含明细）
     */
    InventoryCheckDO getInventoryCheck(Long id);

    /**
     * 获得盘点单明细列表
     */
    List<InventoryCheckItemDO> getCheckItemList(Long checkId);

    /**
     * 获得盘点单分页
     */
    PageResult<InventoryCheckDO> getInventoryCheckPage(InventoryCheckPageReqVO pageReqVO);

    /**
     * 提交盘点（录入实盘数量，计算差异）
     */
    void submitInventoryCheck(Long id, List<InventoryCheckItemVO> items);

    /**
     * 审核盘点单
     */
    void auditInventoryCheck(Long id);

    /**
     * 作废盘点单
     */
    void cancelInventoryCheck(Long id);

    /**
     * 按库房获取物资列表（全盘拉取）
     */
    List<InventoryCheckItemVO> getMaterialsByWarehouse(String warehouseName);

}
