package com.qinlan.module.fabaosi.dal.mysql.accommodation;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.bed.BedPageReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.BedDO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Collection;
import java.util.List;

/**
 * 床位 Mapper
 */
@Mapper
public interface BedMapper extends BaseMapperX<BedDO> {

    default PageResult<BedDO> selectPage(BedPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<BedDO>()
                .eqIfPresent(BedDO::getRoomId, reqVO.getRoomId())
                .eqIfPresent(BedDO::getParentType, reqVO.getParentType())
                .eqIfPresent(BedDO::getParentId, reqVO.getParentId())
                .likeIfPresent(BedDO::getBedNo, reqVO.getBedNo())
                .eqIfPresent(BedDO::getStatus, reqVO.getStatus())
                .eqIfPresent(BedDO::getCurrentResidentId, reqVO.getCurrentResidentId())
                .orderByAsc(BedDO::getSort)
                .orderByDesc(BedDO::getId));
    }

    default List<BedDO> selectListByRoomId(Long roomId) {
        return selectList(new LambdaQueryWrapperX<BedDO>()
                .eqIfPresent(BedDO::getRoomId, roomId)
                .orderByAsc(BedDO::getSort)
                .orderByDesc(BedDO::getId));
    }

    /**
     * 根据挂载层级查询床位
     */
    default List<BedDO> selectListByParent(Long parentId, String parentType) {
        return selectList(new LambdaQueryWrapperX<BedDO>()
                .eq(BedDO::getParentId, parentId)
                .eq(BedDO::getParentType, parentType)
                .orderByAsc(BedDO::getSort)
                .orderByDesc(BedDO::getId));
    }

    default List<BedDO> selectListByRoomIds(Collection<Long> roomIds) {
        return selectList(new LambdaQueryWrapperX<BedDO>()
                .inIfPresent(BedDO::getRoomId, roomIds)
                .orderByAsc(BedDO::getSort)
                .orderByDesc(BedDO::getId));
    }

    default Long selectCountByRoomId(Long roomId) {
        return selectCount(BedDO::getRoomId, roomId);
    }

    default Long selectCountByCurrentResidentId(Long residentId) {
        return selectCount(BedDO::getCurrentResidentId, residentId);
    }

}
