package com.qinlan.module.fabaosi.service.fixedassetcategory;

import com.qinlan.module.fabaosi.controller.admin.fixedassetcategory.vo.FixedAssetCategorySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetcategory.FixedAssetCategoryDO;

import java.util.List;

/**
 * 固定资产分类 Service 接口
 *
 * @author 法宝寺
 */
public interface FixedAssetCategoryService {

    /**
     * 创建固定资产分类
     */
    Long createFixedAssetCategory(FixedAssetCategorySaveReqVO createReqVO);

    /**
     * 更新固定资产分类
     */
    void updateFixedAssetCategory(FixedAssetCategorySaveReqVO updateReqVO);

    /**
     * 删除固定资产分类
     */
    void deleteFixedAssetCategory(Long id);

    /**
     * 获得固定资产分类
     */
    FixedAssetCategoryDO getFixedAssetCategory(Long id);

    /**
     * 获得分类树形列表
     */
    List<FixedAssetCategoryDO> getFixedAssetCategoryTree();

    /**
     * 获得指定父分类下的子分类列表
     */
    List<FixedAssetCategoryDO> getFixedAssetCategoryListByParentId(Long parentId);

}
