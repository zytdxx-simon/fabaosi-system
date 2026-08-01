package com.qinlan.module.fabaosi.service.materialcategory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.materialcategory.vo.MaterialCategoryPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.materialcategory.vo.MaterialCategorySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialcategory.MaterialCategoryDO;
import com.qinlan.module.fabaosi.dal.mysql.materialcategory.MaterialCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 物资分类 Service 实现类
 *
 * @author 法宝寺
 */
@Service
@Validated
public class MaterialCategoryServiceImpl implements MaterialCategoryService {

    @Resource
    private MaterialCategoryMapper materialCategoryMapper;

    @Override
    public Long createMaterialCategory(MaterialCategorySaveReqVO createReqVO) {
        // 插入
        MaterialCategoryDO materialCategory = new MaterialCategoryDO();
        materialCategory.setParentId(createReqVO.getParentId() != null && createReqVO.getParentId() == 0 ? null : createReqVO.getParentId());
        materialCategory.setName(createReqVO.getName());
        materialCategory.setDescription(createReqVO.getDescription());
        materialCategory.setSort(createReqVO.getSort());
        materialCategory.setStatus(createReqVO.getStatus());
        materialCategory.setWarehouseId(createReqVO.getWarehouseId());
        materialCategoryMapper.insert(materialCategory);

        // 返回
        return materialCategory.getId();
    }

    @Override
    public void updateMaterialCategory(MaterialCategorySaveReqVO updateReqVO) {
        // 校验存在
        validateMaterialCategoryExists(updateReqVO.getId());
        // 更新
        MaterialCategoryDO updateObj = new MaterialCategoryDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setParentId(updateReqVO.getParentId() != null && updateReqVO.getParentId() == 0 ? null : updateReqVO.getParentId());
        updateObj.setName(updateReqVO.getName());
        updateObj.setDescription(updateReqVO.getDescription());
        updateObj.setSort(updateReqVO.getSort());
        updateObj.setStatus(updateReqVO.getStatus());
        updateObj.setWarehouseId(updateReqVO.getWarehouseId());
        materialCategoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteMaterialCategory(Long id) {
        // 校验存在
        validateMaterialCategoryExists(id);
        // 校验是否有子分类
        List<MaterialCategoryDO> children = materialCategoryMapper.selectListByParentId(id);
        if (!children.isEmpty()) {
            throw exception(MATERIAL_CATEGORY_EXISTS_CHILDREN);
        }
        // 删除
        materialCategoryMapper.deleteById(id);
    }

    private void validateMaterialCategoryExists(Long id) {
        if (materialCategoryMapper.selectById(id) == null) {
            throw exception(MATERIAL_CATEGORY_NOT_EXISTS);
        }
    }

    @Override
    public MaterialCategoryDO getMaterialCategory(Long id) {
        return materialCategoryMapper.selectById(id);
    }

    @Override
    public PageResult<MaterialCategoryDO> getMaterialCategoryPage(MaterialCategoryPageReqVO pageReqVO) {
        return materialCategoryMapper.selectPage(pageReqVO);
    }

    @Override
    public List<MaterialCategoryDO> getMaterialCategoryTree() {
        return materialCategoryMapper.selectAll();
    }

    @Override
    public List<MaterialCategoryDO> getMaterialCategoryListByParentId(Long parentId) {
        return materialCategoryMapper.selectListByParentId(parentId);
    }

    @Override
    public List<MaterialCategoryDO> getWarehouseCategoryTree(Long warehouseId) {
        return materialCategoryMapper.selectListByWarehouseId(warehouseId);
    }

    @Override
    public List<MaterialCategoryDO> getAllWarehouseCategoryTree() {
        return materialCategoryMapper.selectAll();
    }

    @Override
    public List<MaterialCategoryDO> getWarehouseCategoryListByParentId(Long warehouseId, Long parentId) {
        return materialCategoryMapper.selectListByWarehouseIdAndParentId(warehouseId, parentId);
    }

}
