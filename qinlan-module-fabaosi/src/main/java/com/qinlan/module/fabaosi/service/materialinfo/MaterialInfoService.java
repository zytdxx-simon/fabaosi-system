package com.qinlan.module.fabaosi.service.materialinfo;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialinfo.vo.MaterialInfoPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialinfo.MaterialInfoDO;

import java.util.List;

/**
 * 物资信息 Service 接口
 *
 * @author 法宝寺
 */
public interface MaterialInfoService {

    /**
     * 创建物资信息
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMaterialInfo(MaterialInfoDO createReqVO);

    /**
     * 更新物资信息
     *
     * @param updateReqVO 更新信息
     */
    void updateMaterialInfo(MaterialInfoDO updateReqVO);

    /**
     * 删除物资信息
     *
     * @param id 编号
     */
    void deleteMaterialInfo(Long id);

    /**
     * 获得物资信息
     *
     * @param id 编号
     * @return 物资信息
     */
    MaterialInfoDO getMaterialInfo(Long id);

    /**
     * 获得物资信息分页
     *
     * @param pageReqVO 分页查询
     * @return 物资信息分页
     */
    PageResult<MaterialInfoDO> getMaterialInfoPage(MaterialInfoPageReqVO pageReqVO);

    /**
     * 根据物资名称模糊查询物资信息列表（最多200条）
     *
     * @param materialName 物资名称
     * @return 物资信息列表
     */
    List<MaterialInfoDO> getMaterialInfoListByName(String materialName);

    /**
     * 根据物资编码查询物资信息
     *
     * @param materialCode 物资编码
     * @return 物资信息
     */
    MaterialInfoDO getMaterialInfoByCode(String materialCode);

    /**
     * 保存或更新物资信息（根据物资编码判断是否存在）
     *
     * @param materialInfo 物资信息
     */
    void saveOrUpdateMaterialInfo(MaterialInfoDO materialInfo);

}
