package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype.RoomTypePageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomTypeDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 住房类型 Mapper
 */
@Mapper
public interface RoomTypeMapper extends BaseMapperX<RoomTypeDO> {

    default PageResult<RoomTypeDO> selectPage(RoomTypePageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<RoomTypeDO>()
                .likeIfPresent(RoomTypeDO::getName, reqVO.getName())
                .eqIfPresent(RoomTypeDO::getGender, reqVO.getGender())
                .orderByAsc(RoomTypeDO::getSort)
                .orderByDesc(RoomTypeDO::getId));
    }

    default List<RoomTypeDO> selectListAll() {
        return selectList(new LambdaQueryWrapperX<RoomTypeDO>()
                .orderByAsc(RoomTypeDO::getSort)
                .orderByDesc(RoomTypeDO::getId));
    }

}
