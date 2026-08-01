package com.qinlan.module.fabaosi.dal.mysql.materialinbound;

import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.dal.dataobject.materialinbound.MaterialInboundChangeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 物资入库变更记录 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface MaterialInboundChangeMapper extends BaseMapperX<MaterialInboundChangeDO> {

    /**
     * 根据入库编号查询变更记录
     */
    default List<MaterialInboundChangeDO> selectByInboundId(Long inboundId) {
        return selectList(new LambdaQueryWrapperX<MaterialInboundChangeDO>()
                .eq(MaterialInboundChangeDO::getInboundId, inboundId)
                .orderByDesc(MaterialInboundChangeDO::getModifyTime));
    }

}
