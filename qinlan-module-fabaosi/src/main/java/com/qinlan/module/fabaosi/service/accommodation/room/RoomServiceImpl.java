package com.qinlan.module.fabaosi.service.accommodation.room;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room.RoomPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room.RoomSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDO;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.BedMapper;
import com.qinlan.module.fabaosi.dal.mysql.accommodation.RoomMapper;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.ROOM_NOT_EXISTS;
import static com.qinlan.module.fabaosi.enums.ErrorCodeConstants.ROOM_HAS_BED;

/**
 * 住宿房间 Service 实现类
 */
@Service
@Validated
public class RoomServiceImpl implements RoomService {

    @Resource
    private RoomMapper roomMapper;

    @Resource
    private BedMapper bedMapper;

    @Override
    public Long createRoom(RoomSaveReqVO reqVO) {
        RoomDO room = BeanUtils.toBean(reqVO, RoomDO.class);
        roomMapper.insert(room);
        return room.getId();
    }

    @Override
    public void updateRoom(RoomSaveReqVO reqVO) {
        validateRoomExists(reqVO.getId());
        RoomDO updateObj = BeanUtils.toBean(reqVO, RoomDO.class);
        roomMapper.updateById(updateObj);
    }

    @Override
    public void deleteRoom(Long id) {
        validateRoomExists(id);
        Long count = bedMapper.selectCountByRoomId(id);
        if (count > 0) {
            throw exception(ROOM_HAS_BED);
        }
        roomMapper.deleteById(id);
    }

    @Override
    public void deleteRoomList(List<Long> ids) {
        for (Long id : ids) {
            deleteRoom(id);
        }
    }

    @Override
    public RoomDO getRoom(Long id) {
        return roomMapper.selectById(id);
    }

    @Override
    public PageResult<RoomDO> getRoomPage(RoomPageReqVO reqVO) {
        return roomMapper.selectPage(reqVO);
    }

    @Override
    public RoomDO validateRoomExists(Long id) {
        RoomDO room = roomMapper.selectById(id);
        if (room == null) {
            throw exception(ROOM_NOT_EXISTS);
        }
        return room;
    }

}
