package com.qinlan.module.fabaosi.dal.mysql.dict;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.dict.FabaosiDictDataDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 字典数据 Mapper（只读，用于导出时转换字典value为label）
 */
@Mapper
public interface FabaosiDictDataMapper extends BaseMapperX<FabaosiDictDataDO> {

    /**
     * 根据字典类型查询字典数据列表（只查询启用状态）
     */
    default List<FabaosiDictDataDO> selectListByDictType(String dictType) {
        return selectList(new LambdaQueryWrapperX<FabaosiDictDataDO>()
                .eq(FabaosiDictDataDO::getDictType, dictType)
                .eq(FabaosiDictDataDO::getStatus, 0)
                .orderByAsc(FabaosiDictDataDO::getSort));
    }
}
