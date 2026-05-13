package com.qinlan.module.fabaosi.service.accommodation.roomtype;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype.RoomTypePageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.roomtype.RoomTypeSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomTypeDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BuildingMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomTypeMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.ROOM_TYPE_NOT_EXISTS;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.ROOM_TYPE_HAS_BUILDING;

/**
 * 住宿住房类型 Service 实现类
 */
@Service
@Validated
public class RoomTypeServiceImpl implements RoomTypeService {

    @Resource
    private RoomTypeMapper roomTypeMapper;

    @Resource
    private BuildingMapper buildingMapper;

    @Override
    public Long createRoomType(RoomTypeSaveReqVO reqVO) {
        RoomTypeDO roomType = BeanUtils.toBean(reqVO, RoomTypeDO.class);
        roomTypeMapper.insert(roomType);
        return roomType.getId();
    }

    @Override
    public void updateRoomType(RoomTypeSaveReqVO reqVO) {
        validateRoomTypeExists(reqVO.getId());
        RoomTypeDO updateObj = BeanUtils.toBean(reqVO, RoomTypeDO.class);
        roomTypeMapper.updateById(updateObj);
    }

    @Override
    public void deleteRoomType(Long id) {
        validateRoomTypeExists(id);
        // 校验是否有关联楼栋
        Long count = buildingMapper.selectCountByRoomTypeId(id);
        if (count > 0) {
            throw exception(ROOM_TYPE_HAS_BUILDING);
        }
        roomTypeMapper.deleteById(id);
    }

    @Override
    public void deleteRoomTypeList(List<Long> ids) {
        for (Long id : ids) {
            deleteRoomType(id);
        }
    }

    @Override
    public RoomTypeDO getRoomType(Long id) {
        return roomTypeMapper.selectById(id);
    }

    @Override
    public PageResult<RoomTypeDO> getRoomTypePage(RoomTypePageReqVO reqVO) {
        return roomTypeMapper.selectPage(reqVO);
    }

    @Override
    public RoomTypeDO validateRoomTypeExists(Long id) {
        RoomTypeDO roomType = roomTypeMapper.selectById(id);
        if (roomType == null) {
            throw exception(ROOM_TYPE_NOT_EXISTS);
        }
        return roomType;
    }

}
