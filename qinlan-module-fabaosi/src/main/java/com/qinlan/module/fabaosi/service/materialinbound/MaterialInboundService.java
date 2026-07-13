package com.qinlan.module.fabaosi.service.materialinbound;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundChangeReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialinbound.vo.MaterialInboundSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundChangeDO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 物资入库 Service 接口
 *
 * @author 法宝寺
 */
public interface MaterialInboundService {

    /**
     * 创建物资入库
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMaterialInbound(@Valid MaterialInboundSaveReqVO createReqVO);

    /**
     * 更新物资入库
     *
     * @param updateReqVO 更新信息
     */
    void updateMaterialInbound(@Valid MaterialInboundSaveReqVO updateReqVO);

    /**
     * 删除物资入库
     *
     * @param id 编号
     */
    void deleteMaterialInbound(Long id);

    /**
     * 获得物资入库
     *
     * @param id 编号
     * @return 物资入库
     */
    MaterialInboundDO getMaterialInbound(Long id);

    /**
     * 获得物资入库分页
     *
     * @param pageReqVO 分页查询
     * @return 物资入库分页
     */
    PageResult<MaterialInboundDO> getMaterialInboundPage(MaterialInboundPageReqVO pageReqVO);

    /**
     * 按物资名称查询有库存的库房列表
     *
     * @param materialName 物资名称
     * @return 库存列表
     */
    List<MaterialInboundDO> getStockListByMaterialName(String materialName);

    /**
     * 红冲入库记录（反向扣减库存）
     *
     * @param id 入库记录编号
     */
    void reverseMaterialInbound(Long id);

    /**
     * 变更物资库存
     *
     * @param changeReqVO 变更信息
     */
    void changeMaterialInbound(@Valid MaterialInboundChangeReqVO changeReqVO);

    /**
     * 查询物资变更记录
     *
     * @param id 入库编号
     * @return 变更记录列表
     */
    List<MaterialInboundChangeDO> getChangeHistory(Long id);

    /**
     * 按库房名称查询物资清单
     *
     * @param warehouseName 库房名称
     * @return 物资列表
     */
    List<MaterialInboundDO> getMaterialListByWarehouse(String warehouseName);

}
