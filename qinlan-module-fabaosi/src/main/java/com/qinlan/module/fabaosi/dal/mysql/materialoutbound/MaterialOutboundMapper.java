package com.qinlan.module.fabaosi.dal.mysql.materialoutbound;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.materialoutbound.vo.MaterialOutboundPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.materialoutbound.MaterialOutboundDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 物资出库 Mapper
 *
 * @author 法宝寺
 */
@Mapper
public interface MaterialOutboundMapper extends BaseMapperX<MaterialOutboundDO> {

    default PageResult<MaterialOutboundDO> selectPage(MaterialOutboundPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<MaterialOutboundDO>()
                .eqIfPresent(MaterialOutboundDO::getOutboundType, reqVO.getOutboundType())
                .likeIfPresent(MaterialOutboundDO::getMaterialName, reqVO.getMaterialName())
                .likeIfPresent(MaterialOutboundDO::getReceiverName, reqVO.getReceiverName())
                .orderByDesc(MaterialOutboundDO::getCreateTime));
    }

}
