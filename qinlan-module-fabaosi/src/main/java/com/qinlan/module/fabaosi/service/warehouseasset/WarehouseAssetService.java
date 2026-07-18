package com.qinlan.module.fabaosi.service.warehouseasset;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetImportVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.warehouseasset.vo.WarehouseAssetSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouseasset.WarehouseAssetChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.warehouseasset.WarehouseAssetDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 库房资产 Service 接口
 *
 * @author 法宝寺
 */
public interface WarehouseAssetService {

    /**
     * 创建库房资产
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createWarehouseAsset(@Valid WarehouseAssetSaveReqVO createReqVO);

    /**
     * 更新库房资产
     *
     * @param updateReqVO 更新信息
     */
    void updateWarehouseAsset(@Valid WarehouseAssetSaveReqVO updateReqVO);

    /**
     * 删除库房资产
     *
     * @param id 编号
     */
    void deleteWarehouseAsset(Long id);

    /**
     * 获得库房资产
     *
     * @param id 编号
     * @return 库房资产
     */
    WarehouseAssetDO getWarehouseAsset(Long id);

    /**
     * 获得库房资产分页
     *
     * @param pageReqVO 分页查询
     * @return 库房资产分页
     */
    PageResult<WarehouseAssetDO> getWarehouseAssetPage(WarehouseAssetPageReqVO pageReqVO);

    /**
     * 变更资产信息
     *
     * @param changeReqVO 变更信息
     */
    void changeWarehouseAsset(@Valid WarehouseAssetChangeReqVO changeReqVO);

    /**
     * 查询资产变更记录
     *
     * @param assetId 资产编号
     * @return 变更记录列表
     */
    List<WarehouseAssetChangeDO> getChangeHistory(Long assetId);

    /**
     * 批量导入资产
     *
     * @param warehouseId 库房ID
     * @param importList  导入列表
     * @return 导入成功数量
     */
    int importWarehouseAsset(Long warehouseId, List<WarehouseAssetImportVO> importList);

}
