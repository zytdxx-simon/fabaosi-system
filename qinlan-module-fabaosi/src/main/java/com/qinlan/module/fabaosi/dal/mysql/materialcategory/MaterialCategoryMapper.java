package com.qinlan.module.fabaosi.dal.mysql.materialcategory;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.materialcategory.vo.MaterialCategoryPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialcategory.MaterialCategoryDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 物资分类 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface MaterialCategoryMapper extends BaseMapperX<MaterialCategoryDO> {

    default PageResult<MaterialCategoryDO> selectPage(MaterialCategoryPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MaterialCategoryDO>()
                .likeIfPresent(MaterialCategoryDO::getName, reqVO.getName())
                .eqIfPresent(MaterialCategoryDO::getStatus, reqVO.getStatus())
                .orderByAsc(MaterialCategoryDO::getSort));
    }

    default List<MaterialCategoryDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<MaterialCategoryDO>()
                .eq(parentId == null, MaterialCategoryDO::getParentId, null)
                .eq(parentId != null, MaterialCategoryDO::getParentId, parentId)
                .orderByAsc(MaterialCategoryDO::getSort));
    }

    /**
     * 查询所有分类
     */
    default List<MaterialCategoryDO> selectAll() {
        return selectList(new LambdaQueryWrapperX<MaterialCategoryDO>()
                .orderByAsc(MaterialCategoryDO::getSort));
    }

}
