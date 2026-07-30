package com.qinlan.module.fabaosi.dal.mysql.fixedassetcategory;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetcategory.FixedAssetCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 固定资产分类 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface FixedAssetCategoryMapper extends BaseMapperX<FixedAssetCategoryDO> {

    default List<FixedAssetCategoryDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<FixedAssetCategoryDO>()
                .eq(parentId == null, FixedAssetCategoryDO::getParentId, null)
                .eq(parentId != null, FixedAssetCategoryDO::getParentId, parentId)
                .orderByAsc(FixedAssetCategoryDO::getSort));
    }

    /**
     * 查询所有分类
     */
    default List<FixedAssetCategoryDO> selectAll() {
        return selectList(new LambdaQueryWrapperX<FixedAssetCategoryDO>()
                .orderByAsc(FixedAssetCategoryDO::getSort));
    }

    /**
     * 按分类名称查询分类
     */
    default FixedAssetCategoryDO selectByName(String name) {
        return selectOne(new LambdaQueryWrapperX<FixedAssetCategoryDO>()
                .eq(FixedAssetCategoryDO::getName, name));
    }

}
