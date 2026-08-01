package com.qinlan.module.fabaosi.service.materialoutbound;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo.MaterialOutboundPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo.MaterialOutboundSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialoutbound.MaterialOutboundDO;

import javax.validation.Valid;

/**
 * 物资出库 Service 接口
 *
 * @author 法宝寺
 */
public interface MaterialOutboundService {

    /**
     * 创建物资出库
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMaterialOutbound(@Valid MaterialOutboundSaveReqVO createReqVO);

    /**
     * 更新物资出库
     *
     * @param updateReqVO 更新信息
     */
    void updateMaterialOutbound(@Valid MaterialOutboundSaveReqVO updateReqVO);

    /**
     * 删除物资出库
     *
     * @param id 编号
     */
    void deleteMaterialOutbound(Long id);

    /**
     * 获得物资出库
     *
     * @param id 编号
     * @return 物资出库
     */
    MaterialOutboundDO getMaterialOutbound(Long id);

    /**
     * 获得物资出库分页
     *
     * @param pageReqVO 分页查询
     * @return 物资出库分页
     */
    PageResult<MaterialOutboundDO> getMaterialOutboundPage(MaterialOutboundPageReqVO pageReqVO);

}
