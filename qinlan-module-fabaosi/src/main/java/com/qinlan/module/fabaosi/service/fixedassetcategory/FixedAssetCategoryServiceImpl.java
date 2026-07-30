package com.qinlan.module.fabaosi.service.fixedassetcategory;

import com.qinlan.module.fabaosi.controller.admin.fixedassetcategory.vo.FixedAssetCategorySaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetcategory.FixedAssetCategoryDO;
import com.qinlan.module.fabaosi.dal.mysql.fixedasset.FixedAssetMapper;
import com.qinlan.module.fabaosi.dal.mysql.fixedassetcategory.FixedAssetCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.*;

/**
 * 固定资产分类 Service 实现类
 *
 * @author 法宝寺
 */
@Service
@Validated
public class FixedAssetCategoryServiceImpl implements FixedAssetCategoryService {

    @Resource
    private FixedAssetCategoryMapper fixedAssetCategoryMapper;

    @Resource
    private FixedAssetMapper fixedAssetMapper;

    @Override
    public Long createFixedAssetCategory(FixedAssetCategorySaveReqVO createReqVO) {
        FixedAssetCategoryDO category = new FixedAssetCategoryDO();
        category.setParentId(createReqVO.getParentId() != null && createReqVO.getParentId() == 0 ? null : createReqVO.getParentId());
        category.setName(createReqVO.getName());
        category.setDescription(createReqVO.getDescription());
        category.setSort(createReqVO.getSort());
        category.setStatus(createReqVO.getStatus());
        fixedAssetCategoryMapper.insert(category);
        return category.getId();
    }

    @Override
    public void updateFixedAssetCategory(FixedAssetCategorySaveReqVO updateReqVO) {
        validateFixedAssetCategoryExists(updateReqVO.getId());
        FixedAssetCategoryDO updateObj = new FixedAssetCategoryDO();
        updateObj.setId(updateReqVO.getId());
        updateObj.setParentId(updateReqVO.getParentId() != null && updateReqVO.getParentId() == 0 ? null : updateReqVO.getParentId());
        updateObj.setName(updateReqVO.getName());
        updateObj.setDescription(updateReqVO.getDescription());
        updateObj.setSort(updateReqVO.getSort());
        updateObj.setStatus(updateReqVO.getStatus());
        fixedAssetCategoryMapper.updateById(updateObj);
    }

    @Override
    public void deleteFixedAssetCategory(Long id) {
        validateFixedAssetCategoryExists(id);
        List<FixedAssetCategoryDO> children = fixedAssetCategoryMapper.selectListByParentId(id);
        if (!children.isEmpty()) {
            throw exception(FIXED_ASSET_CATEGORY_EXISTS_CHILDREN);
        }
        // 校验该分类下是否存在固定资产
        Long assetCount = fixedAssetMapper.selectCountByCategoryId(id);
        if (assetCount != null && assetCount > 0) {
            throw exception(FIXED_ASSET_CATEGORY_HAS_ASSETS);
        }
        fixedAssetCategoryMapper.deleteById(id);
    }

    private void validateFixedAssetCategoryExists(Long id) {
        if (fixedAssetCategoryMapper.selectById(id) == null) {
            throw exception(FIXED_ASSET_CATEGORY_NOT_EXISTS);
        }
    }

    @Override
    public FixedAssetCategoryDO getFixedAssetCategory(Long id) {
        return fixedAssetCategoryMapper.selectById(id);
    }

    @Override
    public List<FixedAssetCategoryDO> getFixedAssetCategoryTree() {
        return fixedAssetCategoryMapper.selectAll();
    }

    @Override
    public List<FixedAssetCategoryDO> getFixedAssetCategoryListByParentId(Long parentId) {
        return fixedAssetCategoryMapper.selectListByParentId(parentId);
    }

}
