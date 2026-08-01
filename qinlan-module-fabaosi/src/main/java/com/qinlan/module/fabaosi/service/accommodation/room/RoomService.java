package com.qinlan.module.fabaosi.service.accommodation.room;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room.RoomPageReqVO;
import com.qinlan.module.fabaosi.controller.admin.accommodation.vo.room.RoomSaveReqVO;
import com.qinlan.module.fabaosi.dal.dataobject.accommodation.RoomDO;

import javax.validation.Valid;
import java.util.List;

/**
 * 住宿房间 Service
 */
public interface RoomService {

    Long createRoom(@Valid RoomSaveReqVO reqVO);

    void updateRoom(@Valid RoomSaveReqVO reqVO);

    void deleteRoom(Long id);

    void deleteRoomList(List<Long> ids);

    RoomDO getRoom(Long id);

    PageResult<RoomDO> getRoomPage(RoomPageReqVO reqVO);

    RoomDO validateRoomExists(Long id);

}
