package com.qinlan.module.fabaosi.dal.mysql.fixedassetlocation;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.fixedassetlocation.FixedAssetLocationDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FixedAssetLocationMapper extends BaseMapperX<FixedAssetLocationDO> {

    default List<FixedAssetLocationDO> selectAll() {
        return selectList(new LambdaQueryWrapperX<FixedAssetLocationDO>()
                .orderByAsc(FixedAssetLocationDO::getSort));
    }

    default List<FixedAssetLocationDO> selectByDeptId(Long deptId) {
        return selectList(new LambdaQueryWrapperX<FixedAssetLocationDO>()
                .eq(FixedAssetLocationDO::getDeptId, deptId)
                .orderByAsc(FixedAssetLocationDO::getSort));
    }

    default FixedAssetLocationDO selectByNameAndDeptId(String name, Long deptId) {
        return selectOne(new LambdaQueryWrapperX<FixedAssetLocationDO>()
                .eq(FixedAssetLocationDO::getName, name)
                .eq(FixedAssetLocationDO::getDeptId, deptId));
    }

    default FixedAssetLocationDO selectByName(String name) {
        return selectOne(new LambdaQueryWrapperX<FixedAssetLocationDO>()
                .eq(FixedAssetLocationDO::getName, name));
    }

    default List<FixedAssetLocationDO> selectListByParentId(Long parentId) {
        return selectList(new LambdaQueryWrapperX<FixedAssetLocationDO>()
                .eq(FixedAssetLocationDO::getParentId, parentId)
                .orderByAsc(FixedAssetLocationDO::getSort));
    }

}
