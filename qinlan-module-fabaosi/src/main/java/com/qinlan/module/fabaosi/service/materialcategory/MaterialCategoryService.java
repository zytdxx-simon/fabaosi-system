package com.qinlan.module.fabaosi.service.materialcategory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialcategory.vo.MaterialCategoryPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialcategory.vo.MaterialCategorySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialcategory.MaterialCategoryDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 物资分类 Service 接口
 *
 * @author 法宝寺
 */
public interface MaterialCategoryService {

    /**
     * 创建物资分类
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createMaterialCategory(@Valid MaterialCategorySaveReqVO createReqVO);

    /**
     * 更新物资分类
     *
     * @param updateReqVO 更新信息
     */
    void updateMaterialCategory(@Valid MaterialCategorySaveReqVO updateReqVO);

    /**
     * 删除物资分类
     *
     * @param id 编号
     */
    void deleteMaterialCategory(Long id);

    /**
     * 获得物资分类
     *
     * @param id 编号
     * @return 物资分类
     */
    MaterialCategoryDO getMaterialCategory(Long id);

    /**
     * 获得物资分类分页
     *
     * @param pageReqVO 分页查询
     * @return 物资分类分页
     */
    PageResult<MaterialCategoryDO> getMaterialCategoryPage(MaterialCategoryPageReqVO pageReqVO);

    /**
     * 获得物资分类树形列表
     *
     * @return 树形分类列表
     */
    List<MaterialCategoryDO> getMaterialCategoryTree();

    /**
     * 获得指定父分类下的子分类列表
     *
     * @param parentId 父分类编号（null 表示根节点）
     * @return 子分类列表
     */
    List<MaterialCategoryDO> getMaterialCategoryListByParentId(Long parentId);

    /**
     * 获得指定库房的分类树形列表
     *
     * @param warehouseId 库房ID
     * @return 树形分类列表
     */
    List<MaterialCategoryDO> getWarehouseCategoryTree(Long warehouseId);

    /**
     * 获得所有库房的分类树形列表（跨库房合并）
     *
     * @return 树形分类列表
     */
    List<MaterialCategoryDO> getAllWarehouseCategoryTree();

    /**
     * 获得指定库房的子分类列表
     *
     * @param warehouseId 库房ID
     * @param parentId 父分类编号
     * @return 子分类列表
     */
    List<MaterialCategoryDO> getWarehouseCategoryListByParentId(Long warehouseId, Long parentId);

}
