package com.qinlan.module.fabaosi.dal.mysql.fixedasset;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.fixedasset.FixedAssetChangeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FixedAssetChangeMapper extends BaseMapperX<FixedAssetChangeDO> {

    default List<FixedAssetChangeDO> selectByAssetId(Long assetId) {
        return selectList(new LambdaQueryWrapperX<FixedAssetChangeDO>()
                .eq(FixedAssetChangeDO::getAssetId, assetId)
                .orderByDesc(FixedAssetChangeDO::getModifyTime));
    }

}
