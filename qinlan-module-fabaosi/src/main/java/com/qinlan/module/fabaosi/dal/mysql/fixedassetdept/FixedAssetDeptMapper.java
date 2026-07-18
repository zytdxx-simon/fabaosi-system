package com.qinlan.module.fabaosi.dal.mysql.fixedassetdept;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetdept.FixedAssetDeptDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FixedAssetDeptMapper extends BaseMapperX<FixedAssetDeptDO> {

    default List<FixedAssetDeptDO> selectAll() {
        return selectList(new LambdaQueryWrapperX<FixedAssetDeptDO>()
                .orderByAsc(FixedAssetDeptDO::getSort));
    }

    default List<FixedAssetDeptDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<FixedAssetDeptDO>()
                .eq(FixedAssetDeptDO::getParentId, parentId)
                .orderByAsc(FixedAssetDeptDO::getSort));
    }

    default FixedAssetDeptDO selectByName(String name) {
        return selectOne(new LambdaQueryWrapperX<FixedAssetDeptDO>()
                .eq(FixedAssetDeptDO::getName, name));
    }

}
